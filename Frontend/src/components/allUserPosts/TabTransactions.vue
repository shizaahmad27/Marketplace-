<script setup lang="ts">
/**
 * TabTransactions.vue
 * This component displays a user's transactions (sold and bought items)
 * in a tabbed interface, allowing users to switch between the two categories.
 */

import {computed, ref} from 'vue'
import { useProfileItemStore } from '@/stores/profileItemStore.ts'
import ItemList from '@/components/item/ItemList.vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const activeTransactionsTab = ref('sold')
const profileItemStore = useProfileItemStore()

// Fetch sold and bought items when the component is mounted
const formattedSoldItems = computed(() => profileItemStore.soldItems)
const formattedBoughtItems = computed(() => profileItemStore.boughtItems)
</script>

<template>
  <div class="tab-section">
    <h2 class="section-title">{{ t('profile.sections.transactions') }}</h2>

    <!-- Tab Navigation -->
    <div class="tabs-container">
      <div
        class="tab"
        :class="{ active: activeTransactionsTab === 'sold' }"
        @click="activeTransactionsTab = 'sold'"
      >
        {{ t('filter.soldItems') }}
        <span class="count-badge">{{ formattedSoldItems.length }}</span>
      </div>
      <div
        class="tab"
        :class="{ active: activeTransactionsTab === 'bought' }"
        @click="activeTransactionsTab = 'bought'"
      >
        {{ t('filter.boughtItems') }}
        <span class="count-badge">{{ formattedBoughtItems.length }}</span>
      </div>
    </div>

    <!-- Tab Content -->
    <div class="tab-content">
      <!-- Sold Items Tab -->
      <div v-if="activeTransactionsTab === 'sold'" class="items-container">
        <ItemList
          :items="formattedSoldItems"
          :showStatusIndicators="true"
          :showPagination="false"
        />
        <div v-if="formattedSoldItems.length === 0" class="no-items">
          <p>{{ t('messages.noSoldItems') }}</p>
        </div>
      </div>

      <!-- Bought Items Tab -->
      <div v-if="activeTransactionsTab === 'bought'" class="items-container">
        <ItemList
          :items="formattedBoughtItems"
          :showStatusIndicators="true"
          :showPagination="false"
        />
        <div v-if="formattedBoughtItems.length === 0" class="no-items">
          <p>{{ t('messages.noBoughtItems') }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.item-transition-move {
  transition: transform 0.5s;
}

.item-transition-enter-active,
.item-transition-leave-active {
  transition: all 0.5s;
}

.item-transition-enter-from,
.item-transition-leave-to {
  opacity: 0;
  transform: translateY(30px);
}

.tab-controls {
  display: flex;
  justify-content: flex-end;
  padding: 8px 0;
}

.refresh-button {
  display: flex;
  align-items: center;
  gap: 4px;
  background-color: #f0f7ff;
  border: 1px solid #b8d3f4;
  color: #2b6cb0;
  font-size: 14px;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.refresh-button:hover {
  background-color: #e1eeff;
  border-color: #2b6cb0;
}

.refresh-button i {
  font-size: 16px;
}

.items-wrapper {
  position: relative;
}

.tab-section {
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.section-title {
  padding: 16px 24px;
  margin: 0;
  font-size: 18px;
  color: #333;
  background-color: #f5f7fa;
  border-bottom: 1px solid #eaeaea;
}

.tabs-container {
  display: flex;
  border-bottom: 1px solid #eaeaea;
  background-color: #f9f9f9;
}

.tab {
  padding: 14px 20px;
  font-size: 15px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  display: flex;
  align-items: center;
  flex: 1;
  justify-content: center;
  max-width: 200px;
}

.tab:hover {
  background-color: #f0f0f0;
  color: #333;
}

.tab.active {
  color: #0056b3;
  font-weight: 600;
  border-bottom: 3px solid #0056b3;
  background-color: #fff;
}
.count-badge {
  background-color: #eaeaea;
  color: #666;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 12px;
  margin-left: 8px;
  font-weight: 500;
}

.tab.active .count-badge {
  background-color: #0056b3;
  color: white;
}

.tab-content {
  padding: 24px;
  min-height: 300px;
}

.items-container {
  margin-top: 0;
  max-height: 450px; /* Reduced height for each tab content area */
  overflow-y: auto;
  display: grid;
  gap: 16px;
}

.no-items {
  text-align: center;
  padding: 40px;
  background-color: #f9f9f9;
  border-radius: 8px;
  color: #666;
}
.items-container::-webkit-scrollbar {
  width: 6px;
}

.items-container::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.items-container::-webkit-scrollbar-thumb {
  background: #0056b3;
  border-radius: 3px;
}
@media (max-width: 768px) {
  .tabs-container {
    flex-wrap: wrap;
  }

  .tab {
    flex-basis: 50%;
    max-width: 50%;
  }
}

@media (max-width: 480px) {
  .tab {
    flex-basis: 100%;
    max-width: 100%;
  }
}
</style>
