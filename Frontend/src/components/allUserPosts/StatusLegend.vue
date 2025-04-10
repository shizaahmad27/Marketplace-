<script setup lang="ts">
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
</script>

<template>
  <div class="status-legend">
    <h3>{{ t('messages.itemStatusGuide') }}</h3>
    <div class="legend-items">
      <div class="legend-item">
        <div class="status-dot available"></div>
        <span>{{ t('filter.available') }}</span>
      </div>
      <div class="legend-item">
        <div class="status-dot reserved"></div>
        <span>{{ t('filter.reserved') }}</span>
      </div>
      <div class="legend-item">
        <div class="status-dot sold"></div>
        <span>{{ t('filter.sold') }}</span>
      </div>
    </div>
    <p class="legend-info">
      {{ t('messages.reducedOpacity') }}
    </p>
  </div>
</template>

<style scoped>
.status-legend {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
  margin-bottom: 20px;
  border: 1px solid #e0e0e0;
}

.status-legend h3 {
  margin-top: 0;
  margin-bottom: 12px;
  font-size: 16px;
  color: #333;
}
.legend-items {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
}

.legend-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #555;
}
.status-dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  margin-right: 8px;
}

.status-dot.available {
  background-color: #0366d6;
}

.status-dot.reserved {
  background-color: #e6b800;
}

.status-dot.sold {
  background-color: rgba(46, 125, 50, 0.87);
}

.legend-info {
  margin: 0;
  font-size: 13px;
  color: #666;
  font-style: italic;
}
</style>
