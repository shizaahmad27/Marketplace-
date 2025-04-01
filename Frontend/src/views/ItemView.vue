<script setup lang="ts">
import { ref, defineProps } from "vue";
import type { Item } from "@/types/types";

const props = defineProps<{ item: Item }>();
const liked = ref(false);

const toggleLike = () => {
  liked.value = !liked.value;
};
</script>

<template>
  <div class="item-view-container">
    <!--- <img :src="item.imageUrl" :alt="item.name" class="item-image" /> -->
    <h1 class="item-title">{{ item.name }}</h1>
    <p class="item-description">{{ item.fullDescription }}</p>
    <p class="item-price">{{ item.price.toFixed(2) }} kr</p>
    <p class="item-location">
      📍 {{ item.location.latitude }}, {{ item.location.longitude }}
    </p>

    <div class="buttons">
      <button @click="toggleLike" class="like-button">
        <i :class="liked ? 'fa-solid fa-heart' : 'fa-regular fa-heart'"></i>
        <span v-if="liked"> Liked</span>
        <span v-else> Like</span>
      </button>
      <button class="buy-button">
        <i class="fa-solid fa-shopping-cart"></i> Buy Now
      </button>
      <button class="message-button">
        <i class="fa-solid fa-comment-dots"></i> Message Seller
      </button>
    </div>
  </div>
</template>

<style scoped>
.item-view-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  text-align: center;
}

.item-image {
  width: 100%;
  height: 400px;
  object-fit: cover;
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.item-title {
  font-size: 1.8rem;
  font-weight: bold;
  margin: 10px 0;
}

.item-description {
  font-size: 1rem;
  color: #555;
  margin: 10px 0;
}

.item-price {
  font-size: 1.4rem;
  font-weight: bold;
  margin: 10px 0;
}

.item-location {
  font-size: 1rem;
  color: #777;
  margin: 10px 0;
}

.buttons {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 20px;
}

button {
  padding: 10px 20px;
  border: none;
  cursor: pointer;
  font-size: 1rem;
  border-radius: 6px;
  display: flex;
  align-items: center;
}

.like-button {
  background-color: #f1f1f1;
  color: #333;
  transition: background-color 0.3s;
}

.like-button:hover {
  background-color: #e1e1e1;
}

.buy-button {
  background-color: #28a745;
  color: white;
}

.buy-button:hover {
  background-color: #218838;
}

.message-button {
  background-color: #007bff;
  color: white;
}

.message-button:hover {
  background-color: #0056b3;
}

button i {
  margin-right: 8px;
}
</style>
