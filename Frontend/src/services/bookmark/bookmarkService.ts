import BaseService from "../baseService";
import { useUserStore } from "@/stores/userStore";
import type { Item } from "@/types/types";
import { useAuthStore } from '@/stores/auth.ts'

/**
 * Service for managing item bookmarks
 * Provides functionality to bookmark, unbookmark, and check bookmark status
 * @extends BaseService
 */
class BookmarkService extends BaseService {
  /**
   * Creates a new BookmarkService instance
   * Uses 'bookmarks' as the base endpoint
   */
  constructor() {
    super('bookmarks');
  }

  /**
   * Bookmarks an item for the current user
   * @param itemId - ID of the item to bookmark
   * @returns Promise<boolean> True if successful, false otherwise
   */
  async bookmarkItem(itemId: number): Promise<boolean> {
    try {
      const authStore = useAuthStore();
      const userId = authStore.user?.id;

      console.log("Bookmarking item ", itemId, " for user ", userId);
      if (!userId) {
        await authStore.fetchUserProfile();
        if(!authStore.user?.id) {
          console.error('User ID not found');
          return false;
        }
        console.log('User ID fetched:', authStore.user.id);
      }

      // Ensure that both values are numbers
      const userIdNum = Number(authStore.user?.id || 0);
      const itemIdNum = Number(itemId);

      if (isNaN(userIdNum) || isNaN(itemIdNum)) {
        console.error('Invalid ID values: userId=', authStore.user?.id, 'itemId=', itemId);
        return false;
      }

      // Match the backend endpoint and payload format
      const response = await this.post(`bookmarkItem`, {
        userId: userIdNum,
        itemId: itemIdNum
      });

      return !!response;
    } catch (error) {
      console.error('Error bookmarking item:', error);
      return false;
    }
  }

  /**
   * Removes a bookmark for an item
   * @param itemId - ID of the item to unbookmark
   * @returns Promise<boolean> True if successful, false otherwise
   */
  async unbookmarkItem(itemId: number): Promise<boolean> {
    try {
      // Get user's bookmarks
      const bookmarks = await this.getUserBookmarks();
      console.log('Fetched bookmarks:', bookmarks);

      // First check if the bookmark has an item object
      let bookmark = bookmarks.find(b => b.item && b.item.id === itemId);

      // If not found, try with direct itemId property
      if (!bookmark) {
        bookmark = bookmarks.find(b => b.itemId === itemId);
      }

      if (!bookmark) {
        console.error('Bookmark not found for item ID:', itemId);
        return false;
      }

      console.log('Found bookmark to delete:', bookmark);

      // Use DELETE request with bookmarkId
      await this.delete(`${bookmark.id}`);
      return true;
    } catch (error) {
      console.error('Error unbookmarking item:', error);
      return false;
    }
  }

  /**
   * Gets all bookmarked items for a specific user
   * @param userId - ID of the user whose bookmarks to fetch
   * @returns Promise<Item[]> Array of bookmarked items
   */
  async getBookmarksByUserId(userId: number): Promise<Item[]> {
    try {
      // Use the endpoint for user bookmarks
      const response = await this.get(`user/${userId}`);
      return response;
    } catch (error) {
      console.error('Error getting bookmarks by user ID:', error);
      return [];
    }
  }

  /**
   * Gets all bookmarks for the current authenticated user
   * @returns Promise<any[]> Array of bookmark objects
   */
  async getUserBookmarks(): Promise<any[]> {
    try {
      // Use the endpoint for current user's bookmarks
      const response = await this.get(`userBookmarks`);
      return response || [];
    } catch (error) {
      console.error('Error getting user bookmarks:', error);
      return [];
    }
  }

  /**
   * Checks if an item is bookmarked by the current user
   * @param itemId - ID of the item to check
   * @returns Promise<boolean> True if item is bookmarked, false otherwise
   */
  async checkBookmarkStatus(itemId: number): Promise<boolean> {
    try {
      const userStore = useUserStore();
      const userId = userStore.user?.id;

      if (!userId) {
        return false;
      }

      // Use the correct endpoint with query parameters
      return await this.get(`checkBookmarkStatus?itemId=${itemId}&userId=${userId}`);
    } catch (error) {
      console.error('Error checking bookmark status:', error);
      return false;
    }
  }
}

export const bookmarkService = new BookmarkService();
