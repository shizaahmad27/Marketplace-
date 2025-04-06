<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import { useFilterStore } from '@/stores/filterStore';

const props = defineProps<{
  addressFilter?: { address: string; range: number }
}>();

const filterStore = useFilterStore();
const address = ref('');
const range = ref(1);

onMounted(() => {
  if (props.addressFilter) {
    address.value = props.addressFilter.address;
    range.value = props.addressFilter.range;
  }
});

watch([address, range], () => {
  filterStore.filterAddress = {
    address: address.value,
    range: range.value
  };
});
</script>

<template>
  <div class="address-filter">
    <input
      type="text"
      v-model="address"
      placeholder="Enter address"
      class="input-field"
    />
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

.input-field {
  padding: 0.75rem;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 1rem;
}

.slider-group {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}
</style>
