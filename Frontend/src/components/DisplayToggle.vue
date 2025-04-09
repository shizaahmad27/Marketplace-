<script setup lang="ts">
/**
 * DisplayToggle.vue
 * Component to toggle between card and list display modes.
 */
import { computed, ref } from 'vue';
import { List, LayoutGrid } from 'lucide-vue-next';

// Define component props with default display mode
const props = defineProps({
  initialDisplay: {
    type: String,
    default: 'card'
  }
});

// Set up event emitter for two-way binding
const emit = defineEmits(['update:display']);

// Track current display state
const display = ref(props.initialDisplay);

// Select icon based on current display mode
const displayIcon = computed(() => {
  return display.value === 'card' ? List : LayoutGrid;
});

// Switch between card/list modes and notify parent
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
