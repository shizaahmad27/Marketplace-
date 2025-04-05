<template>
  <div class="all-posts-container">
    <header class="page-header">
      <div class="header-content">
        <h1>Your Marketplace Items</h1>
        <button class="back-button" @click="goBack">
          <i class="fas fa-arrow-left"></i> Back to Profile
        </button>
      </div>
    </header>

    <main class="posts-main">
      <div class="tabs-container">
        <div class="tab" :class="{ active: activeTab === 'active' }" @click="activeTab = 'active'">
          Active Items
          <span class="count-badge">{{ formattedActiveItems.length }}</span>
        </div>
        <div
          class="tab"
          :class="{ active: activeTab === 'archived' }"
          @click="activeTab = 'archived'"
        >
          Archived Items
          <span class="count-badge">{{ formattedArchivedItems.length }}</span>
        </div>
        <div class="tab" :class="{ active: activeTab === 'sold' }" @click="activeTab = 'sold'">
          Sold Items
          <span class="count-badge">{{ formattedSoldItems.length }}</span>
        </div>
      </div>

      <div class="tab-content">
        <div v-if="activeTab === 'active'" class="items-container">
          <ItemList :items="formattedActiveItems" />
          <div v-if="formattedActiveItems.length === 0" class="no-items">
            <p>You don't have any active items.</p>
          </div>
        </div>

        <div v-if="activeTab === 'archived'" class="items-container">
          <ItemList :items="formattedArchivedItems" />
          <div v-if="formattedArchivedItems.length === 0" class="no-items">
            <p>You don't have any archived items.</p>
          </div>
        </div>

        <div v-if="activeTab === 'sold'" class="items-container">
          <ItemList :items="formattedSoldItems" />
          <div v-if="formattedSoldItems.length === 0" class="no-items">
            <p>You haven't sold any items yet.</p>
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
import { archivedItemService } from '@/services/item/archivedItemService'
import ItemList from '@/components/ItemList.vue'

const router = useRouter()
const authStore = useAuthStore()
const filterStore = useFilterStore()
const activeTab = ref('active')
const itemStore = useItemStore()

const goBack = () => {
  router.push('/user-profile')
}

onMounted(async () => {
  await authStore.checkAuth()
  if (!authStore.token) {
    router.push('/login')
    return
  }

  if (authStore.user && authStore.user.id) {
    filterStore.filterItemsBySellerId(authStore.user.id)
  }
})

const userPostedItems = computed(() => filterStore.itemsBySeller)

const formattedActiveItems = computed(() => {
  return userPostedItems.value
    .filter((item) => item.status !== 'archived' && item.status !== 'sold')
    .map((item) => ({
      id: item.id,
      title: item.name,
      price: item.price,
      actions: [
        {
          icon: 'fas fa-archive',
          label: 'Archive',
          class: 'archive-btn',
          onClick: () => archiveItem(item.id),
        },
      ],
    }))
})

const formattedArchivedItems = computed(() => {
  return userPostedItems.value
    .filter((item) => item.status === 'archived')
    .map((item) => ({
      id: item.id,
      title: item.name,
      price: item.price,
      status: 'archived',
      actions: [
        {
          icon: 'fas fa-box-open', // Icon for unarchive
          label: 'Unarchive',
          class: 'unarchive-btn',
          onClick: () => unarchiveItem(item.id),
        },
      ],
    }))
})

const formattedSoldItems = computed(() => {
  return userPostedItems.value
    .filter((item) => item.status === 'sold')
    .map((item) => ({
      id: item.id,
      title: item.name,
      price: item.price,
      image: item.image || '/placeholder-image.jpg',
      status: 'sold',
    }))
})

async function archiveItem(itemId: number) {
  try {
    const response = await archivedItemService.archiveItem(itemId);

    const itemIndex = userPostedItems.value.findIndex(item => item.id === itemId);
    if (itemIndex !== -1) {
      userPostedItems.value[itemIndex].status = 'archived';
    }

    if (authStore.user?.id) {
      await filterStore.filterItemsBySellerId(authStore.user.id);
    }

    router.push({ path: '/AllUserPosts' });


  } catch (error) {
    console.error('Error archiving item:', error);
  }
}

async function unarchiveItem(itemId: number) {
  try {
    const response = await archivedItemService.unarchiveItem(itemId);

    const itemIndex = userPostedItems.value.findIndex(item => item.id === itemId);
    if (itemIndex !== -1) {
      userPostedItems.value[itemIndex].status = 'active';
    }

    if (authStore.user?.id) {
      await filterStore.filterItemsBySellerId(authStore.user.id);
    }

  } catch (error) {
    console.error('Error unarchiving item:', error);
  }
}
</script>

<style scoped>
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
  background-color: #ffffff;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.tabs-container {
  display: flex;
  border-bottom: 1px solid #eaeaea;
  background-color: #f9f9f9;
}

.tab {
  padding: 16px 24px;
  font-size: 15px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  display: flex;
  align-items: center;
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
}

.no-items {
  text-align: center;
  padding: 40px;
  background-color: #f9f9f9;
  border-radius: 8px;
  color: #666;
}

.create-button {
  margin-top: 16px;
  background-color: #28a745;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 10px 16px;
  font-size: 14px;
  cursor: pointer;
  transition: background-color 0.2s;
  display: inline-flex;
  align-items: center;
}

.create-button:hover {
  background-color: #218838;
}

.create-button i {
  margin-right: 8px;
}

/* Add to your <style> section */
.items-container {
  max-height: 600px;
  overflow-y: auto;
  display: grid;
  gap: 16px;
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
</style>
