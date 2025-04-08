<template>
  <div class="all-posts-container">
    <header class="page-header">
      <div class="header-content">
        <h1>Your Marketplace Items</h1>
        <button class="back-button" @click="goBack">
          <ArrowLeft/> Back to Profile
        </button>
      </div>
    </header>

    <main class="posts-main">
      <div class="status-legend">
        <h3>Item Status Guide</h3>
        <div class="legend-items">
          <div class="legend-item">
            <div class="status-dot available"></div>
            <span>Available</span>
          </div>
          <div class="legend-item">
            <div class="status-dot reserved"></div>
            <span>Reserved</span>
          </div>
          <div class="legend-item">
            <div class="status-dot sold"></div>
            <span>Sold</span>
          </div>
        </div>
        <p class="legend-info">Items that are sold or reserved by others appear with reduced opacity.</p>
      </div>

      <!-- First Tab Container: Your Items -->
      <div class="tab-section">
        <h2 class="section-title">Your Items</h2>


        <!-- Tab Navigation -->
        <div class="tabs-container">
          <div
            class="tab"
            :class="{ active: activeItemsTab === 'active' }"
            @click="activeItemsTab = 'active'"
          >
            Active Items
            <span class="count-badge">{{ formattedActiveItems.length }}</span>
          </div>
          <div
            class="tab"
            :class="{ active: activeItemsTab === 'archived' }"
            @click="activeItemsTab = 'archived'"
          >
            Archived Items
            <span class="count-badge">{{ formattedArchivedItems.length }}</span>
          </div>
          <div
            class="tab"
            :class="{ active: activeItemsTab === 'bookmarked' }"
            @click="activeItemsTab = 'bookmarked'"
          >
            Bookmarked Items
            <span class="count-badge">{{ formattedBookmarkedItems.length }}</span>
          </div>
          <div
            class="tab"
            :class="{ active: activeItemsTab === 'reserved' }"
            @click="activeItemsTab = 'reserved'"
          >
            Reserved Items
            <span class="count-badge">{{ formattedReservedItems.length }}</span>
          </div>
        </div>

        <!-- Tab Content -->
        <div class="tab-content">
          <!-- Active Items Tab -->
          <div v-if="activeItemsTab === 'active'" class="items-container">
            <transition-group name="item-transition" tag="div" class="items-wrapper">
              <ItemList :items="formattedActiveItems" :showStatusIndicators="true" :showPagination="false" />
              <div v-if="formattedActiveItems.length === 0" class="no-items">
                <p>You don't have any active items.</p>
              </div>
            </transition-group>
          </div>

          <!-- Archived Items Tab -->
          <div v-if="activeItemsTab === 'archived'" class="items-container">
            <transition-group name="item-transition" tag="div" class="items-wrapper">
              <ItemList :items="formattedArchivedItems" :showStatusIndicators="true" :showPagination="false" />
              <div v-if="formattedArchivedItems.length === 0" class="no-items">
                <p>You don't have any archived items.</p>
              </div>
            </transition-group>
          </div>

          <!-- Bookmarked Items Tab -->
          <div v-if="activeItemsTab === 'bookmarked'" class="items-container">
            <ItemList :items="formattedBookmarkedItems" :showStatusIndicators="true" :showPagination="false" />
            <div v-if="formattedBookmarkedItems.length === 0" class="no-items">
              <p>You haven't bookmarked any items yet.</p>
            </div>
          </div>

          <!-- Reserved Items Tab -->
          <div v-if="activeItemsTab === 'reserved'" class="items-container">
            <ItemList :items="formattedReservedItems" :showStatusIndicators="true" :showPagination="false" />
            <div v-if="formattedReservedItems.length === 0" class="no-items">
              <p>You haven't reserved any items yet.</p>
            </div>
          </div>
        </div>
      </div>

      <!-- Second Tab Container: Transactions -->
      <div class="tab-section">
        <h2 class="section-title">Transactions</h2>

        <!-- Tab Navigation -->
        <div class="tabs-container">
          <div
            class="tab"
            :class="{ active: activeTransactionsTab === 'sold' }"
            @click="activeTransactionsTab = 'sold'"
          >
            Sold Items
            <span class="count-badge">{{ formattedSoldItems.length }}</span>
          </div>
          <div
            class="tab"
            :class="{ active: activeTransactionsTab === 'bought' }"
            @click="activeTransactionsTab = 'bought'"
          >
            Bought Items
            <span class="count-badge">{{ formattedBoughtItems.length }}</span>
          </div>
        </div>

        <!-- Tab Content -->
        <div class="tab-content">
          <!-- Sold Items Tab -->
          <div v-if="activeTransactionsTab === 'sold'" class="items-container">
            <ItemList :items="formattedSoldItems" :showStatusIndicators="true" :showPagination="false"  />
            <div v-if="formattedSoldItems.length === 0" class="no-items">
              <p>You haven't sold any items yet.</p>
            </div>
          </div>

          <!-- Bought Items Tab -->
          <div v-if="activeTransactionsTab === 'bought'" class="items-container">
            <ItemList :items="formattedBoughtItems" :showStatusIndicators="true"  :showPagination="false" />
            <div v-if="formattedBoughtItems.length === 0" class="no-items">
              <p>You haven't bought any items yet.</p>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useFilterStore } from '@/stores/filterStore'
