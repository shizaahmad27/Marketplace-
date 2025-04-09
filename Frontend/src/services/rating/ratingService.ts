/**
 * @fileoverview Service for managing seller ratings and reviews.
 */

import BaseService from '../baseService';

/**
 * Service class for handling seller rating operations.
 * @extends BaseService
 */
class RatingService extends BaseService {
  /**
   * Creates a new RatingService instance.
   * Initializes the base service with 'ratings' endpoint.
   */
  constructor() {
    super('ratings');
  }

  /**
   * Retrieves a summary of ratings for a specific seller.
   *
   * @param sellerId - The ID of the seller to get ratings summary for
   * @returns Promise<any> A promise that resolves to the seller's rating summary
   */
  async getSellerRatingSummary(sellerId: number) {
    return await this.get(`seller/${sellerId}/summary`);
  }

  /**
   * Retrieves all ratings for a specific seller.
   *
   * @param sellerId - The ID of the seller to get ratings for
   * @returns Promise<any> A promise that resolves to the seller's ratings
   */
  async getSellerRatings(sellerId: number) {
    return await this.get(`seller/${sellerId}`);
  }

  /**
   * Checks if a buyer can rate a specific seller for a particular item.
   *
   * @param buyerId - The ID of the buyer
   * @param sellerId - The ID of the seller to be rated
   * @param itemId - The ID of the item involved in the transaction
   * @returns Promise<any> A promise that resolves to the permission status
   */
  async canRateSeller(buyerId: number, sellerId: number, itemId: number) {
    return await this.get('can-rate', {
      params: { buyerId, sellerId, itemId }
    });
  }

  /**
   * Submits a rating for a seller.
   *
   * @param data - The rating data
   * @param data.score - The rating score
   * @param [data.comment] - Optional comment with the rating
   * @param data.buyer - The buyer information
   * @param data.buyer.id - The ID of the buyer
   * @param data.seller - The seller information
   * @param data.seller.id - The ID of the seller
   * @param  data.item - The item information
   * @param data.item.id - The ID of the item
   * @returns Promise<any> A promise that resolves to the submission result
   */
  async submitRating(data: {
    score: number,
    comment?: string,
    buyer: { id: number },
    seller: { id: number },
    item: { id: number }
  }) {
    return await this.post('', data);
  }

  /**
   * Checks if a user has already rated a seller for a specific item.
   *
   * @param buyerId - The ID of the buyer
   * @param sellerId - The ID of the seller
   * @param itemId - The ID of the item
   * @returns Promise<boolean> A promise that resolves to true if the user has already rated, false otherwise
   */
  async hasUserRatedSeller(
    buyerId: number,
    sellerId: number,
    itemId: number
  ): Promise<boolean> {
    try {
      const response = await this.get('has-rated', {
        params: { buyerId, sellerId, itemId }
      });
      return response.data;
    } catch (error) {
      console.error('Error checking if user has rated seller:', error);
      return false;
    }
  }
}

export const ratingService = new RatingService();
