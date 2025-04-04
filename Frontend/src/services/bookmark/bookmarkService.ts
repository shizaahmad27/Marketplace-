import BaseService from "../baseService";
import type { Bookmark } from "@/types/types";

class BookmarkService extends BaseService {
  constructor() {
    super('bookmarks');
  }

  async bookmarkItem(itemId: number): Promise<number> {

    const userId = localStorage.getItem('userId');
    if (!userId) {
      throw new Error('User ID not found in local storage');
    }

    const bookmarkData = {
      userId: Number(userId),
      itemId,
    };

    const response = await this.post('bookmarkItem', bookmarkData);
    return response.id;

  }


  async removeBookmark(bookmarkId: number | null): Promise<void> {
    if (bookmarkId === null) {
      throw new Error('Cannot remove bookmark: Invalid bookmark ID');
    }
    await this.delete(`${bookmarkId}`);
  }

 async getCurrentUserBookmarks(): Promise<Bookmark[]> {
   const userId = localStorage.getItem('userId');
   if (!userId) return [];

   try {
     const response = await this.get(`user/${userId}`);
     return response;
   } catch (error) {
     console.error('Error fetching user bookmarks:', error);
     return [];
   }
 }

}

export const bookmarkService = new BookmarkService();
