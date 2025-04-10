<script setup lang="ts">
/**
 * AllUserPostsView.vue
 * This component displays all user posts, including items for sale and transactions.
 * It includes a status legend and two tabs: Your Items and Transactions.
 * The component fetches data from the profileItemStore and handles navigation.
 */
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useProfileItemStore } from '@/stores/profileItemStore.ts'
import { useI18n } from 'vue-i18n'
import { ArrowLeft } from 'lucide-vue-next'
import StatusLegend from '@/components/allUserPosts/StatusLegend.vue'
import TabYourItems from "@/components/allUserPosts/TabYourItems.vue";
import TabTransactions from "@/components/allUserPosts/TabTransactions.vue";

const { t } = useI18n()
const router = useRouter()
const authStore = useAuthStore()
const profileItemStore = useProfileItemStore()


// Navigation handler to return to the main profile page
const goBack = () => {
  router.push('/user-profile')
}

// Function to refresh all collections of items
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
      <!-- Status Legend -->
      <StatusLegend/>

      <!-- First Tab Container: Your Items -->
      <TabYourItems/>

      <!-- Second Tab Container: Transactions -->
      <TabTransactions/>

    </main>
  </div>
</template>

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
  display: flex;
  flex-direction: column;
  gap: 24px;
}
</style>
