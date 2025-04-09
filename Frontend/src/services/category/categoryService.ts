import BaseService from "../baseService";
import type { Category } from "@/types/types";

class CategoryService extends BaseService {
  constructor() {
    super('categories')
  }
  async getCategories(): Promise<any> {
    console.log('Fetching categories')
    const response = await this.get('all')
    console.log('Fetched categories:', response.categories)
    return response.categories
  }

  async deleteCategory(id: number): Promise<void> {
    try {
      const response = await this.delete(`delete/${id}`)
      console.log('Category deleted:', response)
    } catch (error) {
      console.error('Failed to delete category', error)
      throw error
    }
  }

  async addCategory(category: {
    name: string
    description?: string
    slug: string
    icon: string | null
  }): Promise<Category> {
    try {
      // Generate slug if not provided
      if (!category.slug) {
        category.slug = this.generateSlug(category.name)
      }

      const categoryData = {
        ...category,
        icon: category.icon ?? null,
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
  private generateSlug(name: string): string {
    return name
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '-')
      .replace(/(^-|-$)/g, '')
  }
}

export const categoryService = new CategoryService();
