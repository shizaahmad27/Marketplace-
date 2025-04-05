<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import L from 'leaflet'
import { useItemStore } from '@/stores/itemStore'
import { useImageStore } from '@/stores/imageStore'

const itemStore = useItemStore()
const imageStore = useImageStore()
const mapContainer = ref<HTMLDivElement | null>(null)

onMounted(async () => {
  try {
    // await itemStore.fetchItems()
    // await imageStore.fetchImages()
    console.log('Items fetched: ', itemStore.items)
  } catch (error) {
    console.error('Error fetching items: ', error)
  }

  if (mapContainer.value) {
    const map = L.map(mapContainer.value).setView([63.4305, 10.395], 13)
    console.log('Map initialized: ', map)

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution:
        '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
    }).addTo(map)

    itemStore.items.forEach((item) => {
      const lat = parseFloat(item.location.latitude)
      const lng = parseFloat(item.location.longitude)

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
      L.marker([lat, lng]).addTo(map).bindPopup(popupContent, {
        className: 'custom-popup'
      })

      console.log('Marker added at: ', item.name, lat, lng)
    })
  } else {
    console.error('Map container is not available')
  }
})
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
</template>

<style>
.map-element {
  height: 100%;
  width: 100%;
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
