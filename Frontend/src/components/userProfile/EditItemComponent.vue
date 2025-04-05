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

            <h3>Description</h3>
            <textarea
              id="description-field"
              v-model="item.description"
              placeholder="Description"
              rows="4"
              class="description-input"
            ></textarea>

            <h3>Price</h3>
            <InputComponent
              field-id="price-field"
              placeholder="Price"
              v-model="item.price"
              :isPassword="false"
              :isValid="isPriceValid"
              :validationRules="priceValidationRules"
            />

            <h3>Category</h3>
            <select v-model="item.categoryId" class="category-select">
              <option v-for="category in categories" :key="category.id" :value="category.id">
                {{ category.name }}
              </option>
            </select>

            <h3>Status</h3>
            <select v-model="item.status" class="status-select">
              <option value="active">Active</option>
              <option value="archived">Archived</option>
            </select>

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
import { ref, computed, defineEmits, defineProps, reactive, onMounted } from 'vue';
import InputComponent from "@/components/input/InputComponent.vue";
// Use the correct service import path that exists in your project
import {categoryService} from '@/services/category/categoryService';

interface Category {
  id: number;
  name: string;
}

interface ItemProps {
  id: number;
  name: string;
  description: string;
  price: string | number;
  categoryId: number;
  status: string;
}

interface Props {
  errorMessage?: string;
  initialItem: ItemProps;
}

const props = defineProps<Props>();
const emit = defineEmits<{
  (event: "handleSubmit", payload: ItemProps): void;
  (event: "cancel"): void;
}>();

// Reactive item data initialized from props
const item = reactive({
  id: props.initialItem.id,
  name: props.initialItem.name || '',
  description: props.initialItem.description || '',
  price: props.initialItem.price || '',
  categoryId: props.initialItem.categoryId || 0,
  status: props.initialItem.status || 'active',
});

// Local state
const isModalVisible = ref<boolean>(true);
const errorMessage = ref<string>(props.errorMessage || '');
const categories = ref<Category[]>([]);

// Fetch categories on component mount
onMounted(async () => {
  try {
    const response = await categoryService.getAllCategories();
    categories.value = response.data;
  } catch (error) {
    console.error('Error fetching categories:', error);
    errorMessage.value = 'Failed to load categories';
  }
});

// Validation computed properties with proper type handling
const isTitleValid = computed(() => {
  return typeof item.name === 'string' && item.name.trim().length > 0;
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
  return isTitleValid.value && isPriceValid.value && item.categoryId > 0;
});

// Emit the updated data when form is submitted
const submitForm = (): void => {
  if (canSubmit.value) {
    emit('handleSubmit', {
      id: item.id,
      name: item.name,
      description: item.description,
      price: item.price,
      categoryId: item.categoryId,
      status: item.status
    });
  }
};

const cancelForm = (): void => {
  emit('cancel');
};
</script>

<style scoped>
/* CSS styles unchanged */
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
.category-select, .status-select {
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
