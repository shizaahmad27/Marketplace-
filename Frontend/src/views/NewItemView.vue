<template>
    <div class="form-container">
      <!-- Image Upload Section (unchanged) -->
      <div class="image-upload">
        <label for="file-input" class="upload-label">Upload image(s)</label>
        <input
          id="file-input"
          type="file"
          accept="image/*"
          multiple
          @change="handleImageUpload"
          class="file-input"
        />
        <div v-if="selectedImages.length > 0" class="preview-container">
          <div v-for="(img, index) in selectedImages" :key="index" class="preview-item">
            <img :src="img" alt="Preview" class="preview-image" />
            <button @click="removeImage(index)" class="remove-button">Remove</button>
          </div>
        </div>
      </div>

      <!-- Title Input (unchanged) -->
      <div class="input-container">
        <label for="title-input">Title*</label>
        <input id="title-input" v-model="itemTitle" type="text" class="input-field" />
      </div>

      <!-- Brief Description Textarea (NEW) -->
      <div class="description-container">
        <label for="brief-description-input">Brief Description* (summary of your item)</label>
        <textarea
          id="brief-description"
          v-model="itemBriefDescription"
          @input="adjustHeight"
          class="description-textarea"
          placeholder="A short summary of your item"
          maxlength="150"
        ></textarea>
        <small class="char-count">{{ itemBriefDescription.length }}/150 characters</small>
      </div>

      <!-- Full Description Textarea (MODIFIED) -->
      <div class="description-container">
        <label for="full-description-input">Full Description* (detailed information)</label>
        <textarea
          id="full-description"
          v-model="itemFullDescription"
          @input="adjustHeight"
          class="description-textarea"
          placeholder="Provide detailed information about your item"
        ></textarea>
      </div>

      <!-- Rest of the form remains unchanged -->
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

      <!-- Location Section (unchanged) -->
      <div class="location-section">
        <h3>Location</h3>
        <div class="input-container">
          <label for="street-address">Street Address*</label>
          <input
            id="street-address"
            v-model="streetAddress"
            type="text"
            class="input-field"
            placeholder="Storgata 1"
          />
        </div>
        <div class="input-container">
          <label for="postal-code">Postal Code</label>
          <input
            id="postal-code"
            v-model="postalCode"
            type="text"
            class="input-field"
            placeholder="0157"
          />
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

      <!-- Button Section (unchanged) -->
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

  <script setup lang="ts">
  import {computed, onMounted, ref} from 'vue'
  import {useCategoryStore} from '@/stores/categoryStore'
  import {useItemStore} from '@/stores/itemStore'
  import {useImageStore} from '@/stores/imageStore'
  import {Item, Role} from '@/types/types'
  import {useUserStore} from '@/stores/userStore'
  import userService from '@/services/user/userService'

  const itemStore = useItemStore()
  const categoryStore = useCategoryStore()
  const imageStore = useImageStore()
  const userStore = useUserStore()

  // Item fields
  const itemTitle = ref('')
  const itemBriefDescription = ref('') // New field for brief description
  const itemFullDescription = ref('') // Renamed from itemDescription
  const itemPrice = ref<number | null>(null)
  const itemLong = ref<number | null>(null)
  const itemLat = ref<number | null>(null)

  // Location fields
  const streetAddress = ref('')
  const postalCode = ref('')
  const city = ref('')
  const country = ref('Norway') // Default to Norway

  const selectedCategory = ref<number | null>(null)

  // For multiple images: store both preview URLs and File objects.
  const selectedImages = ref<string[]>([]) // Array of preview URLs
  const imageFiles = ref<File[]>([]) // Array of actual File objects

  const locationError = ref('')
  const isAddressConverting = ref(false)

  const categories = computed(() => categoryStore.categories)

  onMounted(() => {
    // Load categories if not already loaded
    if (categories.value.length === 0) {
      categoryStore.fetchCategories()
    }
  })

  // Allow multiple file selection
  const handleImageUpload = (event: Event) => {
    const files = (event.target as HTMLInputElement).files
    if (files && files.length > 0) {
      for (let i = 0; i < files.length; i++) {
        console.log("image size")
        const file = files[i]
        imageFiles.value.push(file)
        // Create a preview URL for each file
        const previewUrl = URL.createObjectURL(file)
        selectedImages.value.push(previewUrl)
      }
    }
  }

  // Remove a specific image by index
  const removeImage = (index: number) => {
    selectedImages.value.splice(index, 1)
    imageFiles.value.splice(index, 1)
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
      console.log('Fetching coordinates with URL:', url)

      const response = await fetch(url, {
        headers: {
          Accept: 'application/json',
          'User-Agent': 'YourApp/1.0',
        },
      })

      if (!response.ok) {
        throw new Error('Network response was not ok')
      }

      const data = await response.json()
      console.log('OSM response data:', data)

      if (data && data.length > 0) {
        itemLat.value = parseFloat(data[0].lat)
        itemLong.value = parseFloat(data[0].lon)
        console.log('Parsed Coordinates:', itemLat.value, itemLong.value)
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
    streetAddress.value = 'Høgskoleringen 5'
    postalCode.value = '7034'
    city.value = 'Trondheim'
    country.value = 'Norway'

    const success = await convertAddressToCoordinates()

    if (success) {
      console.log('Geocoding works correctly!')
      console.log(
        `Address: ${streetAddress.value}, ${postalCode.value} ${city.value}, ${country.value}`,
      )
      console.log(`Coordinates: ${itemLat.value}, ${itemLong.value}`)
    } else {
      console.log('Geocoding failed')
      console.log('Error:', locationError.value)
    }
  }

  // Post the new item and then upload each image (with item containing only id)
  const postItem = async () => {
    if (
      !itemTitle.value ||
      !itemBriefDescription.value ||  // Check brief description
      !itemFullDescription.value ||   // Check full description
      itemPrice.value === null ||
      !selectedCategory.value ||
      imageFiles.value.length === 0
    ) {
      alert('Please fill out all required fields!')
      return
    }

    try {
      const userData = await userService.getUserProfile()
      if (!userData || !userData.id) {
        alert('Unable to get user profile. Please log in again.')
        return
      }

      // Convert address to coordinates
      const locationSuccess = await convertAddressToCoordinates()
      if (!locationSuccess) {
        alert('Could not determine location coordinates. Please check the address.')
        return
      }

      const selectedCategoryObject = categoryStore.categories.find(
        (cat) => cat.id === selectedCategory.value,
      )
      if (!selectedCategoryObject) {
        alert('Invalid category selected!')
        return
      }

      console.log("User ID: " + userData.id)

      // Updated to use both brief and full descriptions
      const newItem: Omit<Item, 'id'> = {
        name: itemTitle.value,
        briefDescription: itemBriefDescription.value,
        fullDescription: itemFullDescription.value,
        price: itemPrice.value,
        archived: false,
        status: 'AVAILABLE',
        category: selectedCategoryObject,
        location: {
          id: 0,
          longitude: itemLong.value ? itemLong.value.toString() : '',
          latitude: itemLat.value ? itemLat.value.toString() : '',
          address: streetAddress.value,
          city: city.value,
          areaCode: postalCode.value,
          country: country.value,
        },
        seller: {
          id: userData.id,
          username: '',
          email: '',
          role: Role.USER,
          firstname: '',
          lastname: '',
          password: '',
        },
      }
      // Create the item first using the itemStore
      const itemId = await itemStore.addItem(newItem)
      console.log('Created item:', itemId)

      // Loop over each image file, create a FormData payload with the file and associated item id,
      // and send it to the backend via the imageStore.
      for (const file of imageFiles.value) {
        const formData = new FormData()
        formData.append('image', file)
        formData.append('item', itemId.toString())
        console.log('Uploading image with FormData:', formData)
        await imageStore.addImage(formData)
      }

      alert('Item posted successfully!')

      // Reset form fields
      itemTitle.value = ''
      itemBriefDescription.value = '' // Reset brief description
      itemFullDescription.value = '' // Reset full description
      itemPrice.value = null
      selectedCategory.value = null
      selectedImages.value = []
      imageFiles.value = []
      streetAddress.value = ''
      postalCode.value = ''
      city.value = ''
      itemLong.value = null
      itemLat.value = null
    } catch (e) {
      console.error('Error posting item:', e)
      alert('An error occurred while posting the item. Please try again.')
      return
    }
  }

  const previewItem = async () => {
    await convertAddressToCoordinates()
    console.log({
      title: itemTitle.value,
      briefDescription: itemBriefDescription.value,
      fullDescription: itemFullDescription.value,
      price: itemPrice.value,
      images: selectedImages.value,
      categoryId: selectedCategory.value,
      address: `${streetAddress.value}, ${postalCode.value} ${city.value}, ${country.value}`,
      coordinates: {
        latitude: itemLat.value,
        longitude: itemLong.value,
      },
    })
  }
  </script>

  <style scoped>
  /* Existing styles... */

  /* Add style for character count */
  .char-count {
    text-align: right;
    color: #666;
    font-size: 0.8rem;
    margin-top: 4px;
  }

  /* Main form container */
  .form-container {
    max-width: 800px;
    margin: 0 auto;
    padding: 2rem;
    background-color: #ffffff;
    border-radius: 12px;
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  }

  /* Section headers */
  h3 {
    font-size: 1.25rem;
    font-weight: 600;
    color: #333;
    margin-top: 1.5rem;
    margin-bottom: 1rem;
    border-bottom: 1px solid #e0e0e0;
    padding-bottom: 0.5rem;
  }

  /* Label styling */
  label {
    display: block;
    font-weight: 500;
    color: #333;
    margin-bottom: 0.5rem;
    font-size: 0.95rem;
  }

  /* Input fields */
  .input-field, .dropdown, .price-input {
    width: 100%;
    padding: 0.75rem;
    border: 1px solid #d1d5db;
    border-radius: 8px;
    font-size: 1rem;
    transition: border-color 0.2s, box-shadow 0.2s;
    margin-bottom: 1.25rem;
  }

  .input-field:focus, .dropdown:focus, .price-input:focus, .description-textarea:focus {
    border-color: #4f46e5;
    box-shadow: 0 0 0 2px rgba(79, 70, 229, 0.1);
    outline: none;
  }

  /* Input containers */
  .input-container, .description-container, .price-input-container, .category-select {
    margin-bottom: 1.25rem;
  }

  /* Price input specific styling */
  .price-wrapper {
    display: flex;
    align-items: center;
    position: relative;
  }

  .price-input {
    padding-right: 2.5rem;
  }

  .currency {
    position: absolute;
    right: 0.75rem;
    color: #6b7280;
    font-weight: 500;
  }

  /* Textarea styling */
  .description-textarea {
    width: 100%;
    min-height: 100px;
    padding: 0.75rem;
    border: 1px solid #d1d5db;
    border-radius: 8px;
    font-size: 1rem;
    font-family: inherit;
    resize: vertical;
    transition: border-color 0.2s, box-shadow 0.2s;
  }

  /* Character count styling */
  .char-count {
    text-align: right;
    color: #6b7280;
    font-size: 0.8rem;
    margin-top: 0.25rem;
  }

  /* Image upload section */
  .image-upload {
    margin-bottom: 1.5rem;
    padding: 1.5rem;
    border: 2px dashed #d1d5db;
    border-radius: 8px;
    text-align: center;
    background-color: #f9fafb;
    transition: border-color 0.2s;
  }

  .image-upload:hover {
    border-color: #4f46e5;
  }

  .upload-label {
    display: inline-block;
    padding: 0.75rem 1.5rem;
    background-color: #4f46e5;
    color: white;
    border-radius: 6px;
    cursor: pointer;
    font-weight: 500;
    transition: background-color 0.2s;
  }

  .upload-label:hover {
    background-color: #4338ca;
  }

  .file-input {
    display: none;
  }

  /* Image preview section */
  .preview-container {
    display: flex;
    flex-wrap: wrap;
    gap: 1rem;
    margin-top: 1.5rem;
  }

  .preview-item {
    position: relative;
    width: 150px;
    height: 150px;
    border-radius: 8px;
    overflow: hidden;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  }

  .preview-image {
    width: 100%;
    height: 100%;
    object-fit: cover;
  }

  .remove-button {
    position: absolute;
    top: 0.5rem;
    right: 0.5rem;
    background-color: rgba(255, 255, 255, 0.8);
    color: #ef4444;
    border: none;
    border-radius: 50%;
    width: 28px;
    height: 28px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    font-size: 0.8rem;
    transition: background-color 0.2s;
  }

  .remove-button:hover {
    background-color: rgba(255, 255, 255, 1);
  }

  /* Location section */
  .location-section {
    background-color: #f9fafb;
    padding: 1.5rem;
    border-radius: 8px;
    margin-bottom: 1.5rem;
  }

  .coordinates-display {
    margin-top: 0.5rem;
    font-size: 0.85rem;
    color: #6b7280;
  }

  /* Error message */
  .error-message {
    color: #ef4444;
    font-size: 0.9rem;
    margin-top: 0.5rem;
    margin-bottom: 0.5rem;
  }

  /* Button styles */
  .button-container {
    display: flex;
    gap: 1rem;
    margin-top: 2rem;
    flex-wrap: wrap;
  }

  .button {
    padding: 0.75rem 1.5rem;
    border-radius: 8px;
    font-weight: 500;
    font-size: 1rem;
    cursor: pointer;
    transition: all 0.2s;
    border: none;
  }

  .post-button {
    background-color: #4f46e5;
    color: white;
    flex: 1;
  }

  .post-button:hover {
    background-color: #4338ca;
  }

  .post-button:disabled {
    background-color: #a5b4fc;
    cursor: not-allowed;
  }

  .preview-button {
    background-color: #f3f4f6;
    color: #4b5563;
    border: 1px solid #d1d5db;
  }

  .preview-button:hover {
    background-color: #e5e7eb;
  }

  .test-button {
    background-color: #f3f4f6;
    color: #4b5563;
    border: 1px solid #d1d5db;
  }

  .test-button:hover {
    background-color: #e5e7eb;
  }

  /* Responsive adjustments */
  @media (max-width: 640px) {
    .form-container {
      padding: 1.5rem;
    }

    .button-container {
      flex-direction: column;
    }

    .button {
      width: 100%;
    }

    .preview-item {
      width: 120px;
      height: 120px;
    }
  }

  /* General form section spacing */
  .category-select, .price-input-container {
    margin-bottom: 1.5rem;
  }

  /* Add some visual separation between sections */
  .form-container > div + div {
    margin-top: 1rem;
  }
  </style>
