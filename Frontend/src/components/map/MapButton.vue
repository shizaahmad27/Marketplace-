<script setup lang="ts">
/**
 * MapButton.vue
 * A reusable button with a map icon that emits a click event
 */
import { useI18n } from "vue-i18n";
import { Map } from 'lucide-vue-next';

const { t } = useI18n();
const emit = defineEmits(['click']);

// Handler function that emits the click event to parent components
const handleClick = () => {
  emit('click');
};
</script>

<template>
  <!-- Button with map icon that triggers handleClick when clicked -->
  <button class="map-button" @click="handleClick" :title="t('buttons.map')">
    <!-- Map icon from Lucide -->
    <Map class="map-icon"/>
    <!-- Button text that uses translation from i18n -->
    <span class="button-text">{{t('buttons.map')}}</span>
  </button>
</template>

<style scoped>
.map-button {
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

.map-button:hover {
  background-color: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.map-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.map-icon {
  width: 18px;
  height: 18px;
}

.button-text {
  font-size: 0.95rem;
}

@media (max-width: 768px) {
  .map-button {
    padding: 8px 12px;
  }

  .button-text {
    display: none;
  }
}
</style>
