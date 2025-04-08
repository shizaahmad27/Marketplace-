<template>
  <div v-if="isModalVisible">
    <!-- Backdrop -->
    <div class="modal-backdrop" @click="cancelForm"></div>

    <!-- Modal container -->
    <div class="modal-container">
      <div class="modal-content">
        <form @submit.prevent="submitForm">
          <div class="edit-item-container">
            <header>
              <h2>Edit Item</h2>
            </header>

            <h3>Title</h3>
            <InputComponent
                field-id="title-field"
                placeholder="Title"
                v-model="item.name"
                :isPassword="false"
                :isValid="isTitleValid"
                :validationRules="titleValidationRules"
            />

            <h3>Brief Description</h3>
            <textarea
                id="brief-description-field"
                v-model="item.briefDescription"
                placeholder="Brief summary of your item"
                rows="2"
                maxlength="150"
                class="description-input"
            ></textarea>
            <small class="char-count">{{ item.briefDescription.length }}/150 characters</small>

            <h3>Full Description</h3>
            <textarea
                id="full-description-field"
                v-model="item.fullDescription"
                placeholder="Detailed description of your item"
                rows="4"
                maxlength="500"
                class="description-input"
            ></textarea>
            <small class="char-count">{{ item.fullDescription.length }}/500 characters</small>

            <h3>Price</h3>
            <InputComponent
                field-id="price-field"
                placeholder="Price"
                v-model="priceString"
                :isPassword="false"
                :isValid="isPriceValid"
                :validationRules="priceValidationRules"
            />

            <h3>Category</h3>
            <div v-if="isLoadingCategories">Loading categories...</div>
            <div v-else>
              <div v-if="currentCategoryName" class="current-category">
                <strong> Current category: </strong>
                {{ currentCategoryName }}
              </div>
              <select v-model="item.categoryId" class="category-select">
                <option disabled :value="0">Select a category</option>
                <option v-for="category in categoriesList" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
            </div>

            <!-- Item Images Section -->
            <div class="images-section">
              <h3>Images</h3>
              <p class="image-count">{{ itemImages.length }}/6 images</p>

              <div v-if="isLoadingImages" class="loading-images">
                <div class="spinner"></div>
                <p>Loading images...</p>
              </div>

              <div v-else-if="itemImages.length === 0" class="no-images">
                <p>No images available,</p>
                <p>upload images.</p>
              </div>

              <div v-else class="image-gallery" :class="imageGalleryClass">
                <div
                    v-for="image in itemImages"
                    :key="image.id"
                    class="image-container"
                    :class="{ 'primary-image': image.primary }"
                >
                  <img
                      :src="getImageUrl(image)"
                      :alt="'Image of ' + item.name"
                      class="item-thumbnail"
                  />

                  <div class="image-actions">
                    <button
                        type="button"
                        @click="setAsPrimary(image.id)"
                        class="primary-btn"
                        :disabled="image.primary"
                        title="Set as thumbnail"
                    >
                      <View class="primary-icon"/>
                    </button>

                    <button
                        type="button"
                        @click="deleteImage(image.id)"
                        class="delete-btn"
                        title="Delete image"
                    >
                        <Trash class="trash-icon"/>
                    </button>
                  </div>

                  <div v-if="image.primary" class="primary-badge">Thumbnail</div>
                </div>
              </div>

              <div class="upload-section">
                <input
                    type="file"
                    id="image-upload"
                    @change="handleImageUpload"
                    accept="image/jpeg, image/png, image/webp"
                    style="display: none"
                    ref="fileInput"
                    :disabled="itemImages.length >= 6"
                />
                <button
                    type="button"
                    @click="triggerFileInput"
                    class="upload-btn"
                    :disabled="itemImages.length >= 6"
                    :class="{ 'disabled': itemImages.length >= 6 }"
                >
                  <ImagePlus class="upload-image-icon"/> Upload New Image
                </button>
                <p class="upload-info">Max file size: 1MB. Formats: JPG, PNG, WebP</p>
                <p v-if="itemImages.length >= 6" class="max-images-warning">
                  Maximum number of images reached
                </p>
              </div>
            </div>

            <div v-if="errorMessage" class="error-message">
              {{ errorMessage }}
            </div>

            <footer>
              <button type="submit" :disabled="!canSubmit">Save</button>
              <button type="button" @click="cancelForm" class="cancel">Close</button>
            </footer>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive, onMounted, watch } from 'vue';
