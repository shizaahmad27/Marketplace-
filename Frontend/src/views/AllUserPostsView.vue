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
      <div class="items-container">
        <ItemList :items="formattedPostedItems" />

        <div v-if="formattedPostedItems.length === 0" class="no-items">
          <p>You haven't posted any items yet.</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useFilterStore } from '@/stores/filterStore';
import ItemList from '@/components/ItemList.vue';

const router = useRouter();
const authStore = useAuthStore();
const filterStore = useFilterStore();

const goBack = () => {
  router.push('/user-profile');
};

onMounted(async () => {
  await authStore.checkAuth();
  if (!authStore.token) {
    router.push('/login');
    return;
  }

  if (authStore.user && authStore.user.id) {
    filterStore.filterItemsBySellerId(authStore.user.id);
  }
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
