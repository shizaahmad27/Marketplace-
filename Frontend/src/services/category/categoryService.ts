import BaseService from "../baseService";
import type { Category } from "@/types/types";

/**
 * Service for managing product categories
 * Provides functionality to fetch, add, and delete categories
 * @extends BaseService
 */
class CategoryService extends BaseService {
  /**
   * Creates a new CategoryService instance
   * Uses 'categories' as the base endpoint
   */
  constructor() {
    super('categories');
  }

  /**
   * Fetches all available categories
   * @returns Promise<any> List of categories
   */
  async getCategories(): Promise<any> {
    console.log('Fetching categories');
    const response = await this.get("all");
    console.log('Fetched categories:', response.categories);
    return response.categories;
  }

  /**
   * Deletes a category by ID
   * @param id - ID of the category to delete
   * @throws Error If deletion fails
   */
  async deleteCategory(id: number): Promise<void> {
    try {
      const response = await this.delete(`delete/${id}`);
      console.log('Category deleted:', response);
    } catch (error) {
      console.error('Failed to delete category', error);
      throw error;
    }
  }

  /**
   * Adds a new category
   * @param category - Category data without ID
   * @returns Promise<Category> Newly created category with ID
   * @throws Error If category creation fails
   */
  async addCategory(category: {
    name: string
    description?: string
    slug: string
    iconName: string | null
  }): Promise<Category> {
    try {
      // Generate slug if not provided
      if (!category.slug) {
        category.slug = this.generateSlug(category.name);
      }

      const categoryData = {
        ...category,
        icon: category.iconName ?? null,
      }

      console.log('Adding category with data:', categoryData)

      // Use the post method from BaseService
      const newCategory = await this.post('add', category)
      console.log('Category added:', newCategory)

      return newCategory as Category
    } catch (error) {
      console.error('Failed to add category', error)
      throw error
    }
  }

  /**
   * Generates a URL-friendly slug from a category name
   * @param name - Category name to convert to slug
   * @returns string URL-friendly slug
   * @private
   */
  private generateSlug(name: string): string {
    return name
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/(^-|-$)/g, '')
  }
}

export const categoryService = new CategoryService();
