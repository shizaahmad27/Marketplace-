<script setup lang="ts">
import {computed, defineComponent, onMounted, ref} from 'vue'
import ItemList from '@/components/item/ItemList.vue'
import { useI18n } from 'vue-i18n'
import { useProfileItemStore } from '@/stores/profileItemStore.ts'

const { t } = useI18n()
const bookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const activeItemsTab = ref('active')
const profileItemStore = useProfileItemStore()

const userPostedItems = computed(() => profileItemStore.items)
const formattedActiveItems = computed(() => profileItemStore.activeItems)
const formattedArchivedItems = computed(() => profileItemStore.archivedItems)
const formattedBookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const formattedReservedItems = computed(() => profileItemStore.reservedItems)


</script>

<template>
  <div class="tab-section">
    <h2 class="section-title">{{ t('profile.sections.listedItems') }}</h2>

    <!-- Tab Navigation -->
    <div class="tabs-container">
      <div
        class="tab"
        :class="{ active: activeItemsTab === 'active' }"
        @click="activeItemsTab = 'active'"
      >
        {{ t('profile.sections.activeItems') }}
        <span class="count-badge">{{ formattedActiveItems.length }}</span>
      </div>
      <div
        class="tab"
        :class="{ active: activeItemsTab === 'archived' }"
        @click="activeItemsTab = 'archived'"
      >
        {{ t('profile.sections.archivedItems') }}
        <span class="count-badge">{{ formattedArchivedItems.length }}</span>
      </div>
      <div
        class="tab"
        :class="{ active: activeItemsTab === 'bookmarked' }"
        @click="activeItemsTab = 'bookmarked'"
      >
        {{ t('profile.sections.bookmarkedItems') }}
        <span class="count-badge">{{ formattedBookmarkedItems.length }}</span>
      </div>
      <div
        class="tab"
        :class="{ active: activeItemsTab === 'reserved' }"
        @click="activeItemsTab = 'reserved'"
      >
        {{ t('profile.sections.reservedItems') }}
        <span class="count-badge">{{ formattedReservedItems.length }}</span>
      </div>
    </div>

    <!-- Tab Content -->
    <div class="tab-content">
      <!-- Active Items Tab -->
      <div v-if="activeItemsTab === 'active'" class="items-container">
        <transition-group name="item-transition" tag="div" class="items-wrapper">
          <ItemList
            :items="formattedActiveItems"
            :showStatusIndicators="true"
            :showPagination="false"
          />
          <div v-if="formattedActiveItems.length === 0" class="no-items">
            <p>{{ t('messages.noActiveItems') }}</p>
          </div>
        </transition-group>
      </div>

      <!-- Archived Items Tab -->
      <div v-if="activeItemsTab === 'archived'" class="items-container">
        <transition-group name="item-transition" tag="div" class="items-wrapper">
          <ItemList
            :items="formattedArchivedItems"
            :showStatusIndicators="true"
            :showPagination="false"
          />
          <div v-if="formattedArchivedItems.length === 0" class="no-items">
            <p>{{ t('messages.noArchivedItems') }}</p>
          </div>
        </transition-group>
      </div>

      <!-- Bookmarked Items Tab -->
      <div v-if="activeItemsTab === 'bookmarked'" class="items-container">
        <ItemList
          :items="formattedBookmarkedItems"
          :showStatusIndicators="true"
          :showPagination="false"
        />
        <div v-if="formattedBookmarkedItems.length === 0" class="no-items">
          <p>{{ t('messages.noBookmarkedItems') }}</p>
        </div>
      </div>

      <!-- Reserved Items Tab -->
      <div v-if="activeItemsTab === 'reserved'" class="items-container">
        <ItemList
          :items="formattedReservedItems"
          :showStatusIndicators="true"
          :showPagination="false"
        />
        <div v-if="formattedReservedItems.length === 0" class="no-items">
          <p>{{ t('messages.noReservedItems') }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped></style>
