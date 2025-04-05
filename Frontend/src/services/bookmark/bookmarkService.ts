import BaseService from "../baseService";
import type { Bookmark } from "@/types/types";
import { useUserStore } from "@/stores/userStore";

class BookmarkService extends BaseService {
  constructor() {
    super('bookmarks');
  }

  async bookmarkItem(itemId: number): Promise<number> {
    // Get user ID from store first, then fallback to localStorage
    let userId: number | null = null;

    try {
      const userStore = useUserStore();
      userId = userStore.user?.id || null;
    } catch (error) {
      console.log("Could not access user store, falling back to localStorage");
    }

    // Fallback to localStorage if not found in store
    if (!userId) {
      const storedUserId = localStorage.getItem('userId');
      userId = storedUserId ? parseInt(storedUserId) : null;
    }

    // Validate we have a user ID
    if (!userId) {
      throw new Error("User ID not found. Please log in again.");
    }

    try {
      console.log("Sending bookmark request with data:", {
        userId: userId,
        itemId: itemId
      });

      const response = await this.post('bookmarkItem', {
        userId: userId,
        itemId: itemId
      });
      console.log('Response from bookmarking item:', response);
      return response;
    } catch (error) {
      console.error('Error bookmarking item:', error);
      throw error;
    }
  }

  async unbookmarkItem(bookmarkId: number): Promise<void> {
    try {
      console.log("Removing bookmark with ID:", bookmarkId);
      await this.delete(`${bookmarkId}`);
      console.log("Bookmark successfully removed");
    } catch (error) {
      console.error("Error removing bookmark:", error);
      throw error;
    }
  }

  async getCurrentUserBookmarks(): Promise<Bookmark[]> {
    try {
      console.log("Fetching current user bookmarks");
      const bookmarks = await this.get('userBookmarks');
      console.log("Retrieved bookmarks:", bookmarks);
      return bookmarks;
    } catch (error) {
      console.error("Error fetching user bookmarks:", error);
      throw error;
    }
  }

  async getUserBookmarks(userId: number): Promise<Bookmark[]> {
    try {
      console.log("Fetching bookmarks for user ID:", userId);
      const bookmarks = await this.get(`user/${userId}`);
      console.log("Retrieved bookmarks:", bookmarks);
      return bookmarks;
    } catch (error) {
      console.error("Error fetching user bookmarks:", error);
      throw error;
    }
  }

  async checkBookmarkStatus(itemId: number): Promise<boolean> {
    let userId: number | null = null;

    try {
      const userStore = useUserStore();
      userId = userStore.user?.id || null;
    } catch (error) {
      console.log("Could not access user store, falling back to localStorage");
    }

    // Fallback to localStorage if not found in store
    if (!userId) {
      const storedUserId = localStorage.getItem('userId');
      userId = storedUserId ? parseInt(storedUserId) : null;
    }

    // Validate we have a user ID
    if (!userId) {
      throw new Error("User ID not found. Please log in again.");
    }

    try {
      console.log("Checking bookmark status for user:", userId, "and item:", itemId);
      const isBookmarked = await this.get('checkStatus', {
        params: {
          userId: userId,
          itemId: itemId
        }
      });
      console.log("Bookmark status:", isBookmarked);
      return isBookmarked;
    } catch (error) {
      console.error("Error checking bookmark status:", error);
      throw error;
    }
  }
}

export const bookmarkService = new BookmarkService();