import { useItemStore } from '@/stores/itemStore'
import ItemList from '@/components/item/ItemList.vue'
import { Item } from '@/types/types';
import { bookmarkService } from '@/services/bookmark/bookmarkService'
import { ArrowLeft } from 'lucide-vue-next';

const bookmarkedItems = ref<Item[]>([]);
const itemStore = useItemStore();
const router = useRouter()
const authStore = useAuthStore()
const filterStore = useFilterStore()
const activeItemsTab = ref('active')
const activeTransactionsTab = ref('sold')

const goBack = () => {
  router.push('/user-profile')
}

onMounted(async () => {
  await authStore.checkAuth();
  if (!authStore.token) {
    await router.push('/login');
    return;
  }

  if (authStore.user && authStore.user.id) {
    console.log("Filtering items for seller ID:", authStore.user.id);
    filterStore.filterItemsBySellerId(authStore.user.id);
    console.log("Items returned by filterItemsBySellerId:", filterStore.itemsBySeller);

    // Add this to fetch bought items
    filterStore.filterItemsByBuyerId(authStore.user.id);
    console.log("Bought items:", filterStore.itemsBought);

    // Add this to fetch reserved items
    filterStore.filterReservedItemsByBuyerId(authStore.user.id);
    console.log("Reserved items:", filterStore.itemsReserved);

    await fetchBookmarkedItems();
  }
});

const fetchBookmarkedItems = async () => {
  try {
    // Get the bookmarks data from service
    const bookmarks = await bookmarkService.getUserBookmarks();
    console.log("Raw bookmarks data:", bookmarks);

    // Extract the item IDs from bookmarks
    const bookmarkedItemIds = bookmarks.map(bookmark =>
      bookmark.item?.id || bookmark.itemId
    ).filter(id => id !== undefined);

    // Filter the itemStore to get complete item objects
    bookmarkedItems.value = itemStore.items.filter((item: Item) =>
      bookmarkedItemIds.includes(item.id)
    );

    console.log("Processed bookmarked items:", bookmarkedItems.value);
  } catch (error) {
    console.error('Error fetching bookmarked items:', error);
    bookmarkedItems.value = [];
  }
};

const userPostedItems = computed(() => filterStore.itemsBySeller)

const formattedActiveItems = computed(() => {
  return userPostedItems.value
    .filter(item => item.archived !== true && item.status.toLowerCase() !== 'sold')
    .map(item => ({
      ...item,
    }));
});

const formattedArchivedItems = computed(() => {
  return userPostedItems.value
    .filter(item => item.archived === true)
    .map(item => ({
      ...item,
      archived: true,
    }));
});

const formattedBookmarkedItems = computed(() => {
  return bookmarkedItems.value.map(item => ({
    ...item,
    imageUrl: item.imageUrl || '/placeholder-image.jpg',
  }));
});


const formattedReservedItems = computed(() => {
  return filterStore.itemsReserved?.map(item => ({
    ...item,
    imageUrl: item.imageUrl || '/placeholder-image.jpg',
    status: 'RESERVED',
    reserver: { id: authStore.user?.id },
    reserved_by: authStore.user?.id,
    reservedById: authStore.user?.id,
  })) || [];
});

const formattedSoldItems = computed(() => {
  const soldItems = userPostedItems.value.filter(item =>
    item.status.toLowerCase() === 'sold'
  );

  return soldItems.map(item => ({
    ...item,
    imageUrl: item.imageUrl || '/placeholder-image.jpg',
  }));
});

const formattedBoughtItems = computed(() => {
  return filterStore.itemsBought?.map(item => ({
    ...item,
    imageUrl: item.imageUrl || '/placeholder-image.jpg',
    // Don't override the status here
  })) || [];
});


</script>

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
