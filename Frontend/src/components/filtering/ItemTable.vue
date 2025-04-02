<script setup lang="ts">
import SearchForm from "@/components/filtering/SearchForm.vue";
import FilterDropdown from "@/components/filtering/FilterDropdown.vue";
import FilterRadios from "@/components/filtering/FilterRadios.vue";
import {computed, onMounted, ref} from "vue";
import { itemService } from "@/services/item/itemService";

interface Item {
  id: number;
  briefDescription: string;
  fullDescription: string;
  price: number;
  seller: string;
  buyer: string;
  category: string;
  location: string;
  title: string;
  status: string;
  due_at: string;
  user: {
    name: string;
  };
}

const items = ref<Item[]>([]);
const searchFilter = ref('');
const radioFilter = ref('');
const statusesFilter = ref<string[]>([]);

onMounted(async () => {
  try {
    items.value = await itemService.getItems();
  } catch (error) {
    console.error("Failed to fetch items:", error);
  }
});

const filteredItems = computed(() => {
  let filtered = [...items.value];

  switch (radioFilter.value) {
    case 'today':
      filtered = filtered.filter(item =>
        new Date(item.due_at).getDate() === new Date().getDate());
      break;
    case 'past':
      filtered = filtered.filter(item =>
        new Date(item.due_at) < new Date());
      break;
  }

  if (statusesFilter.value.length) {
    filtered = filtered.filter(item =>
      statusesFilter.value.includes(item.status));
  }

  if (searchFilter.value !== '') {
    filtered = filtered.filter(item =>
      item.title.toLowerCase().includes(searchFilter.value.toLowerCase()) ||
      item.user.name.toLowerCase().includes(searchFilter.value.toLowerCase()));
  }
  return filtered;
});

const handleSearch = (search: string) => {
  searchFilter.value = search;
};

const handleRadioFilter = (filter: string) => {
  radioFilter.value = filter;
};

const handleCheckboxFilter = (filter: string[]) => {
  statusesFilter.value = filter;
};
</script>

<template>
  <div class="container">
    <div class="header">
      <SearchForm @search="handleSearch"/>
      <div class="filter-section">
        <FilterRadios @filter="handleRadioFilter"/>
        <FilterDropdown :items="items" @filter="(filter: string[]) => handleCheckboxFilter(filter)"/>
      </div>

    </div>
    <table class="table">
      <thead class="table-head">
      <tr>
        <th>ID</th>
        <th>Title</th>
        <th>Seller</th>
        <th>Price</th>
        <th>Category</th>
        <th>Location</th>
        <th>Description</th>
        <th>Due At</th>
        <th>
          <span class="sr-only">Actions</span>
        </th>
      </tr>
      </thead>
      <tbody>
      <tr v-for="item in filteredItems" :key="item.id" class="table-row">
        <td class="id-cell">{{ item.id }}</td>
        <td class="id-cell">{{ item.user.name }}</td>
        <td>{{ item.title }}</td>
        <td>{{ item.seller }}</td>
        <td>{{ item.price }}</td>
        <td>{{ item.category }}</td>
        <td>{{ item.location }}</td>
        <td>{{ item.briefDescription }}</td>
        <td>{{ item.fullDescription }}</td>
        <td>{{ item.status }}</td>
        <td>{{ item.due_at }}</td>
        <td class="actions-cell">
          <a href="#" class="details-link">Details</a>
        </td>
      </tr>
      </tbody>
    </table>
  </div>
</template>

<style scoped>
.container {
  @apply bg-white relative border rounded-lg;
}

.header {
  @apply flex items-center justify-between;
}

.filter-section {
  @apply flex items-center justify-end text-sm font-semibold;
}

.table {
  @apply w-full text-sm text-left text-gray-500;
}

.table-head {
  @apply text-xs text-gray-700 uppercase bg-gray-50;
}

.table-head th {
  @apply px-4 py-3;
}

.table-row {
  @apply border-b;
}

.table-row td {
  @apply px-4 py-3;
}

.id-cell {
  @apply font-medium text-gray-900;
}

.actions-cell {
  @apply px-4 py-3 flex items-center justify-end;
}

.details-link {
  @apply text-indigo-500 hover:underline;
}

.sr-only {
  @apply sr-only;
}
</style>
