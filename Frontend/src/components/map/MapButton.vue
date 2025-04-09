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
  <button class="style-button map-button" @click="handleClick">
    <!-- Map icon from Lucide -->
    <Map/>
    <!-- Button text that uses translation from i18n -->
    <span class="button-text">{{t('buttons.map')}}</span>
  </button>
</template>

<style scoped>
.map-button {
  margin-top: 20px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  background: #448152;
  color: white;
  padding: 0.75rem 1.25rem;
  gap: 8px;
}

.map-button:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
  background: #79df91;
  color: black;
  transform: translateY(-1px);
}

.button-text {
  font-size: 0.95rem;
}
</style>
