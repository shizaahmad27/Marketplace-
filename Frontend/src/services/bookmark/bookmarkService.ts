// /src/services/bookmark/bookmarkService.ts
import BaseService from "../baseService";
import { useUserStore } from "@/stores/userStore";
import type { Item } from "@/types/types";

class BookmarkService extends BaseService {
  constructor() {
    super('bookmarks');
  }

  async bookmarkItem(itemId: number): Promise<boolean> {
    try {
      const userStore = useUserStore();
      const userId = userStore.user?.id;

      if (!userId) {
        console.error('User ID not found');
        return false;
      }

      // Match the backend endpoint and payload format
      const response = await this.post(`bookmarkItem`, {
        userId: userId,
        itemId: itemId
      });

      return !!response;
    } catch (error) {
      console.error('Error bookmarking item:', error);
      return false;
    }
  }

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
