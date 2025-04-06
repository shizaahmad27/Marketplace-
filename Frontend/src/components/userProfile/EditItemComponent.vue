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
              class="description-input"
            ></textarea>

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
                Current category: <strong>{{ currentCategoryName }}</strong>
              </div>
              <select v-model="item.categoryId" class="category-select">
                <option disabled :value="0">Select a category</option>
                <option v-for="category in categoriesList" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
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
import { ref, computed, defineEmits, defineProps, reactive, onMounted, watch } from 'vue';
import InputComponent from "@/components/input/InputComponent.vue";
import {categoryService} from '@/services/category/categoryService';
import { ItemProps,  Props, Category } from '@/types/types';

const props = defineProps<Props>();
const emit = defineEmits<{
  (event: "handleSubmit", payload: ItemProps): void;
  (event: "cancel"): void;
}>();

const priceString = ref(String(props.initialItem.price || ''));


// Reactive item data initialized from props
const item = reactive({
  id: props.initialItem.id,
  name: props.initialItem.name || '',
  briefDescription: props.initialItem.briefDescription || '',
  fullDescription: props.initialItem.fullDescription || '',
  price: props.initialItem.price || '',
  categoryId: Number(props.initialItem.categoryId) || 0
});

// Local state
const isModalVisible = ref<boolean>(true);
const errorMessage = ref<string>(props.errorMessage || '');
const categoriesList = ref<Category[]>([]);
const isLoadingCategories = ref(true);

// Add this computed property to find the current category name
const currentCategoryName = computed(() => {
  if (!item.categoryId || item.categoryId === 0) return null;
  const category = categoriesList.value.find(cat => cat.id === item.categoryId);
  return category ? category.name : null;
});
// Fetch categories on component mount
onMounted(async () => {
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

    console.log('Directly accessed categories:', categoriesList.value);

    // Ensure categoryId is a number
    item.categoryId = Number(item.categoryId);

    isLoadingCategories.value = false;
  } catch (error) {
    console.error('Error fetching categories:', error);
    errorMessage.value = 'Failed to load categories';
    isLoadingCategories.value = false;
  }
});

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

// Emit the updated data when form is submitted
const submitForm = (): void => {
  if (canSubmit.value) {
    emit('handleSubmit', {
      id: item.id,
      name: item.name,
      briefDescription: item.briefDescription,
      fullDescription: item.fullDescription,
      price: item.price,
      categoryId: item.categoryId
    });
  }
};

watch(priceString, (newValue) => {
  item.price = newValue;
});

watch(() => item.price, (newValue) => {
  priceString.value = String(newValue);
});
const cancelForm = (): void => {
  emit('cancel');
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
border-radius: 4px;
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
background-color: #0056b3;
color: white;
border: none;
padding: 10px 20px;
border-radius: 5px;
cursor: pointer;
}
button[type="submit"]:hover {
background-color: #003d82;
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
@media (max-width: 768px) {
.modal-container {
width: 80%;
}
}
</style>
