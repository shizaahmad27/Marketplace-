<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import L from 'leaflet'
import { useItemStore } from '@/stores/itemStore'
import { useImageStore } from '@/stores/imageStore'
import { useFilterStore } from '@/stores/filterStore'
import { Item } from '@/types/types'

import 'leaflet'

type SafeLeafletMap = L.Map & { _layers?: any };

const itemStore = useItemStore()
const imageStore = useImageStore()
const filterStore = useFilterStore()
const mapContainer = ref<HTMLDivElement | null>(null)
const map = ref<L.Map | null>(null)
const markers = ref<L.Marker[]>([])
const circle = ref<L.Circle | null>(null)
const isAddressLoading = ref(false)

// Get filtered items from the filter store
const filteredItems = computed(() => filterStore.filteredItems)

// Initialize map
onMounted(async () => {
  try {
    // await itemStore.fetchItems()
    // await imageStore.fetchImages()
    console.log('Items available: ', itemStore.items)
  } catch (error) {
    console.error('Error accessing items: ', error)
  }

  if (mapContainer.value) {
    map.value = L.map(mapContainer.value).setView([63.4305, 10.395], 13)
    console.log('Map initialized: ', map.value)

    const tileLayer = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    })

    if (map.value) {
      const safeMap = map.value as any;
      tileLayer.addTo(safeMap);
    }

    // Initial markers
    updateMarkers(filteredItems.value)

    // Check if there's an initial address filter to apply
    if (filterStore.filterAddress.address) {
      await updateMapForAddress(filterStore.filterAddress.address, filterStore.filterAddress.range)
    }
  } else {
    console.error('Map container is not available')
  }
})

// Function to update markers based on filtered items
const updateMarkers = (items: Item[]) => {
  if (!map.value) return

  // Clear existing markers
  markers.value.forEach(marker => marker.remove())
  markers.value = []

  // Add new markers
  items.forEach((item) => {
    const lat = parseFloat(item.location.latitude)
    const lng = parseFloat(item.location.longitude)

    if (isNaN(lat) || isNaN(lng)) {
      console.warn(`Invalid coordinates for item: ${item.id}`)
      return
    }

    const getItemImage = (itemId: number) => {
      const image = imageStore.getImageByItemId(itemId) as any
      return image ? `data:${image.fileType};base64,${image.data}` : null
    }

    const popupContent =
      `<div class="popup-container">
      ${getItemImage(item.id)?
        `<img
       src="${getItemImage(item.id)}"
       alt="${item.name}"
       class="item-image"
       onclick="window.location.href='/item/${item.id}'"
     />`: ''}
      <h2>${item.name}</h2>
      <p>${item.price} kr</p>
      <p>${item.briefDescription}</p>
      </div>`

    const marker = L.marker([lat, lng])

    if (map.value) {
      const safeMap = map.value as any;
      marker.addTo(safeMap);
      marker.bindPopup(popupContent, {
        className: 'custom-popup'
      });
    }

    markers.value.push(marker)
    console.log('Marker added at: ', item.name, lat, lng)
  })
}

// Function to update map based on address (using existing items)
const updateMapForAddress = async (address: string, range: number) => {
  if (!map.value || !address.trim()) {
    if (circle.value) {
      circle.value.remove()
      circle.value = null
    }
    return
  }

  try {
    isAddressLoading.value = true

    // First, trying to find an item with a matching address
    const addressLower = address.toLowerCase()
    const matchingItem = itemStore.items.find(item =>
      item.location.address.toLowerCase().includes(addressLower) ||
      (item.location.city && item.location.city.toLowerCase().includes(addressLower))
    )

    let lat, lng

    if (matchingItem) {
      // Using coordinates from the matching item
      lat = parseFloat(matchingItem.location.latitude)
      lng = parseFloat(matchingItem.location.longitude)
      console.log(`Found matching item with coordinates: ${lat}, ${lng}`)
    } else {
      // If no matching item found, only then using Nominatim geocoding
      console.log('No matching item found, geocoding address...')
      const geocodedCoords = await geocodeAddress(address)

      if (!geocodedCoords) {
        console.warn('Could not geocode address:', address)
        isAddressLoading.value = false
        return
      }

      lat = geocodedCoords.lat
      lng = geocodedCoords.lng
    }

    if (isNaN(lat) || isNaN(lng)) {
      console.warn('Invalid coordinates')
      isAddressLoading.value = false
      return
    }

    // Remove existing circle
    if (circle.value) {
      circle.value.remove()
    }

    // Create the circle
    const circleObj = L.circle([lat, lng], {
      color: '#4264fb',
      fillColor: '#4264fb',
      fillOpacity: 0.2,
      radius: range * 1000
    })

    // Add circle to map with type workarounde
    if (map.value) {
      const safeMap = map.value as any;
      circleObj.addTo(safeMap);
      circle.value = circleObj
    }

    // Center map on the address
    if (map.value) {
      map.value.flyTo([lat, lng], 13)
    }

    // Store coordinates in the filter store for distance calculations
    filterStore.setGeocodedCoordinates({
      latitude: lat.toString(),
      longitude: lng.toString()
    })
  } catch (error) {
    console.error("Error handling address: ", error)
  } finally {
    isAddressLoading.value = false
  }
}

// Only use geocoding as a fallback when no matching items are found
const geocodeAddress = async (address: string): Promise<{lat: number, lng: number} | null> => {
  try {
    const encodedQuery = encodeURIComponent(address)
    const url = `https://nominatim.openstreetmap.org/search?format=json&q=${encodedQuery}&limit=1`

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

    if (data && data.length > 0) {
      return {
        lat: parseFloat(data[0].lat),
        lng: parseFloat(data[0].lon)
      }
    }

    return null
  } catch (error) {
    console.error('Error geocoding address:', error)
    return null
  }
}

// Watch for changes in address filter
watch(() => filterStore.filterAddress, (newFilter) => {
  updateMapForAddress(newFilter.address, newFilter.range)
}, { deep: true })

// Watch for changes in filtered items
watch(filteredItems, (newItems) => {
  updateMarkers(newItems)
}, { deep: true })
</script>

<template>
  <div ref="mapContainer" class="map-element"></div>
  <div v-if="isAddressLoading" class="loading-overlay">
    <div class="loading-spinner"></div>
  </div>
</template>

<style>
.map-element {
  height: 100%;
  width: 100%;
  position: relative;
}

.item-image {
  width: 100%;
  object-fit: cover;
  border-radius: 8px;
  margin-bottom: 8px;
}

.popup-container {
  display: flex;
  flex-direction: column;
  align-items: end;
  height: auto;
}

.custom-popup .leaflet-popup-content {
  margin: 8px;
}
h2 {
  font-size: 1.6rem;
  margin: 0;
}
p {
  font-size: 1.2rem;
  margin: 0;
}

.loading-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(255, 255, 255, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media screen and (max-width: 768px) {
  h2 {
    font-size: 1.2rem;
  }

  p {
    font-size: 1rem;
  }

  .custom-popup .leaflet-popup-content {
    margin: 5px;
    max-width: 200px;
  }
}
</style>
