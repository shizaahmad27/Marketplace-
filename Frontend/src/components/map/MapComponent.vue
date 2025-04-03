<script setup lang="ts">
import { onMounted, ref } from "vue";
import L from "leaflet";
import { useItemStore } from "@/stores/itemStore";

const itemStore = useItemStore();
const mapContainer = ref<HTMLDivElement | null>(null);

onMounted(async() => {
  try {
    await itemStore.fetchItems();
    console.log('Items fetched: ', itemStore.items);
  } catch (error) {
    console.error('Error fetching items: ', error);
  }

  if (mapContainer.value) {
    const map = L.map(mapContainer.value).setView([63.4305, 10.395], 13);
    console.log('Map initialized: ', map);

    L.tileLayer("https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png", {
      attribution: '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
    }).addTo(map);

    itemStore.items.forEach(item => {
      const lat = parseFloat(item.location.latitude);
      const lng = parseFloat(item.location.longitude);

      const popupContent = `<div>
          <h2>${item.name}</h2>
          <p>${item.price} kr</p>
          <p>${item.briefDescription}</p>
        </div>`;

      L.marker([lat, lng]).addTo(map)
        .bindPopup(popupContent);

      console.log('Marker added at: ', item.name, lat, lng);
    });
  } else {
    console.error('Map container is not available');
  }
});
</script>

<template>
  <div ref="mapContainer" style="height: 650px; width: 100%;"></div>
</template>
