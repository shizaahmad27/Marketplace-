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
  <button class="display-toggle-button" @click="toggleDisplay" :title="display === 'card' ? 'Switch to List View' : 'Switch to Card View'">
    <component :is="displayIcon" class="display-icon" />
    <span class="display-text">{{ display === 'card' ? 'List' : 'Card' }}</span>
  </button>
</template>

<style scoped>
.display-toggle-button {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 8px 16px;
  background-color: #3498db;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.display-toggle-button:hover {
  background-color: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.display-toggle-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.display-icon {
  width: 18px;
  height: 18px;
}

.display-text {
  display: inline-block;
}

@media (max-width: 768px) {
  .display-toggle-button {
    padding: 8px 12px;
  }

  .display-text {
    display: none;
  }
}
</style>
