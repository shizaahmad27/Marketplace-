<!-- AllUserPostsView.vue -->
<template>
  <div class="all-posts-container">
    <header class="page-header">
      <div class="header-content">
        <h1>All Your Posts</h1>
        <button class="back-button" @click="goBack">
          <i class="fas fa-arrow-left"></i> Back to Profile        </button>
      </div>
    </header>

    <main>
      <!-- Active Posts Section -->
      <section class="posts-section">
        <h2>Your Active Posts</h2>
        <div class="user-items-grid">
          <div v-for="item in activeItems" :key="item.id" class="item-card">
            <div class="item-actions">
              <button class="archive-btn" @click="archiveItem(item.id)">
                <i class="fas fa-archive"></i>
              </button>
            </div>
            <div class="item-content" @click="viewItem(item.id)">
              <img :src="item.image || '/default-placeholder.png'" alt="Item thumbnail">
              <div class="item-details">
                <h3>{{ item.title }}</h3>
                <p class="price">{{ formatPrice(item.price) }}</p>
              </div>
            </div>
          </div>
          <div v-if="activeItems.length === 0" class="no-items">
            <p>You don't have any active posts.</p>
          </div>
        </div>
      </section>

      <!-- Archived Posts Section -->
      <section class="posts-section archived-section">
        <h2>Your Archived Posts</h2>
        <div class="user-items-grid">
          <div v-for="item in archivedItems" :key="item.id" class="item-card archived">
            <div class="item-actions">
              <button class="unarchive-btn" @click="unarchiveItem(item.id)">
                <i class="fas fa-box-open"></i>
              </button>
            </div>
            <div class="item-content" @click="viewItem(item.id)">
              <img :src="item.image || '/default-placeholder.png'" alt="Item thumbnail">
              <div class="item-details">
                <h3>{{ item.title }}</h3>
                <p class="price">{{ formatPrice(item.price) }}</p>
                <p class="archived-date">Archived: {{ formatDate(item.archivedDate) }}</p>
              </div>
            </div>
          </div>
          <div v-if="archivedItems.length === 0" class="no-items">
            <p>You don't have any archived posts.</p>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useFilterStore } from '@/stores/filterStore';
import ItemList from '@/components/ItemList.vue';
import axios from 'axios';


const router = useRouter();
const authStore = useAuthStore();
const filterStore = useFilterStore();

const activeItems = ref([]);
const archivedItems = ref([]);
const isLoading = ref(false);

const goBack = () => {
  router.push('/user-profile');
};

const viewItem = (itemId: number) => {
  router.push(`/item/${itemId}`);
};

const formatDate = (dateString) => {
  if (!dateString) return 'N/A';
  const date = new Date(dateString);
  return date.toLocaleDateString();
};

const formatPrice = (price: number) => {
  return `$${price.toFixed(2)}`;
};


const fetchUserItems = async () => {
  isLoading.value = true;
  try {
    if (!authStore.user?.id) return;

    // Get all items for the user
    await filterStore.filterItemsBySellerId(authStore.user.id);
    const allItems = filterStore.itemsBySeller;

    // Split into active and archived
    activeItems.value = allItems.filter(item => !item.archived).map(item => ({
      id: item.id,
      title: item.name,
      price: item.price,
      image: item.imageUrl || null
    }));

    archivedItems.value = allItems.filter(item => item.archived).map(item => ({
      id: item.id,
      title: item.name,
      price: item.price,
      image: item.imageUrl || null,
      archivedDate: item.archivedDate
    }));
  } catch (error) {
    console.error('Error fetching items:', error);
  } finally {
    isLoading.value = false;
  }
};

// Archive an item
const archiveItem = async (itemId) => {
  try {
    // Send API request to update archived status
    await axios.put(`/api/items/${itemId}/archive`, {}, {
      headers: {
        Authorization: `Bearer ${authStore.token}`
      }
    });

    // Refresh the items list
    await fetchUserItems();

  } catch (error) {
    console.error('Error archiving item:', error);
    alert('Failed to archive item.');
  }
};

// Unarchive an item
const unarchiveItem = async (itemId) => {
  try {
    // Send API request to update archived status
    await axios.put(`/api/items/${itemId}/unarchive`, {}, {
      headers: {
        Authorization: `Bearer ${authStore.token}`
      }
    });

    // Refresh the items list
    await fetchUserItems();

  } catch (error) {
    console.error('Error unarchiving item:', error);
    alert('Failed to unarchive item.');
  }
};

onMounted(async () => {
  await authStore.checkAuth();
  if (!authStore.token) {
    router.push('/login');
    return;
  }

  await fetchUserItems();
});


const userPostedItems = computed(() => filterStore.itemsBySeller);

const formattedPostedItems = computed(() => {
  return userPostedItems.value.map(item => ({
    id: item.id,
    title: item.name,
    price: item.price
  }));
});
</script>

<style scoped>
.all-posts-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

.page-header {
  background-color: #f5f5f5;
  padding: 20px;
  margin-bottom: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;

}

.back-button {
  display: flex;
  align-items: center;
  background-color: #0056b3;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 10px 15px;
  cursor: pointer;
  margin-left: auto;
}

.back-button:hover {
  background-color: #003d82;
}

.back-button .material-icons {
  margin-right: 5px;
}

.items-container {
  margin-top: 20px;
}

.no-items {
  text-align: center;
  padding: 40px;
  background-color: #f9f9f9;
  border-radius: 8px;
}

.back-button i {
  margin-right: 5px;
}
</style>
