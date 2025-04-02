import {defineStore} from "pinia";

export const useItemStore = defineStore('itemStore', {
  state: () => ({
    filteredItems: [] as { id: number; name: string; price: number }[],
  }),
  actions: {
    setFilteredItems(items: { id: number; name: string; price: number }[]) {
      this.filteredItems = items;
    },
  },
});