import InputComponent from "@/components/input/InputComponent.vue";
import {categoryService} from '@/services/category/categoryService';
import { useImageStore } from '@/stores/imageStore';
import { ItemProps, Props, Category } from '@/types/types';
import { View, Trash, ImagePlus } from 'lucide-vue-next';

const props = defineProps<Props>();

const emit = defineEmits<{
  (event: "handleSubmit", payload: ItemProps): void;
  (event: "imagesUpdated", payload: {
    tempImages: any[];
    deletedIds: number[];
    newPrimaryId: number | undefined;
  }): void;
  (event: "cancel"): void;
}>();

const priceString = ref(String(props.initialItem.price || ''));
const imageStore = useImageStore();
const fileInput = ref<HTMLInputElement | null>(null);
const isModalVisible = ref<boolean>(true);

// Create a deep copy of initialItem to prevent direct mutation
const initialItemCopy = JSON.parse(JSON.stringify(props.initialItem));

// Reactive item data initialized from copy of props
const item = reactive({
  id: initialItemCopy.id,
  name: initialItemCopy.name || '',
  briefDescription: initialItemCopy.briefDescription || '',
  fullDescription: initialItemCopy.fullDescription || '',
  price: initialItemCopy.price || '',
  categoryId: Number(initialItemCopy.categoryId) || 0
});

// Local state
const errorMessage = ref<string>(props.errorMessage || '');
const categoriesList = ref<Category[]>([]);
const isLoadingCategories = ref(true);
const itemImages = ref<any[]>([]);
const originalImages = ref<any[]>([]); // Store original images for comparison
const isLoadingImages = ref(true);

// Compute optimal grid layout based on number of images
const imageGalleryClass = computed(() => {
  const count = itemImages.value.length;
  if (count <= 3) return 'few-images';
  if (count === 4) return 'four-images';
  return 'many-images'; // 5-6 images
});

// Add this computed property to find the current category name
const currentCategoryName = computed(() => {
  if (!item.categoryId || item.categoryId === 0) return null;
  const category = categoriesList.value.find(cat => cat.id === item.categoryId);
  return category ? category.name : null;
});

// Fetch categories and images on component mount
onMounted(async () => {
  await fetchCategories();
  await fetchItemImages();
});

// Function to fetch categories
async function fetchCategories() {
  try {
    isLoadingCategories.value = true;
    // Direct call to get categories
    const result = await categoryService.getCategories();

    // Direct assignment to categoriesList
    if (Array.isArray(result)) {
      categoriesList.value = result;
    } else if (result && Array.isArray(result.data)) {
      categoriesList.value = result.data;
    } else {
      console.error('Unexpected categories response format:', result);
    }

    // Ensure categoryId is a number
    item.categoryId = Number(item.categoryId);

    isLoadingCategories.value = false;
  } catch (error) {
    console.error('Error fetching categories:', error);
    errorMessage.value = 'Failed to load categories';
    isLoadingCategories.value = false;
  }
}

// Function to fetch item images
async function fetchItemImages() {
  if (!item.id) return;

  try {
    isLoadingImages.value = true;
    const images = await imageStore.getAllImagesForItem(item.id);
    itemImages.value = images;
    // Store a copy of the original images
    originalImages.value = JSON.parse(JSON.stringify(images));
    isLoadingImages.value = false;
  } catch (error) {
    console.error('Error fetching item images:', error);
    isLoadingImages.value = false;
  }
}

// Function to get image URL from image data
function getImageUrl(image: any): string {
  if (image.data && image.fileType) {
    return `data:${image.fileType};base64,${image.data}`;
  }

  // If the image has a direct url property
  if (image.url) {
    return image.url;
  }

  // Fallback to placeholder
  return '/placeholder-image.jpg';
}

// Image upload handling
function triggerFileInput() {
  if (itemImages.value.length >= 6) {
    errorMessage.value = 'Maximum number of images (6) reached';
    return;
  }

  if (fileInput.value) {
    fileInput.value.click();
  }
}

