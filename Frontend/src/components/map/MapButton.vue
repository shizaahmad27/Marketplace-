<script setup lang="ts">
import { useI18n } from "vue-i18n";

const { t } = useI18n();
const emit = defineEmits(['click']);

const handleClick = () => {
  emit('click');
};
</script>

<template>
  <button class="map-button" @click="handleClick">
    <i class="fas fa-map"></i>
    <span class="button-text">{{t('buttons.map')}}</span>
  </button>
</template>

<style scoped>
.map-button {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin: 0 0.75rem;
  padding: 0.75rem 1rem;
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.9rem;
  border-radius: 4px;
  transition: background-color 0.2s;
}

.map-button:hover {
  background-color: rgba(0, 0, 0, 0.05);
}

.map-button.active {
  background-color: rgba(0, 0, 0, 0.08);
  font-weight: 500;
}

.map-button i {
  font-size: 1.25rem;
}
</style>
