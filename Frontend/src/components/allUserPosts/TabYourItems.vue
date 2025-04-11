<script setup lang="ts">
/**
 * TabYourItems.vue
 * This component displays a user's items (active, archived, bookmarked, reserved)
 * in a tabbed interface, allowing users to switch between the different categories.
 */
import {computed, defineComponent, onMounted, ref} from 'vue'
import ItemList from '@/components/item/ItemList.vue'
import { useI18n } from 'vue-i18n'
import { useAuthStore } from '@/stores/auth'
import { useProfileItemStore } from '@/stores/profileItemStore.ts'
import {useItemStore} from "@/stores/itemStore";


const { t } = useI18n()
const bookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const activeItemsTab = ref('active')
const profileItemStore = useProfileItemStore()
const authStore = useAuthStore()
const itemStore = useItemStore()
const TEST_MODE = ref<boolean>(false)

// Fetch active, archived, bookmarked, and reserved items when the component is mounted
const userPostedItems = computed(() => profileItemStore.items)
const formattedActiveItems = computed(() => profileItemStore.activeItems)
const formattedArchivedItems = computed(() => profileItemStore.archivedItems)
const formattedBookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const formattedReservedItems = computed(() => profileItemStore.reservedItems)

const handleReservationExpired = async (itemId: number) => {
  console.log('Reservation expired for item:', itemId);

  try {
    if (!authStore.user?.id) return;
    const userId = authStore.user.id;

    await itemStore.fetchItemById(itemId);

    await profileItemStore.getUserReservedItems(userId);
    await profileItemStore.getUserActiveItems(userId);

    await refreshAllCollections();

    // Force UI update by reassigning the computed properties
    // This is a bit of a hack but ensures Vue rerenders even if the underlying data
    // structure hasn't changed references
    activeItemsTab.value = activeItemsTab.value;
  } catch (error) {
    console.error('Error refreshing data after reservation expired:', error);
  }
};

const refreshAllCollections = async () => {
  if (!authStore.user?.id) return;
  const userId = authStore.user.id;

  try {
    await profileItemStore.fetchProfileItemsByUserId(userId);
    await profileItemStore.getUserBookmarks(userId);
    await profileItemStore.getUserActiveItems(userId);
    await profileItemStore.getUserArchivedItems(userId);
    await profileItemStore.getUserReservedItems(userId);
    await profileItemStore.getUserSoldItems(userId);
    await profileItemStore.getUserBoughtItems(userId);
  } catch (error) {
    console.error('Error refreshing collections:', error);
  }
};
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
      <!-- Reserved Items Tab -->
      <div v-if="activeItemsTab === 'reserved'" class="items-container">
        <div class="tab-controls">
          <button
              class="refresh-button"
              @click="refreshAllCollections"
              title="Refresh reservation status"
          >
            <i class="material-icons">refresh</i>
          </button>
        </div>
        <ItemList
            :items="formattedReservedItems"
            :showStatusIndicators="true"
            :showPagination="false"
            :showReservationTimers="true"
            :testMode="TEST_MODE"
            @itemUpdated="handleReservationExpired"
        />
        <div v-if="formattedReservedItems.length === 0" class="no-items">
          <p>{{ t('messages.noReservedItems') }}</p>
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
