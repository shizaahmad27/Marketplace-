<script setup lang="ts">
import { ref, watch } from 'vue';

const address = ref('');
const range = ref(1);

const emit = defineEmits<{
  (event: "filter", filter: { address: string; range: number }): void;
}>();

watch([address, range], () => {
  emit("filter", { address: address.value, range: range.value });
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
  gap: 0.75rem;
}
.input-field {
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 4px;
}
.slider-group {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
}
</style>
