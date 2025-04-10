import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { useItemStore } from './itemStore'
import type { Item } from '@/types/types'
import { itemService } from '@/services/item/itemService'
import { useAuthStore } from '@/stores/auth'

/**
 * Store to manage filtering and sorting of items.
 * This store handles various filtering criteria such as price, category, location, etc.,
 * and applies sorting based on different parameters.
 * @returns Object Pinia store with state, computed properties, and actions for filtering
 */
export const useFilterStore = defineStore('filter', () => {
  // Reactive state for filters
  const searchFilter = ref<string>('')
  const radioFilter = ref<string>('')
  const filterAddress = ref<{ address: string; range: number }>({
    address: '',
    range: 1,
  })
  const minPriceFilter = ref<number | null>(null)
  const maxPriceFilter = ref<number | null>(null)
  const itemsBySeller = ref<Item[]>([])
  const itemStore = useItemStore()
  const sortOrder = ref<string>('price_low_high')
  const itemsBought = ref<Item[]>([])
  const itemsReserved = ref<Item[]>([])
  const categoryFilter = ref<string[]>([])
  const geocodedCoordinates = ref<{ latitude: string; longitude: string } | null>(null)
  const locationFilterActive = ref(false)

  /**
   * Resets all filters to their default state
   */
  const resetFilters = () => {
    searchFilter.value = ''
    radioFilter.value = ''
    categoryFilter.value = []
    minPriceFilter.value = null
    maxPriceFilter.value = null
    locationFilterActive.value = false
    filterAddress.value = { address: '', range: 1 }
    geocodedCoordinates.value = null
  }

  /**
   * Computed property to check if any filter is active
   * @returns boolean True if any filter is active
   */
  const hasActiveSearch = computed((): boolean => {
    return (
      searchFilter.value !== '' ||
      radioFilter.value !== '' ||
      categoryFilter.value.length > 0 ||
      minPriceFilter.value !== null ||
      maxPriceFilter.value !== null ||
      (locationFilterActive.value &&
        (filterAddress.value.address !== '' || geocodedCoordinates.value !== null))
    )
  })

  /**
   * Filters items by buyer ID
   * @param buyerId - ID of the buyer
   */
  const filterItemsByBuyerId = (buyerId: string | number): void => {
    const buyerIdNumber = typeof buyerId === 'string' ? parseInt(buyerId) : buyerId
    console.log('Filtering items by buyer ID:', buyerIdNumber)
    itemsBought.value = itemStore.items.filter((item) => {
      console.log('Checking item for buyer:', item)
      return item.status.toLowerCase() === 'sold' && item.buyer && item.buyer.id === buyerIdNumber
    })
    console.log('Filtered bought items result:', itemsBought.value)
  }

  /**
   * Filters reserved items by buyer ID
   * @param buyerId - ID of the buyer
   */
  const filterReservedItemsByBuyerId = (buyerId: string | number): void => {
    const buyerIdNumber = typeof buyerId === 'string' ? parseInt(buyerId) : buyerId
    console.log('Filtering items by buyer ID:', buyerIdNumber)
    itemsReserved.value = itemStore.items.filter((item) => {
      console.log('Checking item for buyer:', item)
      return (
        item.status.toLowerCase() === 'reserved' && item.buyer && item.buyer.id === buyerIdNumber
      )
    })
    console.log('Filtered reserved items result:', itemsReserved.value)
  }

  /**
   * Sets geocoded coordinates for distance calculations
   * @param coords - Coordinates object
   */
  const setGeocodedCoordinates = (coords: { latitude: string; longitude: string }): void => {
    geocodedCoordinates.value = coords
  }

  // Method to enable/disable location filter
  const setLocationFilter = (active: boolean) => {
    locationFilterActive.value = active
    console.log('Location filter set to:', active)
  }

  // Method to set address
  const setAddress = (address: string) => {
    filterAddress.value.address = address
  }

  // Method to set range
  const setRange = (range: number) => {
    filterAddress.value.range = range
  }

  /**
   * Filters items by seller ID
   * @param sellerId - ID of the seller
   */
  const filterItemsBySellerId = (sellerId: string | number) => {
    const sellerIdNumber = typeof sellerId === 'string' ? parseInt(sellerId) : sellerId
    console.log('Filtering items by seller ID:', sellerIdNumber)
    itemsBySeller.value = itemStore.items.filter((item) => {
      console.log('Checking item:', item)
      return item.seller && item.seller.id === sellerIdNumber
    })
    console.log('Filtered items result:', itemsBySeller.value)
  }

  /**
   * Calculates distance between an item and the reference location
   * @param item - Item to calculate distance for
   * @returns number Distance in kilometers or Infinity if calculation fails
   */
  const calculateDistanceToReferenceLocation = (item: Item): number => {
    if (!geocodedCoordinates.value) return Infinity

    try {
      return itemService.calculateDistance(item.location, {
        id: 0,
        latitude: geocodedCoordinates.value.latitude,
        longitude: geocodedCoordinates.value.longitude,
        address: filterAddress.value.address,
        city: '',
        areaCode: '',
        country: '',
      })
    } catch (error) {
      console.error('Error calculating distance:', error)
      return Infinity
    }
  }

  /**
   * Applies all the filters and returns the filtered items
   * @param items - The list of items to be filtered
   * @returns Item[] Filtered and sorted items
   */
  const applyFilters = (items: Item[]): Item[] => {
    const userId = useAuthStore().user?.id || 0

    let filtered: Item[]

    if (userId > 0) {
      filtered = items.filter(
        (item) =>
          item.status.toLowerCase() !== 'sold' &&
          !item.archived &&
          item.status.toLowerCase() !== 'reserved' &&
          userId !== item.seller.id,
      )
    } else {
      filtered = items.filter(
        (item) =>
          item.status.toLowerCase() !== 'sold' &&
          !item.archived &&
          item.status.toLowerCase() !== 'reserved',
      )
    }
    // Filter using radio filter logic (free or sale)
    switch (radioFilter.value) {
      case 'free':
        filtered = filtered.filter((item) => item.price === 0)
        break
      case 'sale':
        filtered = filtered.filter((item) => item.price > 0)
        break
    }

    // Filter by address/location
    if (locationFilterActive.value && geocodedCoordinates.value) {
      const filterRange = filterAddress.value.range

      filtered = filtered.filter((item) => {
        // Text-based address match if address is provided
        if (filterAddress.value.address.trim() !== '') {
          const filterAddr = filterAddress.value.address.toLowerCase()
          if (
            item.location.address.toLowerCase().includes(filterAddr) ||
            (item.location.city && item.location.city.toLowerCase().includes(filterAddr))
          ) {
            return true
          }
        }

        // Distance-based filtering using coordinates
        const distance = calculateDistanceToReferenceLocation(item)
        return distance <= filterRange
      })
    }

    // Filter by category
    if (categoryFilter.value.length > 0) {
      filtered = filtered.filter((item) => item.category.name === categoryFilter.value[0])
    }

    // Filter using search text
    if (searchFilter.value !== '') {
      const searchText = searchFilter.value.toLowerCase()
      filtered = filtered.filter((item) => {
        const fieldsToSearch = [
          item.name,
          item.briefDescription,
          item.fullDescription,
          item.status,
          item.category.name,
          item.category.description,
          item.location.address,
          item.location.city,
          item.location.country,
          item.seller.firstname,
          item.seller.lastname,
          item.seller.username,
          item.id.toString(),
          item.price.toString(),
        ]
        return fieldsToSearch.some((field) => field && field.toLowerCase().includes(searchText))
      })
    }

    // Filter by price range if set
    if (minPriceFilter.value !== null) {
      filtered = filtered.filter((item) => item.price >= minPriceFilter.value!)
    }
    if (maxPriceFilter.value !== null) {
      filtered = filtered.filter((item) => item.price <= maxPriceFilter.value!)
    }

    return applySorting(filtered)
  }

  /**
   * Applies sorting to the list of items based on the selected sort order
   * @param items - The list of items to be sorted
   * @returns Item[] Sorted items
   */
  const applySorting = (items: Item[]): Item[] => {
    let sorted = [...items]

    console.log('Applying sort:', sortOrder.value)

    switch (sortOrder.value) {
      case 'newest':
        sorted.sort((a, b) => b.id - a.id)
        break
      case 'oldest':
        sorted.sort((a, b) => a.id - b.id)
        break
      case 'price_high_low':
        sorted.sort((a, b) => b.price - a.price)
        break
      case 'price_low_high':
        sorted.sort((a, b) => a.price - b.price)
        break
      case 'nearest':
        if (geocodedCoordinates.value) {
          sorted.sort((a, b) => {
            const distanceA = calculateDistanceToReferenceLocation(a)
            const distanceB = calculateDistanceToReferenceLocation(b)
            return distanceA - distanceB
          })
        }
        break
    }

    console.log(
      'Sorted items:',
      sorted.map((item) => item.price),
    )
    return sorted
  }

  /**
   * Computed property that returns the filtered list of items
   * @returns Item[] Filtered and sorted items from the item store
   */
  const filteredItems = computed((): Item[] => {
    return applyFilters(itemStore.items)
  })

  /**
   * Get unique categories from all items
   * @returns string[] Array of unique category names
   */
  const availableCategories = computed((): string[] => {
    const categories = new Set<string>()
    itemStore.items.forEach((item) => {
      if (item.category && item.category.name) {
        categories.add(item.category.name)
      }
    })
    return Array.from(categories)
  })

  return {
    searchFilter,
    radioFilter,
    filterAddress,
    minPriceFilter,
    maxPriceFilter,
    categoryFilter,
    availableCategories,
    filteredItems,
    itemsBySeller,
    itemsBought,
    itemsReserved,
    filterItemsByBuyerId,
    filterItemsBySellerId,
    filterReservedItemsByBuyerId,
    applyFilters,
    sortOrder,
    setGeocodedCoordinates,
    geocodedCoordinates,
    locationFilterActive,
    setLocationFilter,
    setAddress,
    setRange,
    hasActiveSearch,
    resetFilters,
  }
})
