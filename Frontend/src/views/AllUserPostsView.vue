<script setup lang="ts">
/**
 * AllUserPostsView.vue
 * This component manages a user's profile items and transactions,
 * displaying different categories (active, archived, bookmarked, reserved, sold, bought)
 * with tab-based navigation.
 */
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useProfileItemStore } from '@/stores/profileItemStore.ts'
import { ArrowLeft } from 'lucide-vue-next'
import ItemList from '@/components/item/ItemList.vue'
import { useI18n } from 'vue-i18n'
import { useItemStore } from '@/stores/itemStore.ts'

const { t } = useI18n()
const bookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const router = useRouter()
const authStore = useAuthStore()
const itemStore = useItemStore()
// Track active tabs for items and transactions sections
const activeItemsTab = ref('active')
const activeTransactionsTab = ref('sold')
const profileItemStore = useProfileItemStore()
const TEST_MODE = ref<boolean>(true)
// Navigation handler to return to the main profile page
const goBack = () => {
  router.push('/user-profile')
}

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

// Computed properties to access different item collections from the store
const userPostedItems = computed(() => profileItemStore.items)
const formattedActiveItems = computed(() => profileItemStore.activeItems)
const formattedArchivedItems = computed(() => profileItemStore.archivedItems)
const formattedBookmarkedItems = computed(() => profileItemStore.bookmarkedItems)
const formattedReservedItems = computed(() => profileItemStore.reservedItems)
const formattedSoldItems = computed(() => profileItemStore.soldItems)
const formattedBoughtItems = computed(() => profileItemStore.boughtItems)

onMounted(async () => {
  await authStore.checkAuth()

  if (!authStore.token) {
    await router.push('/login')
    return
  }

  await refreshAllCollections();
})

</script>

<template>
  <div class="all-posts-container">
    <header class="page-header">
      <div class="header-content">
        <h1>{{ t('messages.yourMarketplaceItems') }}</h1>
        <button class="back-button" @click="goBack">
          <ArrowLeft /> {{ t('buttons.backToProfile') }}
        </button>
      </div>
    </header>

    <main class="posts-main">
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

      <!-- First Tab Container: Your Items -->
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

      <!-- Second Tab Container: Transactions -->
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
              <p>{{ t('messages.noSoldItems')}}</p>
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
              <p>{{ t('messages.noBoughtItems')}}</p>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<style scoped>
/* Animation transitions */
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

.items-wrapper {
  position: relative;
}

.all-posts-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  font-family:
    -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Oxygen, Ubuntu, Cantarell, 'Open Sans',
    'Helvetica Neue', sans-serif;
}

.page-header {
  background-color: #ffffff;
  padding: 20px;
  margin-bottom: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.header-content h1 {
  font-size: 24px;
  color: #333;
  margin: 0;
}

.back-button {
  display: flex;
  align-items: center;
  background-color: #0056b3;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 8px 16px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.back-button:hover {
  background-color: #004494;
}

.back-button i {
  margin-right: 8px;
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
.posts-main {
  display: flex;
  flex-direction: column;
  gap: 24px;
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

/* For WebKit browsers (Chrome, Safari) to customize scrollbar */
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

/* Responsive adjustments */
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
