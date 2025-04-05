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

      // Get items from the item store
      const itemStore = useItemStore();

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
    let filtered = [...items];

        // Filter using radio filter logic (e.g. free or sale)
        switch (radioFilter.value) {
          case 'free':
            filtered = filtered.filter((item) => item.price === 0);
            break;
          case 'sale':
            filtered = filtered.filter((item) => item.status === 'sale');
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
              const distance = itemService.calculateDistance(item.location, filterAddress.value.address);
              return distance <= filterRange;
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
        if (minPriceFilter.value !== null) {
          filtered = filtered.filter((item) => item.price >= minPriceFilter.value);
        }
        if (maxPriceFilter.value !== null) {
          filtered = filtered.filter((item) => item.price <= maxPriceFilter.value);
        }

    return filtered;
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
        filterItemsBySellerId,
        applyFilters,
      };
    });
