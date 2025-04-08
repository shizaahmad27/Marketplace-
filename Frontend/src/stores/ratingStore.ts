// src/stores/ratingStore.ts
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { ratingService } from '@/services/rating/ratingService';
import type { Rating, RatingSummary } from '@/types/types';

export const useRatingStore = defineStore('rating', () => {
  // State
  const sellerRatings = ref<Record<number, Rating[]>>({});
  const ratingSummaries = ref<Record<number, RatingSummary>>({});
  const loadingRatings = ref(false);

  // Actions
  async function fetchSellerRatings(sellerId: number, forceRefresh = false) {
    if (sellerRatings.value[sellerId] && sellerRatings.value[sellerId].length > 0) {
      return sellerRatings.value[sellerId];
    }

    loadingRatings.value = true;
    try {
      const ratings = await ratingService.getSellerRatings(sellerId);
      sellerRatings.value[sellerId] = ratings;
      return ratings;
    } catch (error) {
      console.error('Error fetching seller ratings:', error);
      return [];
    } finally {
      loadingRatings.value = false;
    }
  }

  async function fetchRatingSummary(sellerId: number) {
    if (ratingSummaries.value[sellerId]) {
      return ratingSummaries.value[sellerId];
    }
    try {
      const summary = await ratingService.getSellerRatingSummary(sellerId);
      ratingSummaries.value[sellerId] = summary;
      return summary;
    } catch (error) {
      console.error('Error fetching rating summary:', error);
      return { averageRating: 0, totalRatings: 0 };
    }
  }

  async function submitRating(rating: any) {
    try {
      const result = await ratingService.submitRating(rating);

      // Update the store after submission
      if (rating.seller && rating.seller.id) {
        // Refresh the seller's ratings
        await fetchSellerRatings(rating.seller.id, true);
        await fetchRatingSummary(rating.seller.id);
      }

      return result;
    } catch (error) {
      console.error('Error submitting rating:', error);
      throw error;
    }
  }

  return {
    sellerRatings,
    ratingSummaries,
    loadingRatings,
    fetchSellerRatings,
    fetchRatingSummary,
    submitRating
  };
});
