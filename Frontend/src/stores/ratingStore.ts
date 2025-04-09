// src/stores/ratingStore.ts
import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import { ratingService } from '@/services/rating/ratingService';
import type { Rating, RatingSummary } from '@/types/types';

/**
 * Store for managing user ratings and rating summaries
 * @returns Object Pinia store with state, actions, and getters for rating management
 */
export const useRatingStore = defineStore('rating', () => {
  // State
  /**
   * Collection of seller ratings indexed by seller ID
   */
  const sellerRatings = ref<Record<number, Rating[]>>({});

  /**
   * Collection of rating summaries indexed by seller ID
   */
  const ratingSummaries = ref<Record<number, RatingSummary>>({});

  /**
   * Loading state indicator for rating operations
   */
  const loadingRatings = ref(false);

  // Actions
  /**
   * Fetches ratings for a specific seller
   * @param sellerId - ID of the seller whose ratings to fetch
   * @param forceRefresh - Whether to force refresh regardless of cache
   * @returns Rating[] Array of seller ratings
   */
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

  /**
   * Fetches rating summary (average rating and total count) for a specific seller
   * @param sellerId - ID of the seller whose rating summary to fetch
   * @returns RatingSummary Summary containing average rating and total ratings count
   */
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

  /**
   * Submits a new rating for a seller and refreshes related data
   * @param rating - Rating data to submit
   * @returns Promise Result of the rating submission
   * @throws Error If rating submission fails
   */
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
