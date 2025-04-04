import BaseService from "../baseService";
import type { Category } from "@/types/types";

class CategoryService extends BaseService {
  constructor() {
    super('categories');
  }
  async getCategories(): Promise<any> {
    console.log('Fetching categories');
    const response = await this.get("all");
    console.log('Fetched categories:', response.categories);
    return response.categories;
  }

  async deleteCategory(id: string): Promise<void> {
    try {
      const response = await this.delete(id);
      console.log('Category deleted:', response);
    } catch (error) {
      console.error('Failed to delete category', error);
      throw error; // Re-throw so it can be handled by the caller
    }
  }
  async addCategory(category: Omit<Category, 'id'>): Promise<Category> {
    try {
      // Generate slug if not provided
      if (!category.slug) {
        category.slug = this.generateSlug(category.name);
      }

      // Use the post method from BaseService
      const newCategory = await this.post('', category);

      return newCategory as Category;
    } catch (error) {
      console.error('Failed to add category', error);
      throw error; // Re-throw so it can be handled by the caller
    }
  }
  private generateSlug(name: string): string {
    return name
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-')
    .replace(/(^-|-$)/g, '');
  }
}

export const categoryService = new CategoryService();
