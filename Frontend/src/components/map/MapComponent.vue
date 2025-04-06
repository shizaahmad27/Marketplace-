<script setup lang="ts">
import { computed, onMounted, ref, watch } from 'vue'
import L from 'leaflet'
import { useItemStore } from '@/stores/itemStore'
import { useImageStore } from '@/stores/imageStore'
import { useFilterStore } from '@/stores/filterStore'
import { itemService } from '@/services/item/itemService'

const itemStore = useItemStore()
const imageStore = useImageStore()
const filterStore = useFilterStore()
const mapContainer = ref<HTMLDivElement | null>(null)
const map = ref<L.Map | null>(null)
const markers = ref<L.Marker[]>([])
const circle = ref<L.Circle | null>(null)
const isAddressLoading = ref(false)

const filteredItems = computed(() => filterStore.filteredItems)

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

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(map.value)

    updateMarkers(filteredItems.value)

    if (filterStore.filterAddress.address) {
      updateMapForAddress(filterStore.filterAddress.address, filterStore.filterAddress.range)
    }
  } else {
    console.error('Map container is not available')
  }
})

const updateMarkers = (items: Item[]) => {
  if (!map.value) return

  markers.value.forEach(marker => marker.remove())
  markers.value = []

  items.forEach((item) => {
    const lat = parseFloat(item.location.latitude)
    const lng = parseFloat(item.location.longitude)

    if (isNaN(lat) || isNaN(lng)) {
      console.warn('Invalid coordinates for item: ${item.id}')
      return
    }

    const getItemImage = (itemId: number) => {
      const image = imageStore.getImageByItemId(itemId)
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
      .addTo(map.value!)
      .bindPopup(popupContent, {
        className: 'custom-popup'
      })

    markers.value.push(marker)
    console.log('Marker added at: ', item.name, lat, lng)
  })
}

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

    const coordinates = await itemService.geocodeAddress(address)

    if (coordinates) {
      console.log('Addresses geocoded to: ${coordinates.latitude}, ${coordinates.longitude}')

      const lat = parseFloat(coordinates.location.latitude)
      const lng = parseFloat(coordinates.location.longitude)

      if (isNaN(lat) || isNaN(lng)) {
        console.warn('Invalid coordinates returned from geocoding')
        return
      }

      if (circle.value) {
        circle.value.remove()
      }

      circle.value = L.circle([lat, lng], {
        color: '#4264fb',
        fillColor: '#4264fb',
        fillOpacity: 0.2,
        radius: range * 1000
      }).addTo(map.value)

      map.value.flyTo([lat, lng], 13)
    }
  } catch (error) {
    console.error("Error updating address circle:", error)
  } finally {
    isAddressLoading.value = false
  }
}

watch(() => filterStore.filterAddress, (newFilter) => {
  updateMapForAddress(newFilter.address, newFilter.range)
}, { deep: true })

watch(filteredItems, (newItems) => {
  updateMarkers(newItems)
}, { deep: true })

const displayItems = computed(() => {
  const items = computed(() => itemStore.items)

  return items.value.map((item) => ({
    id: item.id,
    title: item.name,
    price: item.price,
  }))
})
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
