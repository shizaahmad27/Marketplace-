<script setup lang="ts">
import { computed, ref, watch } from 'vue';
import { List, LayoutGrid } from 'lucide-vue-next';

const props = defineProps({
  initialDisplay: {
    type: String,
    default: 'card'
  }
});

const emit = defineEmits(['update:display']);

const display = ref(props.initialDisplay);

const displayIcon = computed(() => {
  return display.value === 'card' ? List : LayoutGrid;
});

const toggleDisplay = () => {
  display.value = display.value === 'card' ? 'list' : 'card';
  emit('update:display', display.value);
};
</script>

<template>
  <button class="style-button display-button" @click="toggleDisplay">
    <component :is="displayIcon" class="display-icon" />
  </button>
</template>

<style scoped>
.display-button {
  margin-top: 20px;
  transition: background-color 0.2s, box-shadow 0.2s;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.display-button:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
}
</style>
