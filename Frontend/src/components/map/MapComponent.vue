<script setup lang="ts">
/**
 * MapComponent.vue
 *
 * A Vue component for displaying items on an interactive map using Leaflet.
 * Features include displaying item markers with popups, filtering items based on location,
 * circle radius visualization for distance filtering and address geocoding.
 */

import { computed, onMounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import L from 'leaflet'
import { useItemStore } from '@/stores/itemStore'
import { useImageStore } from '@/stores/imageStore'
import { useFilterStore } from '@/stores/filterStore'
import { Item } from '@/types/types'
import { useI18n } from 'vue-i18n'
import { translateText } from '@/services/translation/translationService'

/**  Store instances for accessing global state */
const itemStore = useItemStore()
const imageStore = useImageStore()
const filterStore = useFilterStore()
const { locale } = useI18n()
const translatedPopupContent = ref<Record<number, { name: string, description: string }>>({})


const route = useRoute()
/** Template refs and component state */
const mapContainer = ref<HTMLDivElement | null>(null) // Reference to the map container element
const map = ref<L.Map | null>(null) // The Leaflet map instance
const markers = ref<L.Marker[]>([]) // Collection of item markers on the map
const circle = ref<L.Circle | null>(null) // Circle representing the distance filter
const isAddressLoading = ref(false) // Loading state for address geocoding
const defaultCenter = ref<[number, number]>([63.4305, 10.395]) // Default map center coordinates (Trondheim, Norway)
const focusedItemMarker = ref<L.Marker | null>(null) // Reference to the focused item's marker

/**
 * Computed property that retrieves filtered items from the filter store
 * This will automatically update when the filtered items change
 */
const filteredItems = computed(() => filterStore.filteredItems)

/**
 * Lifecycle hook that runs after the component is mounted to the DOM
 * Initializes the map and sets up initial markers
 */
onMounted(async () => {
  try {
    // Log available items for debugging
    console.log('Items available: ', itemStore.items)
  } catch (error) {
    console.error('Error accessing items: ', error)
  }

  // Initialize the map after component is mounted
  initializeMap()

  // Check for query parameters to focus on a specific item
  await handleQueryParameters()
})

/**
 * Handles query parameters passed from ItemView component
 * Will focus the map on a specific item's location if provided
 */
const handleQueryParameters = async () => {
  if (!map.value) return

  const itemId = route.query.itemId

  // If an item ID was provided, find the item and focus on it
  if (itemId) {
    const id = parseInt(itemId as string)
    const item = itemStore.getItemById(id)

    if (item) {
      const lat = parseFloat(item.location.latitude)
      const lng = parseFloat(item.location.longitude)

      if (!isNaN(lat) && !isNaN(lng)) {
        // Focus on the item and ensure its popup is open
        focusOnItem(item, lat, lng)
        return
      }
    }
  }

  // If an address was provided but no coordinates, try to geocode it
  if (route.query.address && (!route.query.lat || !route.query.lng)) {
    const address = route.query.address as string
    const coords = await geocodeAddress(address)

    if (coords) {
      focusOnCoordinates(coords.lat, coords.lng)

      storeCoordinates(coords.lat, coords.lng)
      filterStore.setAddress(address)
      filterStore.setLocationFilter(true)
    }
  }
}

/**
 * Focuses the map on specific coordinates
 * Creates a highlight effect to draw attention to the location
 *
 * @param lat - Latitude coordinate
 * @param lng - Longitude coordinate
 */
const focusOnCoordinates = (lat: number, lng: number) => {
  if (!map.value) return

  // Fly to the location with a closer zoom for better visibility
  map.value.flyTo([lat, lng], 15, {
    duration: 1.5
  })
}

/**
 * Focuses the map on a specific item
 * Ensures the item's popup is opened to show its details
 *
 * @param item - The item to focus on
 * @param lat - Latitude coordinate
 * @param lng - Longitude coordinate
 */
const focusOnItem = (item: Item, lat: number, lng: number) => {
  if (!map.value) return

  // Fly to the item location
  map.value.flyTo([lat, lng], 15, {
    duration: 1.5
  })

  // Find the marker for this item
  const existingMarker = markers.value.find(marker => {
    const markerLatLng = marker.getLatLng()

    // Use a small tolerance to account for floating point imprecision
    const latMatches = Math.abs(markerLatLng.lat - lat) < 0.0001
    const lngMatches = Math.abs(markerLatLng.lng - lng) < 0.0001

    return latMatches && lngMatches
  })

  // If we found the marker, open its popup
  if (existingMarker) {
    setTimeout(() => {
      existingMarker.openPopup()
    }, 1500) // Wait for the flyTo animation to complete
  } else {
    // If the marker doesn't exist yet (filtering might be applied)
    // Create a special highlighted marker for this item
    const highlightedMarker = createItemMarker(item, lat, lng)
    focusedItemMarker.value = highlightedMarker

    // Open the popup immediately
    setTimeout(() => {
      highlightedMarker.openPopup()
    }, 1500)
  }
}

/**
 * Initializes the Leaflet map with base layers and initial state
 * Sets up the map view, adds tile layers, and places initial markers
 */
const initializeMap = () => {
  if (!mapContainer.value) {
    console.error('Map container is not available')
    return
  }

  // Create map instance with default center and zoom level
  map.value = L.map(mapContainer.value).setView(defaultCenter.value, 13)
  console.log('Map initialized: ', map.value)

  // Add OpenStreetMap tile layer
  const tileLayer = L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
    attribution:
      '&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors',
  })

  // Add tile layer to map with type safety workaround
  if (map.value) {
    const safeMap = map.value as any
    tileLayer.addTo(safeMap)
  }

  // First disable location filtering when map initializes
  filterStore.setLocationFilter(false)

  // Add markers for all items (not filtered by location)
  updateMarkers(filteredItems.value)

  // Only show address filter circle if an address is explicitly set
  if (filterStore.filterAddress.address) {
    updateMapForAddress(filterStore.filterAddress.address, filterStore.filterAddress.range)
  }

  if (map.value) {
    map.value.on('click', handleMapClick)
  }
}

