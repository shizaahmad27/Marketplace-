<script setup lang="ts">
/**
 * EditItemComponent.vue
 * Component for editing an item.
 * Allows users to update item details, upload images, and manage categories.
 */

import { ref, computed, reactive, onMounted, watch } from 'vue';
import InputComponent from "@/components/input/InputComponent.vue";
import {categoryService} from '@/services/category/categoryService';
import { useImageStore } from '@/stores/imageStore';
import { ItemProps, Props, Category } from '@/types/types';
import { View, Trash, ImagePlus } from 'lucide-vue-next';
import { useI18n } from 'vue-i18n';

const { t } = useI18n();
const props = defineProps<Props>();

// Define events that this component can emit to parent
const emit = defineEmits<{
  // Event when form is submitted with item data
  (event: "handleSubmit", payload: ItemProps): void;
  // Event when images are updated with details about changes
  (event: "imagesUpdated", payload: {
    tempImages: any[];
    deletedIds: number[];
    newPrimaryId: number | undefined;
  }): void;
  // Event when form is cancelled
  (event: "cancel"): void;
}>();

// Store price as string to maintain formatting in input
const priceString = ref(String(props.initialItem.price || ''));
// Access the image store for managing images
const imageStore = useImageStore();
// Reference to file input element for image uploads
const fileInput = ref<HTMLInputElement | null>(null);
// Control modal visibility
const isModalVisible = ref<boolean>(true);

// Create a deep copy of initialItem to prevent direct mutation of props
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

// Local state for UI management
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

// Find the current category name based on categoryId
const currentCategoryName = computed(() => {
  if (!item.categoryId || item.categoryId === 0) return null;
  const category = categoriesList.value.find(cat => cat.id === item.categoryId);
  return category ? category.name : null;
});

// Lifecycle hook: Load data when component mounts
onMounted(async () => {
  await fetchCategories();
  await fetchItemImages();
});

// Function to fetch categories from backend
async function fetchCategories() {
  try {
    isLoadingCategories.value = true;
    // Call category service to get data
    const result = await categoryService.getCategories();

    // Handle different response formats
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
    errorMessage.value = t('messages.failedToLoadCategories');
    isLoadingCategories.value = false;
  }
}

// Function to fetch item images from backend
async function fetchItemImages() {
  if (!item.id) return; // Don't fetch if no item ID

  try {
    isLoadingImages.value = true;
    // Use image store to get all images for this item
    const images = await imageStore.getAllImagesForItem(item.id);
    itemImages.value = images;
    // Store original images for comparison later
    originalImages.value = JSON.parse(JSON.stringify(images));
    isLoadingImages.value = false;
  } catch (error) {
    console.error('Error fetching item images:', error);
    isLoadingImages.value = false;
  }
}

