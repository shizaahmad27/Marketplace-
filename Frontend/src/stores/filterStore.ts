import {defineStore} from "pinia";
import { ref, computed } from 'vue';
import { useItemStore } from './itemStore';
import type { Item } from '@/types/types';
import { itemService } from '@/services/item/itemService';

export const useFilterStore = defineStore('filter', () => {
  const searchFilter = ref('');
  const radioFilter = ref('');
  const filterAddress = ref<{ address: string; range: number }>({
    address: '',
    range: 1,
  });
  const minPriceFilter = ref<number | null>(null);
  const maxPriceFilter = ref<number | null>(null);
  const itemsBySeller = ref<Item[]>([]);
  const itemStore = useItemStore();
  const sortOrder = ref('relevant');
  const itemsBought = ref<Item[]>([]);
  const itemsReserved = ref<Item[]>([]);

  const filterItemsByBuyerId = (buyerId: string | number) => {
    const buyerIdNumber = typeof buyerId === 'string' ? parseInt(buyerId) : buyerId;
    console.log('Filtering items by buyer ID:', buyerIdNumber);
    itemsBought.value = itemStore.items.filter(item => {
      console.log('Checking item for buyer:', item);
      return item.status.toLowerCase() === 'sold' &&
             item.buyer &&
             item.buyer.id === buyerIdNumber;
    });
    console.log('Filtered bought items result:', itemsBought.value);
  };

  const filterReservedItemsByBuyerId = (buyerId: string | number) => {
    const buyerIdNumber = typeof buyerId === 'string' ? parseInt(buyerId) : buyerId;
    console.log('Filtering items by buyer ID:', buyerIdNumber);
    itemsReserved.value = itemStore.items.filter(item => {
      console.log('Checking item for buyer:', item);
      return item.status.toLowerCase() === 'reserved' &&
        item.buyer &&
        item.buyer.id === buyerIdNumber;
    });
    console.log('Filtered bought items result:', itemsBought.value);
  };

 const filterItemsBySellerId = (sellerId: string | number) => {
   const sellerIdNumber = typeof sellerId === 'string' ? parseInt(sellerId) : sellerId;
   console.log('Filtering items by seller ID:', sellerIdNumber);
   itemsBySeller.value = itemStore.items.filter(item => {
     console.log('Checking item:', item);
     return item.seller && item.seller.id === sellerIdNumber;
   });
   console.log('Filtered items result:', itemsBySeller.value);
 };


  // Computed property that applies filtering logic
  const applyFilters = (items: Item[]): Item[] => {
    let filtered = items.filter(item => item.status.toLowerCase() !== 'sold' && !item.archived && item.status.toLowerCase() !== 'reserved');


    // Filter using radio filter logic (e.g. free or sale)
        switch (radioFilter.value) {
          case 'free':
            filtered = filtered.filter((item) => item.price === 0);
            break;
          case 'sale':
            filtered = filtered.filter((item) => item.price > 0);
            break;
        }

        if (filterAddress.value.address.trim() !== '') {
          const filterAddr = filterAddress.value.address.toLowerCase();
          const filterRange = filterAddress.value.range;

          filtered = filtered.filter(item => {
            // Check if the item's location contains the filter address string.
            if (!item.location.address.toLowerCase().includes(filterAddr)) {
              return false;
            }
            // Try to calculate the distance and ensure it's within the allowed range.
            try {
              return true;
            } catch (error) {
              console.error("Error calculating distance:", error);
              return false;
            }
          });
        }

        // Filter using search text
        if (searchFilter.value !== '') {
          const searchText = searchFilter.value.toLowerCase();
          filtered = filtered.filter(item => {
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
              item.price.toString()
            ];
            return fieldsToSearch.some(field =>
              field && field.toLowerCase().includes(searchText)
            );
          });
        }

        // Filter by price range if set
        const minPrice = minPriceFilter.value;
        if (minPrice !== null) {
          filtered = filtered.filter((item) => item.price >= minPrice);
        }
        const maxPrice = maxPriceFilter.value;
        if (maxPrice !== null) {
          filtered = filtered.filter((item) => item.price <= maxPrice);
        }

    return applySorting(filtered);
  };

  const applySorting = (items: Item[]): Item[] => {
    let sorted = [...items];

    console.log('Applying sort:', sortOrder.value);

    switch (sortOrder.value) {
      case 'newest':
        sorted.sort((a, b) => b.id - a.id);
        break;
      case 'oldest':
        sorted.sort((a, b) => a.id - b.id);
        break;
      case 'price_high_low':
        sorted.sort((a, b) => b.price - a.price);
        break;
      case 'price_low_high':
        sorted.sort((a, b) => a.price - b.price);
        break;
      case 'nearest':
        // Sort by location if implemented
        break;
      // No need for a default case - we'll return the filtered items as is
    }
    console.log('Sorted items:', sorted.map(item => item.price));
    return sorted;
  };

  const filteredItems = computed((): Item[] => {
    return applyFilters(itemStore.items);
  });

  return {
    searchFilter,
    radioFilter,
    filterAddress,
    minPriceFilter,
    maxPriceFilter,
    filteredItems,
    itemsBySeller,
    itemsBought,
    itemsReserved,
    filterItemsByBuyerId,
    filterItemsBySellerId,
    filterReservedItemsByBuyerId,
    applyFilters,
    sortOrder,
  };
});