/**
 * Handles click events on the map
 * Moves the circle to the clicked location and updates coordinates in the filter store
 *
 * @param e - The Leaflet mouse event containing click coordinates
 */
const handleMapClick = (e: L.LeafletMouseEvent) => {
  const { lat, lng } = e.latlng

  // Create circle at the clicked location
  const range = filterStore.filterAddress.range
  createCircle([lat, lng], range)

  // Store the coordinates for filtering
  storeCoordinates(lat, lng)

  // Clear any address in the filter
  filterStore.setAddress('')

  // Apply the location filter when map is clicked
  filterStore.setLocationFilter(true)

  console.log(`Circle moved to: ${lat}, ${lng} with range ${range}km. Location filter applied.`)
}

/**
 * Calculates appropriate zoom level based on the circle radius
 * @param radiusInKm - The radius in kilometers
 * @returns The zoom level value (8-14)
 */
const calculateZoomLevel = (radiusInKm: number): number => {
  if (radiusInKm <= 1) return 14
  if (radiusInKm <= 3) return 13
  if (radiusInKm <= 8) return 12
  if (radiusInKm <= 15) return 11
  if (radiusInKm <= 30) return 10
  if (radiusInKm <= 50) return 9
  if (radiusInKm <= 70) return 8
  if (radiusInKm <= 90) return 7
  if (radiusInKm <= 100) return 7
  return 7 // For very large radiuses
}

/**
 * Creates and adds a circle to the map representing the search/filter radius
 * Removes any existing circle before creating a new one
 *
 * @param center - The center point coordinates
 * @param range - The radius range in kilometers
 * @returns The created circle object
 */
const createCircle = (center: L.LatLngExpression, range: number) => {
  // Remove existing circle
  if (circle.value) {
    circle.value.remove()
  }

  // Create the circle with styling
  const circleObj = L.circle(center, {
    color: '#4264fb',
    fillColor: '#4264fb',
    fillOpacity: 0.2,
    radius: range * 1000  // Convert km to meters
  })

  // Add circle to map with type safety workaround
  if (map.value) {
    const safeMap = map.value as any
    circleObj.addTo(safeMap)
    circle.value = circleObj
  }

  return circleObj
}

