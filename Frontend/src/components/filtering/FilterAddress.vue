<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import { useFilterStore } from '@/stores/filterStore';

const props = defineProps<{
  addressFilter?: { address: string; range: number }
}>();

const filterStore = useFilterStore();
const address = ref('');
const tempAddress = ref('');
const range = ref(1);

onMounted(() => {
  if (props.addressFilter) {
    address.value = props.addressFilter.address;
    tempAddress.value = props.addressFilter.address;
    range.value = props.addressFilter.range;
  }
});

watch(range, (newRange) => {
  filterStore.filterAddress = {
    address: address.value,
    range: newRange
  };
});

watch(tempAddress, (newValue) => {
  if (newValue === '') {
    address.value = '';
    filterStore.filterAddress = {
      address: '',
      range: range.value
    };
  }
});

const handleEnterKey = (event: KeyboardEvent) => {
  if (event.key === 'Enter') {
    address.value = tempAddress.value;
    filterStore.filterAddress = {
      address: address.value,
      range: range.value
    };
  }
};

const handleSubmit = () => {
  address.value = tempAddress.value;
  filterStore.filterAddress = {
    address: address.value,
    range: range.value
  };
};

const clearAddress = () => {
  tempAddress.value = '';
  address.value = '';
  filterStore.filterAddress = {
    address: '',
    range: range.value
  };
};
</script>

<template>
  <div class="address-filter">
    <div class="input-container">
      <input
        type="text"
        v-model="tempAddress"
        @keyup="handleEnterKey"
        placeholder="Enter address"
        class="input-field"
      />
      <button v-if="tempAddress" @click="clearAddress" class="clear-button">
        ✕
      </button>
      <button @click="handleSubmit" class="search-button">
        <span class="search-icon">🔍</span>
      </button>
    </div>
    <div class="slider-group">
      <label for="range-slider">Range: {{ range }} km</label>
      <input
        id="range-slider"
        type="range"
        min="1"
        max="100"
        v-model.number="range"
      />
    </div>
  </div>
</template>

<style scoped>
.address-filter {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  padding: 1rem;
  background-color: #fafafa;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}
.input-container {
  position: relative;
  width: 100%;
}
.input-field {
  width: 100%;
  padding: 0.75rem 2.5rem 0.75rem 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
}
.search-button {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}
.search-button:hover {
  background-color: rgba(0, 0, 0, 0.5);
  color: #3b82f6;
}
.clear-button {
  position: absolute;
  right: 40px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #6b7280;
  cursor: pointer;
  padding: 0.5rem;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}
.clear-button:hover {
  background-color: rgba(0, 0, 0, 0.1);
  color: #ef4444;
}
.search-icon {
  font-size: 1rem;
}
.slider-group {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}
</style>
