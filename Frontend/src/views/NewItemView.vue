<script setup lang="ts">
import { ref, computed } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'

const itemTitle = ref('')
const itemDescription = ref('')
const itemPrice = ref<string>('')
const itemLong = ref('')
const itemLat = ref('')

const selectedImage = ref<string | null>(null)
const imageFile = ref<File | null>(null)

const categoryStore = useCategoryStore()
const selectedCategory = ref<number | null>(null)
const categories = computed(() => categoryStore.categories)

const handleImageUpload = (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (file) {
    imageFile.value = file
    selectedImage.value = URL.createObjectURL(file) // Genererer forhåndsvisning
  }
}
const removeImage = () => {
  selectedImage.value = null
  imageFile.value = null
}
const formatPrice = () => {
  itemPrice.value = itemPrice.value.replace(/\D/g, '') // Fjerner alt som ikke er et tall
}
const adjustHeight = (event: Event) => {
  const textarea = event.target as HTMLTextAreaElement
  textarea.style.height = 'auto' // Reset høyden for å beregne riktig størrelse
  textarea.style.height = `${textarea.scrollHeight}px` // Sett høyden til innholdets høyde
}

const postItem = () => {
  console.log('Posting item')
}

//TODO: Fullføre metoden å kunne preview en item

const previewItem = () => {
  console.log('Previewing item')
}
</script>

<template>
  <div class="image-upload">
    <label for="file-input" class="upload-label">Upload image</label>
    <input id="file-input" type="file" accept="image/*" @change="handleImageUpload" class="file-input" />

    <div v-if="selectedImage" class="preview-container">
      <img :src="selectedImage" alt="Preview" class="preview-image" />
      <button @click="removeImage" class="remove-button">Remove</button>
    </div>
  </div>

  <div class="input-container">
    <label for="title-input">Title</label>
    <input
        id="title-input"
        v-model="itemTitle"
        type="text"
        class="input-field"
    />
  </div>

  <div class="description-container">
    <label for="description-input">Description</label>
    <textarea
        id="ad-description"
        v-model="itemDescription"
        @input="adjustHeight"
        class="description-textarea"
    ></textarea>
  </div>

  <div class="category-select">
    <label for="category">Category</label>
    <select id="category" v-model="selectedCategory" class="dropdown">
      <option v-for="category in categories" :key="category.id" :value="category.id">
        {{ category.name }}
      </option>
    </select>
  </div>

  <div class="price-input-container">
    <label for="price">Price</label>
    <div class="price-wrapper">
      <input
          id="price"
          v-model="itemPrice"
          @input="formatPrice"
          type="text"
          placeholder="0"
          class="price-input"
      />
      <span class="currency">kr</span>
    </div>
  </div>

  <div class="input-container">
    <label for="long-input">Longitude</label>
    <input
        id="long-input"
        v-model="itemLong"
        type="text"
        class="input-field"
    />
  </div>

  <div class="input-container">
    <label for="lat-input">Latitude</label>
    <input
        id="lat-input"
        v-model="itemLat"
        type="text"
        class="input-field"
    />
  </div>

  <div class="button-container">
    <button @click="postItem" class="button">Post</button>
    <button @click="previewItem" class="button">Preview</button>
  </div>
</template>

<style scoped>
.input-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 300px;
}

.input-field {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 16px;
}

.image-upload {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.upload-label {
  font-size: 16px;
  font-weight: bold;
}

.file-input {
  padding: 5px;
}

.preview-container {
  position: relative;
  max-width: 200px;
}

.preview-image {
  width: 100%;
  height: auto;
  border-radius: 8px;
  border: 1px solid #ccc;
}

.remove-button {
  position: absolute;
  top: 5px;
  right: 5px;
  background: red;
  color: white;
  border: none;
  padding: 5px;
  cursor: pointer;
  border-radius: 4px;
}

.description-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 400px;
}

.description-textarea {
  width: 100%;
  min-height: 50px; /* Startstørrelse */
  max-height: 300px; /* Sett en maksgrense om ønskelig */
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 16px;
  resize: none; /* Forhindrer manuell justering, siden vi gjør det automatisk */
  overflow: hidden; /* Skjuler rullefelt inntil det er nødvendig */
}

.category-select {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.dropdown {
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 16px;
}

.price-input-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 200px;
}

.price-wrapper {
  display: flex;
  align-items: center;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 5px 10px;
  background: white;
}

.price-input {
  flex: 1;
  border: none;
  outline: none;
  font-size: 16px;
  padding: 5px;
  text-align: left;
}

.currency {
  font-size: 16px;
  margin-left: 5px;
  color: #333;
}
</style>