/**
 * Removes any existing circle from the map
 * Used when location filtering is disabled
 */
const removeCircle = () => {
  if (circle.value) {
    circle.value.remove()
    circle.value = null
  }
}

/**
 * Stores location coordinates in the filter store for distance-based filtering
 *
 * @param lat - Latitude coordinate
 * @param lng - Longitude coordinate
 */
const storeCoordinates = (lat: number, lng: number) => {
  filterStore.setGeocodedCoordinates({
    latitude: lat.toString(),
    longitude: lng.toString()
  })
}

/**
 * Updates map markers based on the filtered items
 * Removes existing markers and creates new ones
 *
 * @param items - Array of items to display on the map
 */
const updateMarkers = (items: Item[]) => {
  if (!map.value) return

  // Clear existing markers
  markers.value.forEach(marker => marker.remove())
  markers.value = []

  // Clean up focused item marker if it exists
  if (focusedItemMarker.value) {
    focusedItemMarker.value.remove()
    focusedItemMarker.value = null
  }

  // Add new markers for each item
  items.forEach((item) => {
    const lat = parseFloat(item.location.latitude)
    const lng = parseFloat(item.location.longitude)

    // Skip items with invalid coordinates
    if (isNaN(lat) || isNaN(lng)) {
      console.warn(`Invalid coordinates for item: ${item.id}`)
      return
    }

    // Create and store the marker
    const marker = createItemMarker(item, lat, lng)
    markers.value.push(marker)
  })

  // Get the item ID from URL query
  const itemId = route.query.itemId

  if (itemId) {
    const id = parseInt(itemId as string)
    const item = itemStore.getItemById(id)

    if (item) {
      const lat = parseFloat(item.location.latitude)
      const lng = parseFloat(item.location.longitude)

      if (!isNaN(lat) && !isNaN(lng)) {
        // Check if this item is included in the filtered items
        const isIncludedInFiltered = items.some(filteredItem => filteredItem.id === item.id)

        if (isIncludedInFiltered) {
          // If the item passes all filters, find its marker and open the popup
          const itemMarker = markers.value.find(marker => {
            const markerLatLng = marker.getLatLng()
            return Math.abs(markerLatLng.lat - lat) < 0.0001 &&
              Math.abs(markerLatLng.lng - lng) < 0.0001
          })

          if (itemMarker) {
            setTimeout(() => {
              map.value?.flyTo([lat, lng], 15, {
                duration: 1
              })
              itemMarker.openPopup()
            }, 500)
          }
        } else {
          // The item doesn't pass current filters, so don't create a marker for it
          console.log(`Item ${item.id} filtered out by current filters`)

          // Only fly to the area if there are no active filters
          if (!filterStore.hasActiveSearch) {
            map.value?.flyTo([lat, lng], 13, {
              duration: 1
            })
          }
        }
      }
    }
  }
}

/**
 * Creates a map marker for an individual item
 *
 * @param item - The item to create a marker for
 * @param lat - Latitude position
 * @param lng - Longitude position
 * @returns The created marker
 */