async function handleImageUpload(event: Event) {
  const input = event.target as HTMLInputElement;
  if (!input.files || input.files.length === 0) return;

  const file = input.files[0];

  // Check if maximum images reached
  if (itemImages.value.length >= 6) {
    errorMessage.value = 'Maximum number of images (6) reached';
    return;
  }

  // Validate file
  if (file.size > 5 * 1024 * 1024) {
    errorMessage.value = 'File is too large. Maximum size is 5MB.';
    return;
  }

  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    errorMessage.value = 'Invalid file type. Please upload JPG, PNG, or WebP.';
    return;
  }

  try {
    // Create a local temporary image object with a unique ID
    const tempId = -Date.now(); // Use negative number to identify as temporary

    // Create a URL for the file
    const imageUrl = URL.createObjectURL(file);

    // Add to the local images array
    itemImages.value.push({
      id: tempId,
      file: file, // Store the file reference for later upload
      url: imageUrl,
      primary: itemImages.value.length === 0, // First image is primary
      isTemp: true
    });

  } catch (error) {
    console.error('Error uploading image:', error);
    errorMessage.value = 'Failed to upload image. Please try again.';
  } finally {
    // Reset file input
    if (fileInput.value) {
      fileInput.value.value = '';
    }
  }
}

// Set image as primary
async function setAsPrimary(imageId: number) {
  itemImages.value = itemImages.value.map(img => ({
    ...img,
    primary: img.id === imageId
  }));
}

// Delete image directly without confirmation
async function deleteImage(imageId: number) {
  itemImages.value = itemImages.value.filter(img => img.id !== imageId);

  // If we deleted the primary image, make another one primary
  const hasPrimary = itemImages.value.some(img => img.primary);
  if (!hasPrimary && itemImages.value.length > 0) {
    itemImages.value[0].primary = true;
  }
}

// Validation computed properties with proper type handling
const isTitleValid = computed(() => {
  return typeof item.name === 'string' && item.name.trim().length > 0;
});

const isBriefDescriptionValid = computed(() => {
  return typeof item.briefDescription === 'string' && item.briefDescription.trim().length > 0;
});

const isFullDescriptionValid = computed(() => {
  return typeof item.fullDescription === 'string' && item.fullDescription.trim().length > 0;
});

const isPriceValid = computed(() => {
  const priceValue = parseFloat(String(item.price));
  return !isNaN(priceValue) && priceValue > 0;
});

// Validation rules with proper type handling
const titleValidationRules = {
  required: {
    validator: (value: any) => typeof value === 'string' && value.trim() !== '',
    message: 'Title is required.',
  }
};

const priceValidationRules = {
  required: {
    validator: (value: any) => value !== null && value !== undefined && String(value).length > 0,
    message: 'Price is required.',
  },
  isNumber: {
    validator: (value: any) => {
      const num = parseFloat(String(value));
      return !isNaN(num) && num > 0;
    },
    message: 'Price must be a positive number.',
  }
};

const canSubmit = computed(() => {
  return isTitleValid.value &&
      isBriefDescriptionValid.value &&
      isFullDescriptionValid.value &&
      isPriceValid.value &&
      item.categoryId > 0;
});

// When form is submitted, process all image changes
const submitForm = async (): Promise<void> => {
  if (canSubmit.value) {
    try {
      // First upload the item data itself
      const updatedItem: ItemProps = {
        id: item.id,
        name: item.name,
        briefDescription: item.briefDescription,
        fullDescription: item.fullDescription,
        price: parseFloat(String(item.price)),
        categoryId: item.categoryId
      };

      // Send the item update to the parent
      emit('handleSubmit', updatedItem);

      // After the item is updated, process images in the parent component
      // This way image processing happens after the modal is closed

      // Pass the image changes to the parent component
      const imageChanges = {
        tempImages: itemImages.value.filter(img => img.isTemp),
        deletedIds: originalImages.value
        .filter(original => !itemImages.value.some(img => img.id === original.id))
        .map(img => img.id),
        newPrimaryId: itemImages.value.find(img => img.primary)?.id
      };

      emit('imagesUpdated', imageChanges);
      isModalVisible.value = false;
    } catch (error) {
      console.error('Error in form submission:', error);
      errorMessage.value = 'Failed to submit the form. Please try again.';
    }
  }
};
watch(priceString, (newValue) => {
  item.price = newValue;
});

watch(() => item.price, (newValue) => {
  priceString.value = String(newValue);
});

// Close form and revert any image changes if cancel is clicked
const cancelForm = (): void => {
  // Revert any image changes
  if (JSON.stringify(itemImages.value) !== JSON.stringify(originalImages.value)) {
    // We need to refresh the images from the server
    imageStore.refreshItemImages(item.id);
  }

  emit('cancel');
  isModalVisible.value = false; // Close the modal when cancelling
};
</script>

<style scoped>
.modal-container {
  width: 40%;
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: white;
  padding: 20px;
  border: none;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  border-radius: 10px;
  z-index: 1001;
  max-height: 85%;
  overflow-y: auto;
  margin: 3% auto;
}

