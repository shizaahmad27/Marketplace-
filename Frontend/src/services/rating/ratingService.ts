import BaseService from '../baseService';

class RatingService extends BaseService {
  constructor() {
    super('ratings');
  }

  async getSellerRatingSummary(sellerId: number) {
    return await this.get(`seller/${sellerId}/summary`);
  }

  async getSellerRatings(sellerId: number) {
    return await this.get(`seller/${sellerId}`);
  }

  async canRateSeller(buyerId: number, sellerId: number, itemId: number) {
    return await this.get('can-rate', {
      params: { buyerId, sellerId, itemId }
    });
  }

  async submitRating(data: {
    score: number,
    comment?: string,
    buyer: { id: number },
    seller: { id: number },
    item: { id: number }
  }) {
    return await this.post('', data);
  }


  async hasUserRatedSeller(
    buyerId: number,
    sellerId: number,
    itemId: number
  ): Promise<boolean> {
    try {
      const response = await this.get<boolean>(
        `/api/ratings/check?buyerId=${buyerId}&sellerId=${sellerId}&itemId=${itemId}`
      );
      return response.data;
    } catch (error) {
      console.error('Error checking if user has rated seller:', error);
      // In case of error, assume user hasn't rated to prevent blocking functionality
      return false;
    }
  }
}

export const ratingService = new RatingService();