// Keep createItemMarker synchronous to fix TypeScript errors
const createItemMarker = (item: Item, lat: number, lng: number): L.Marker => {
  const marker = L.marker([lat, lng])

  if (map.value) {
    const safeMap = map.value as any
    marker.addTo(safeMap)

    // Initial popup with untranslated content
    marker.bindPopup(createPopupContent(item), {
      className: 'custom-popup'
    })

    // Pre-translate content when marker is created, not when clicked
    if (locale.value !== 'en') {
      translatePopupData(item.id, item.name, item.briefDescription)
        .then(() => {
          // Only update if popup is currently open for this marker
          if (marker.isPopupOpen()) {
            marker.setPopupContent(createPopupContent(item))
          }
        })
        .catch(error => {
          console.error(`Translation failed for item ${item.id}:`, error)
        })
    }

    // When marker is clicked, ensure we have the latest translation
    marker.on('click', () => {
      // If translation already exists, use it immediately
      if (translatedPopupContent.value[item.id]) {
        marker.setPopupContent(createPopupContent(item))
        return
      }

      // Otherwise try to translate again
      if (locale.value !== 'en') {
        translatePopupData(item.id, item.name, item.briefDescription)
          .then(() => {
            marker.setPopupContent(createPopupContent(item))
          })
          .catch(error => {
            console.warn('Using untranslated content due to error:', error)
          })
      }
    })
  }

  return marker
}
// Function to translate popup content
const translatePopupData = async (itemId: number, name: string, description: string) => {
  if (locale.value === 'en') {
    return { name, description }
  }

  try {
    const translatedName = await translateText(name, locale.value)
    const translatedDesc = await translateText(description, locale.value)

    translatedPopupContent.value[itemId] = {
      name: translatedName,
      description: translatedDesc
    }

    return { name: translatedName, description: translatedDesc }
  } catch (error) {
    console.error('Error translating popup content:', error)
    return { name, description }
  }
}
/**
 * Generates HTML content for item marker popups
 *
 * @param item - The item to create popup content for
 * @returns HTML string for the popup
 */
// Modified createPopupContent function
const createPopupContent = (item: Item): string => {
  // Helper function to get item image
  const getItemImage = (itemId: number) => {
    const image = imageStore.getImageByItemId(itemId) as any
    return image ? `data:${image.fileType};base64,${image.data}` : null
  }

  // Get translated content if available
  const translatedContent = translatedPopupContent.value[item.id] || {
    name: item.name,
    description: item.briefDescription
  }

  // Create HTML for popup with conditional image and translated content
  return `<div class="popup-container">
    ${getItemImage(item.id) ?
    `<img
        src="${getItemImage(item.id)}"
        alt="${translatedContent.name}"
        class="item-image"
        onclick="window.location.href='/item/${item.id}'"
      />` : ''}
    <h2>${translatedContent.name}</h2>
    <p>${item.price} kr</p>
    <p>${translatedContent.description}</p>
    </div>`
}
/**
 * Geocodes an address string into coordinates using OpenStreetMap Nominatim API
 * Used as fallback when no matching items have matching addresses
 *
 * @param address - The address string to geocode
 * @returns Promise with coordinates or null if geocoding fails
 */