.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

.modal-content {
  display: flex;
  color: black;
  flex-direction: column;
  margin-right: 40px;
}

.description-input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 5px;
  font-size: 16px;
  font-family: 'Arial', sans-serif;
  margin-bottom: 15px;
  resize: vertical;
}

.char-count {
  text-align: right;
  color: #666;
  font-size: 0.8rem;
  margin-top: -10px;
  margin-bottom: 15px;
}

.category-select {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
  margin-bottom: 15px;
  background-color: white;
}

footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

h2, h3 {
  margin-top: 0;
}

h3 {
  text-align: center;
  margin-bottom: 8px;
  font-weight: normal;
}

h2 {
  font-weight: 400;
}

.edit-item-container {
  border: none;
  border-radius: 4px;
  padding: 1px;
  margin-bottom: 3px;
}

button[type="submit"] {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 5px;
  cursor: pointer;
}

button[type="submit"]:hover {
  background-color: #7fc3f1;
}

button[type="submit"]:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.cancel {
  background-color: #f0f0f0;
  color: #000;
  border: none;
  padding: 10px 20px;
  border-radius: 5px;
  cursor: pointer;
}

.cancel:hover {
  background-color: #e0e0e0;
}

.error-message {
  color: #171616;
  margin-bottom: 12px;
  font-size: 0.9em;
}

.images-section {
  margin: 20px 0;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 15px;
  background-color: #f9f9f9;
}

.image-count {
  text-align: center;
  font-size: 0.9rem;
  color: #666;
  margin-top: -5px;
  margin-bottom: 10px;
}

/* Dynamic grid layouts based on number of images */
.image-gallery {
  display: grid;
  gap: 15px;
  margin-bottom: 20px;
  width: 100%;
}

/* For 1-3 images */
.image-gallery.few-images {
  grid-template-columns: repeat(3, 1fr);
}

/* For exactly 4 images */
.image-gallery.four-images {
  grid-template-columns: repeat(2, 1fr);
  grid-template-rows: repeat(2, 1fr);
}

/* For 5-6 images */
.image-gallery.many-images {
  grid-template-columns: repeat(3, 1fr);
  grid-template-rows: repeat(2, 1fr);
}

.image-container {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  height: 100px;
  background-color: white;
  border: 2px solid transparent;
}

.image-container.primary-image {
  border-color: #2b6cb0;
}

.item-thumbnail {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-actions {
  position: absolute;
  top: 5px;
  right: 5px;
  display: flex;
  gap: 5px;
  opacity: 0;
  transition: opacity 0.2s ease;
}

.image-container:hover .image-actions {
  opacity: 1;
}

.image-actions button {
  width: 24px;
  height: 24px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  border: none;
  cursor: pointer;
  font-size: 12px;
}

.primary-btn {
  background-color: #f59e0b;
  color: white;
}

.primary-btn:disabled {
  background-color: #fcd34d;
  cursor: default;
}

.delete-btn {
  background-color: #ef4444;
  color: white;
}

.primary-badge {
  position: absolute;
  bottom: 5px;
  left: 5px;
  background-color: #2b6cb0;
  color: white;
  font-size: 10px;
  padding: 2px 5px;
  border-radius: 3px;
}

.upload-section {
  margin-top: 15px;
  text-align: center;
}

.upload-btn {
  background-color: #2b6cb0;
  color: white;
  border: none;
  padding: 8px 16px;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.upload-btn.disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.upload-info {
  font-size: 12px;
  color: #666;
  margin-top: 5px;
}

.max-images-warning {
  color: #e74c3c;
  font-size: 13px;
  margin-top: 5px;
  font-weight: bold;
}

.loading-images {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
}

.spinner {
  border: 3px solid rgba(0,0,0,0.1);
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border-top-color: #2b6cb0;
  animation: spin 1s ease-in-out infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.no-images {
  text-align: center;
  padding: 20px;
  color: #666;
}

@media (max-width: 1200px) {
  .image-gallery.many-images,
  .image-gallery.few-images {
    grid-template-columns: repeat(3, 1fr);
  }

  .image-gallery.four-images {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .modal-container {
    width: 90%;
  }

  .image-gallery.many-images {
    grid-template-columns: repeat(2, 1fr);
  }

  .image-gallery.few-images {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .image-gallery.many-images,
  .image-gallery.few-images,
  .image-gallery.four-images {
    grid-template-columns: repeat(1, 1fr);
  }
}
</style>