// Convert image data to URL for display
function getImageUrl(image: any): string {
  // If image data is base64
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

// Trigger file input click for image upload
function triggerFileInput() {
  if (itemImages.value.length >= 6) {
    errorMessage.value = t('messages.maxImages');
    return;
  }

  if (fileInput.value) {
    fileInput.value.click();
  }
}

// Handle image upload from file input
async function handleImageUpload(event: Event) {
  const input = event.target as HTMLInputElement;
  if (!input.files || input.files.length === 0) return;

  const file = input.files[0];

  // Check if maximum images reached
  if (itemImages.value.length >= 6) {
    errorMessage.value = t('messages.maxImages');
    return;
  }

  // Validate file size
  if (file.size > 5 * 1024 * 1024) {
    errorMessage.value = t('messages.fileSize');
    return;
  }

  // Validate file type
  if (!['image/jpeg', 'image/png', 'image/webp'].includes(file.type)) {
    errorMessage.value = t('messages.invalidFileType');
    return;
  }

  try {
    // Create temporary image ID (negative to identify as temporary)
    const tempId = -Date.now();
    // Create a URL for the file preview
    const imageUrl = URL.createObjectURL(file);

    // Add to local images array
    itemImages.value.push({
      id: tempId,
      file: file, // Store file reference for later upload
      url: imageUrl,
      primary: itemImages.value.length === 0, // First image is primary
      isTemp: true
    });

  } catch (error) {
    console.error('Error uploading image:', error);
    errorMessage.value = t('messages.failedToLoad');
  } finally {
    // Reset file input for next upload
    if (fileInput.value) {
      fileInput.value.value = '';
    }
  }
}

// Mark an image as the primary/thumbnail image
async function setAsPrimary(imageId: number) {
  itemImages.value = itemImages.value.map(img => ({
    ...img,
    primary: img.id === imageId
  }));
}

// Delete an image from the list
async function deleteImage(imageId: number) {
  itemImages.value = itemImages.value.filter(img => img.id !== imageId);

  // If primary image was deleted, make another one primary
  const hasPrimary = itemImages.value.some(img => img.primary);
  if (!hasPrimary && itemImages.value.length > 0) {
    itemImages.value[0].primary = true;
  }
}

// Form validation computed properties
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

// Validation rules for input components
const titleValidationRules = {
  required: {
    validator: (value: any) => typeof value === 'string' && value.trim() !== '',
    message: t('messages.titleRequired'),
  }
};

const priceValidationRules = {
  required: {
    validator: (value: any) => value !== null && value !== undefined && String(value).length > 0,
    message: t('messages.priceRequired'),
  },
  isNumber: {
    validator: (value: any) => {
      const num = parseFloat(String(value));
      return !isNaN(num) && num > 0;
    },
    message: t('messages.pricePositive'),
  }
};

// Determine if form can be submitted based on validation
const canSubmit = computed(() => {
  return isTitleValid.value &&
    isBriefDescriptionValid.value &&
    isFullDescriptionValid.value &&
    isPriceValid.value &&
    item.categoryId > 0;
});

// Form submission handler
const submitForm = async (): Promise<void> => {
  if (canSubmit.value) {
    try {
      // Prepare item data for submission
      const updatedItem: ItemProps = {
        id: item.id,
        name: item.name,
        briefDescription: item.briefDescription,
        fullDescription: item.fullDescription,
        price: parseFloat(String(item.price)),
        categoryId: item.categoryId
      };

      // Emit event with updated item data
      emit('handleSubmit', updatedItem);

      // Prepare image changes for parent component
      const imageChanges = {
        tempImages: itemImages.value.filter(img => img.isTemp),
        deletedIds: originalImages.value
          .filter(original => !itemImages.value.some(img => img.id === original.id))
          .map(img => img.id),
        newPrimaryId: itemImages.value.find(img => img.primary)?.id
      };

      // Emit image updates
      emit('imagesUpdated', imageChanges);
      isModalVisible.value = false;
    } catch (error) {
      console.error('Error in form submission:', error);
      errorMessage.value = t('messages.submitError');
    }
  }
};

// Watch for changes in price string and update reactive item
watch(priceString, (newValue) => {
  item.price = newValue;
});

// Watch for changes in item price and update string representation
watch(() => item.price, (newValue) => {
  priceString.value = String(newValue);
});

// Cancel form and revert changes
const cancelForm = (): void => {
  // If images were changed, refresh from server
  if (JSON.stringify(itemImages.value) !== JSON.stringify(originalImages.value)) {
    imageStore.refreshItemImages(item.id);
  }

  // Emit cancel event to parent
  emit('cancel');
  isModalVisible.value = false;
};
</script>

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
              <h2>{{ t('editItem.editItem') }}</h2>
            </header>

            <h3>{{ t('newPost.title') }}</h3>
            <InputComponent
              field-id="title-field"
              :placeholder="t('newPost.title')"
              v-model="item.name"
              :isPassword="false"
              :isValid="isTitleValid"
              :validationRules="titleValidationRules"
            />

            <h3>{{ t('newPost.briefDescription') }}</h3>
            <textarea
              id="brief-description-field"
              v-model="item.briefDescription"
              :placeholder="t('newPost.summary')"
              rows="2"
              maxlength="150"
              class="description-input"
            ></textarea>
            <small class="char-count">{{ item.briefDescription.length }}/150
              {{ t('newPost.characters') }}</small>

            <h3>{{ t('newPost.fullDescription') }}</h3>
            <textarea
              id="full-description-field"
              v-model="item.fullDescription"
              :placeholder="t('newPost.details')"
              rows="4"
              maxlength="500"
              class="description-input"
            ></textarea>
            <small class="char-count">{{ item.fullDescription.length }}/500
              {{ t('newPost.characters') }}</small>

            <h3>{{ t('listings.price') }}</h3>
            <InputComponent
              field-id="price-field"
              :placeholder="t('listings.price')"
              v-model="priceString"
              :isPassword="false"
              :isValid="isPriceValid"
              :validationRules="priceValidationRules"
            />

            <h3>{{ t('listings.category') }}</h3>
            <div v-if="isLoadingCategories">{{ t('editItem.loadingCategories') }}</div>
            <div v-else>
              <div v-if="currentCategoryName" class="current-category">
                <strong> {{ t('editItem.currentCategory') }}: </strong>
                {{ currentCategoryName }}
              </div>
              <select v-model="item.categoryId" class="category-select">
                <option disabled :value="0">{{ t('newPost.selectCategory') }}</option>
                <option v-for="category in categoriesList" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
            </div>

            <!-- Item Images Section -->
            <div class="images-section">
              <h3>{{ t('editItem.images') }}</h3>
              <p class="image-count">{{ itemImages.length }}/6 {{ t('editItem.images') }}</p>

              <div v-if="isLoadingImages" class="loading-images">
                <div class="spinner"></div>
                <p>{{ t('editItem.loadingImages') }}</p>
              </div>

              <div v-else-if="itemImages.length === 0" class="no-images">
                <p>{{ t('editItem.noImageAvailable') }},</p>
                <p>{{ t('editItem.uploadImages') }}.</p>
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
                      :title="t('editItem.setThumbnail')"
                    >
                      <View class="primary-icon"/>
                    </button>

                    <button
                      type="button"
                      @click="deleteImage(image.id)"
                      class="delete-btn"
                      :title="t('editItem.deleteImage')"
                    >
                      <Trash class="trash-icon"/>
                    </button>
                  </div>

                  <div v-if="image.primary" class="primary-badge">{{ t('editItem.thumbnail') }}</div>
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
                  <ImagePlus class="upload-image-icon"/>{{ t('editItem.uploadNewImage') }}
                </button>
                <p class="upload-info">{{ t('editItem.maxFileSize') }}: 1MB. {{ t('editItem.formats') }}: JPG, PNG, WebP</p>
                <p v-if="itemImages.length >= 6" class="max-images-warning">
                  {{ t('editItem.maxImages') }}
                </p>
              </div>
            </div>

            <div v-if="errorMessage" class="error-message">
              {{ errorMessage }}
            </div>

            <footer>
              <button type="submit" :disabled="!canSubmit">{{ t('buttons.save') }}</button>
              <button type="button" @click="cancelForm" class="cancel">{{ t('buttons.close') }}</button>
            </footer>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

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

.image-gallery {
  display: grid;
  gap: 15px;
  margin-bottom: 20px;
  width: 100%;
}

.image-gallery.few-images {
  grid-template-columns: repeat(3, 1fr);
}

.image-gallery.four-images {
  grid-template-columns: repeat(2, 1fr);
  grid-template-rows: repeat(2, 1fr);
}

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
