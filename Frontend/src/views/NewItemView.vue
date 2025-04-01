<script setup lang="ts">
import { ref, computed } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'
import { useItemStore } from '@/stores/itemStore'
import type { Item } from "@/types/types";

const itemStore = useItemStore()
const categoryStore = useCategoryStore()

const itemTitle = ref('')
const itemDescription = ref('')
const itemPrice = ref<number | null>(null)
const itemLong = ref()
const itemLat = ref()
const selectedCategory = ref<number | null>(null)

const selectedImage = ref<string | null>(null) // Forhåndsvisning av bildet
const imageFile = ref<File | null>(null) // Lagre filen

const categories = computed(() => categoryStore.categories)

const handleImageUpload = (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (file) {
    imageFile.value = file
    selectedImage.value = URL.createObjectURL(file) // Preview image

    // Convert file to Base64 for storage
    const reader = new FileReader()
    reader.readAsDataURL(file)
    reader.onload = () => {
      selectedImage.value = reader.result as string
    }
  }
}

const removeImage = () => {
  selectedImage.value = null
  imageFile.value = null
}

// Sørger for at prisen kun inneholder tall
const formatPrice = () => {
  if (itemPrice.value !== null) {
    itemPrice.value = Number(itemPrice.value.toString().replace(/\D/g, ''))
  }
}

// Utvider tekstfeltet dynamisk basert på innhold
const adjustHeight = (event: Event) => {
  const textarea = event.target as HTMLTextAreaElement
  textarea.style.height = 'auto'
  textarea.style.height = `${textarea.scrollHeight}px`
}

// Post item til store
const postItem = () => {
  if (!itemTitle.value || !itemDescription.value || itemPrice.value === null || !selectedCategory.value || !selectedImage.value) {
    alert('Please fill out all fields!')
    return
  }

  const selectedCategoryObject = categoryStore.categories.find(cat => cat.id === selectedCategory.value)

  if (!selectedCategoryObject) {
    alert('Ugyldig kategori valgt!')
    return
  }

  const newItem: Omit<Item, "id"> = {
    name: itemTitle.value,
    briefDescription: itemDescription.value,
    fullDescription: itemDescription.value,
    price: itemPrice.value,
    archived: false,
    status: "available",
    category: selectedCategoryObject,  // Send the full category object
    location: { id: 0, longitude: itemLong.value, latitude: itemLat.value },
    seller: { id: 1, username: "testUser", email: "test@example.com", role: "USER" }
  }

  await itemStore.addItem(newItem);

  alert('Add posted!')

  itemTitle.value = ''
  itemDescription.value = ''
  itemPrice.value = null
  selectedCategory.value = null
  selectedImage.value = null
}

// TODO: Implementer forhåndsvisning av annonsen
const previewItem = () => {
  console.log({
    title: itemTitle.value,
    description: itemDescription.value,
    price: itemPrice.value,
    imageUrl: selectedImage.value,
    categoryId: selectedCategory.value
  })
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
    <input id="title-input" v-model="itemTitle" type="text" class="input-field" />
  </div>

  <div class="description-container">
    <label for="description-input">Description</label>
    <textarea id="ad-description" v-model="itemDescription" @input="adjustHeight" class="description-textarea"></textarea>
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
      <input id="price" v-model="itemPrice" @input="formatPrice" type="text" placeholder="0" class="price-input" />
      <span class="currency">kr</span>
    </div>
  </div>

  <div class="input-container">
    <label for="long-input">Longitude</label>
    <input id="long-input" v-model="itemLong" type="text" class="input-field" />
  </div>

  <div class="input-container">
    <label for="lat-input">Latitude</label>
    <input id="lat-input" v-model="itemLat" type="text" class="input-field" />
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
