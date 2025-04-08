<script setup lang="ts">
import { useI18n } from "vue-i18n";
import { Map } from 'lucide-vue-next';

const { t } = useI18n();
const emit = defineEmits(['click']);

const handleClick = () => {
  emit('click');
};
</script>

<template>
  <button class="style-button map-button" @click="handleClick">
    <Map/>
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
  border: none;
  padding: 0.75rem 1.25rem;
  border-radius: 4px;
  font-weight: 500;
  display: flex;
  align-items: center;
  justify-content: center;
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

.map-button i {
  font-size: 1.1rem;
}
</style>