const geocodeAddress = async (address: string): Promise<{ lat: number, lng: number } | null> => {
  try {
    const encodedQuery = encodeURIComponent(address)
    const url = `https://nominatim.openstreetmap.org/search?format=json&q=${encodedQuery}&limit=1`

    // Make API request with appropriate headers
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

    // Return coordinates if results found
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

/**
 * Updates the map view based on an address search
 * First tries to find matching items, then uses geocoding as fallback
 *
 * @param address - The address to search for
 * @param range - The radius range in kilometers
 */
const updateMapForAddress = async (address: string, range: number) => {
  if (!map.value) return

  // If address is empty, remove circle and don't filter
  if (!address.trim()) {
    removeCircle()
    filterStore.setLocationFilter(false)
  }

  // If we have an empty address but still need to process an item focus
  if (!address.trim()) {
    const itemId = route.query.itemId
    if (itemId) {
      // Keep item focused even after clearing address
      const id = parseInt(itemId as string)
      const item = itemStore.getItemById(id)

      if (item) {
        const lat = parseFloat(item.location.latitude)
        const lng = parseFloat(item.location.longitude)

        if (!isNaN(lat) && !isNaN(lng)) {
          // Create a special marker for the focused item
          // but don't enable location filtering
          if (focusedItemMarker.value) {
            focusedItemMarker.value.remove()
          }

          const highlightedMarker = createItemMarker(item, lat, lng)
          focusedItemMarker.value = highlightedMarker

          setTimeout(() => {
            highlightedMarker.openPopup()
          }, 500)
        }
      }
    }
    return
  }

  try {
    isAddressLoading.value = true

    // Try to find matching items with similar address
    const addressLower = address.toLowerCase()
    const matchingItem = itemStore.items.find(item =>
      item.location.address.toLowerCase().includes(addressLower) ||
      (item.location.city && item.location.city.toLowerCase().includes(addressLower))
    )

    let lat, lng

    if (matchingItem) {
      // If found matching item, use its coordinates
      lat = parseFloat(matchingItem.location.latitude)
      lng = parseFloat(matchingItem.location.longitude)
      console.log(`Found matching item with coordinates: ${lat}, ${lng}`)
    } else {
      // If no matching item, use geocoding service
      console.log('No matching item found, geocoding address...')
      const geocodedCoords = await geocodeAddress(address)

      if (!geocodedCoords) {
        console.warn('Could not geocode address:', address)
        isAddressLoading.value = false
        removeCircle()
        return
      }

      lat = geocodedCoords.lat
      lng = geocodedCoords.lng
    }

    // Validate coordinates
    if (isNaN(lat) || isNaN(lng)) {
      console.warn('Invalid coordinates')
      isAddressLoading.value = false
      removeCircle()
      filterStore.setLocationFilter(false)
      return
    }

    // Create circle and store coordinates for filtering
    createCircle([lat, lng], range)
    storeCoordinates(lat, lng)

    // Enable location filter since address was explicitly entered
    filterStore.setLocationFilter(true)

    // Animate map to new location with appropriate zoom level
    const zoomLevel = calculateZoomLevel(range)
    if (map.value) {
      map.value.flyTo([lat, lng], zoomLevel, {
        duration: 0.5 // shorter animation duration for better UX
      })
    }
  } catch (error) {
    console.error("Error handling address: ", error)
  } finally {
    isAddressLoading.value = false
  }
}

/**
 * Updates the circle when no specific address is provided
 * Uses current map center or default center
 *
 * @param range - The radius range in kilometers
 */
const updateCircleWithoutAddress = (range: number) => {
  if (!map.value) return

  // Get current map center or use default
  const center = map.value.getCenter() || new L.LatLng(defaultCenter.value[0], defaultCenter.value[1])

  // Create circle and store coordinates for filtering
  createCircle(center, range)
  storeCoordinates(center.lat, center.lng)

  // Enable location filtering
  filterStore.setLocationFilter(true)

  // Update map zoom based on range
  const zoomLevel = calculateZoomLevel(range)
  if (map.value) {
    map.value.setZoom(zoomLevel)
  }
}

/**
 * Watches for changes in the locale
 *
 */

watch(() => locale.value, () => {
  translatedPopupContent.value = {}

  if (markers.value.length > 0 && filteredItems.value.length > 0) {
    filteredItems.value.forEach((item, index) => {
      if (markers.value[index]) {
        markers.value[index].setPopupContent(createPopupContent(item))
      }
    })
  }
})

/**
 * Watches for changes in the address filter
 * Updates map view when filter settings change
 */
watch(() => filterStore.filterAddress, (newFilter) => {
  // Clear any focused item when the filter changes
  if (focusedItemMarker.value) {
    focusedItemMarker.value.remove()
    focusedItemMarker.value = null
  }

  // Reset the query parameters to prevent item focus from persisting
  if (route.query.itemId && newFilter.address) {
    history.replaceState(
      {},
      document.title,
      window.location.pathname
    )
  }

  if (newFilter.address) {
    // If address is provided, update map with the address and range
    updateMapForAddress(newFilter.address, newFilter.range)
  } else if (filterStore.locationFilterActive) {
    // Only update circle if location filtering is active
    updateCircleWithoutAddress(newFilter.range)
  } else {
    // If no address and no location filter active, remove any existing circle
    removeCircle()
  }
}, { deep: true })

/**
 * Watches for changes in filtered items
 * Updates markers on the map when items change
 */
watch(filteredItems, (newItems) => {
  updateMarkers(newItems)
}, { deep: true })
</script>

<template>
  <!-- Main map container element -->
  <div ref="mapContainer" class="map-element"></div>

  <!-- Loading overlay shown during address geocoding -->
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
  cursor: pointer;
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
