<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'
import { useItemStore } from '@/stores/itemStore'
import type { Item } from "@/types/types";

const itemStore = useItemStore()
const categoryStore = useCategoryStore()

const itemTitle = ref('')
const itemDescription = ref('')
const itemPrice = ref<number | null>(null)
const itemLong = ref<number | null>(null)
const itemLat = ref<number | null>(null)

// New location fields
const streetAddress = ref('')
const postalCode = ref('')
const city = ref('')
const country = ref('Norway') // Default to Norway

const selectedCategory = ref<number | null>(null)
const selectedImage = ref<string | null>(null)
const imageFile = ref<File | null>(null)
const locationError = ref('')
const isAddressConverting = ref(false)

const categories = computed(() => categoryStore.categories)

onMounted(() => {
  // Load categories if needed
  if (categories.value.length === 0) {
    categoryStore.fetchCategories()
  }
})

const handleImageUpload = (event: Event) => {
  const file = (event.target as HTMLInputElement).files?.[0]
  if (file) {
    imageFile.value = file
    selectedImage.value = URL.createObjectURL(file)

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

const formatPrice = () => {
  if (itemPrice.value !== null) {
    itemPrice.value = Number(itemPrice.value.toString().replace(/\D/g, ''))
  }
}

const adjustHeight = (event: Event) => {
  const textarea = event.target as HTMLTextAreaElement
  textarea.style.height = 'auto'
  textarea.style.height = `${textarea.scrollHeight}px`
}

// Convert address to coordinates using Nominatim API (OpenStreetMap)
const convertAddressToCoordinates = async (): Promise<boolean> => {
  isAddressConverting.value = true
  locationError.value = ''

  if (!streetAddress.value || !city.value) {
    locationError.value = 'Please enter at least street and city'
    isAddressConverting.value = false
    return false
  }

  try {
    const query = `${streetAddress.value}, ${postalCode.value} ${city.value}, ${country.value}`
    const encodedQuery = encodeURIComponent(query)
    const url = `https://nominatim.openstreetmap.org/search?format=json&q=${encodedQuery}&limit=1`

    const response = await fetch(url, {
      headers: {
        'Accept': 'application/json',
        'User-Agent': 'YourApp/1.0' // Required by Nominatim ToS
      }
    })

    if (!response.ok) {
      throw new Error('Network response was not ok')
    }

    const data = await response.json()

    if (data && data.length > 0) {
      itemLat.value = parseFloat(data[0].lat)
      itemLong.value = parseFloat(data[0].lon)
      isAddressConverting.value = false
      return true
    } else {
      locationError.value = 'Address not found. Please check and try again.'
      isAddressConverting.value = false
      return false
    }
  } catch (error) {
    console.error('Error converting address:', error)
    locationError.value = 'Error converting address to coordinates'
    isAddressConverting.value = false
    return false
  }
}

const testGeocoding = async () => {
  // Test with a known address
  streetAddress.value = "Høgskoleringen 5"
  postalCode.value = "7034"
  city.value = "Trondheim"
  country.value = "Norway"

  const success = await convertAddressToCoordinates()

  if (success) {
    console.log(" Geocoding works correctly!")
    console.log(`Address: ${streetAddress.value}, ${postalCode.value} ${city.value}, ${country.value}`)
    console.log(`Coordinates: ${itemLat.value}, ${itemLong.value}`)
  } else {
    console.log(" Geocoding failed")
    console.log("Error:", locationError.value)
  }
}

const postItem = async () => {
  if (!itemTitle.value || !itemDescription.value || itemPrice.value === null || !selectedCategory.value || !selectedImage.value) {
    alert('Please fill out all required fields!')
    return
  }

  // Convert address to coordinates
  const locationSuccess = await convertAddressToCoordinates()
  if (!locationSuccess) {
    alert('Could not determine location coordinates. Please check the address.')
    return
  }

  const selectedCategoryObject = categoryStore.categories.find(cat => cat.id === selectedCategory.value)

  if (!selectedCategoryObject) {
    alert('Invalid category selected!')
    return
  }

  const newItem: Omit<Item, "id"> = {
    name: itemTitle.value,
    briefDescription: itemDescription.value,
    fullDescription: itemDescription.value,
    price: itemPrice.value,
    archived: false,
    status: "available",
    category: selectedCategoryObject,
    location: {
      id: 0,
      longitude: itemLong.value!,
      latitude: itemLat.value!
    },
    seller: { id: 1, username: "testUser", email: "test@example.com", role: "USER" }
  }

  itemStore.addItem(newItem);
  alert('Item posted successfully!')

  // Reset form
  itemTitle.value = ''
  itemDescription.value = ''
  itemPrice.value = null
  selectedCategory.value = null
  selectedImage.value = null
  streetAddress.value = ''
  postalCode.value = ''
  city.value = ''
  itemLong.value = null
  itemLat.value = null
}

const previewItem = async () => {
  await convertAddressToCoordinates()
  console.log({
    title: itemTitle.value,
    description: itemDescription.value,
    price: itemPrice.value,
    imageUrl: selectedImage.value,
    categoryId: selectedCategory.value,
    address: `${streetAddress.value}, ${postalCode.value} ${city.value}, ${country.value}`,
    coordinates: {
      latitude: itemLat.value,
      longitude: itemLong.value
    }
  })
}
</script>

<template>
  <div class="form-container">
    <div class="image-upload">
      <label for="file-input" class="upload-label">Upload image</label>
      <input id="file-input" type="file" accept="image/*" @change="handleImageUpload" class="file-input" />

      <div v-if="selectedImage" class="preview-container">
        <img :src="selectedImage" alt="Preview" class="preview-image" />
        <button @click="removeImage" class="remove-button">Remove</button>
      </div>
    </div>

    <div class="input-container">
      <label for="title-input">Title*</label>
      <input id="title-input" v-model="itemTitle" type="text" class="input-field" />
    </div>

    <div class="description-container">
      <label for="description-input">Description*</label>
      <textarea id="ad-description" v-model="itemDescription" @input="adjustHeight" class="description-textarea"></textarea>
    </div>

    <div class="category-select">
      <label for="category">Category*</label>
      <select id="category" v-model="selectedCategory" class="dropdown">
        <option value="" disabled selected>Select a category</option>
        <option v-for="category in categories" :key="category.id" :value="category.id">
          {{ category.name }}
        </option>
      </select>
    </div>

    <div class="price-input-container">
      <label for="price">Price*</label>
      <div class="price-wrapper">
        <input id="price" v-model="itemPrice" @input="formatPrice" type="text" placeholder="0" class="price-input" />
        <span class="currency">kr</span>
      </div>
    </div>

    <div class="location-section">
      <h3>Location</h3>

      <div class="input-container">
        <label for="street-address">Street Address*</label>
        <input id="street-address" v-model="streetAddress" type="text" class="input-field" placeholder="Storgata 1" />
      </div>

      <div class="input-container">
        <label for="postal-code">Postal Code</label>
        <input id="postal-code" v-model="postalCode" type="text" class="input-field" placeholder="0157" />
      </div>

      <div class="input-container">
        <label for="city">City*</label>
        <input id="city" v-model="city" type="text" class="input-field" placeholder="Oslo" />
      </div>

      <div class="input-container">
        <label for="country">Country</label>
        <input id="country" v-model="country" type="text" class="input-field" />
      </div>

      <div v-if="locationError" class="error-message">
        {{ locationError }}
      </div>

      <div v-if="itemLat && itemLong" class="coordinates-display">
        <small>Coordinates: {{ itemLat }}, {{ itemLong }}</small>
      </div>
    </div>

    <div class="button-container">
      <button @click="postItem" class="button post-button" :disabled="isAddressConverting">
        <span v-if="isAddressConverting">Processing...</span>
        <span v-else>Post Item</span>
      </button>
      <button @click="previewItem" class="button preview-button">Preview</button>
      <button @click="testGeocoding" class="button test-button">Test Geocoding</button>

    </div>
  </div>
</template>

<style scoped>
.form-container {
  max-width: 600px;
  margin: 0 auto;
  padding: 20px;
}

.input-container {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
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
  margin-bottom: 20px;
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
  margin-bottom: 16px;
}

.description-textarea {
  width: 100%;
  min-height: 50px;
  max-height: 300px;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 4px;
  font-size: 16px;
  resize: none;
  overflow: hidden;
}

.category-select {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 16px;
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
  margin-bottom: 16px;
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

.location-section {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #eee;
  border-radius: 8px;
  background-color: #f9f9f9;
}

.location-section h3 {
  margin-top: 0;
  margin-bottom: 15px;
  color: #333;
}

.coordinates-display {
  margin-top: 10px;
  color: #666;
}

.error-message {
  color: red;
  margin: 10px 0;
  font-size: 14px;
}

.button-container {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.button {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
}

.post-button {
  background-color: #4CAF50;
  color: white;
}

.post-button:hover {
  background-color: #45a049;
}

.post-button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.preview-button {
  background-color: #2196F3;
  color: white;
}

.preview-button:hover {
  background-color: #0b7dda;
}
</style>
