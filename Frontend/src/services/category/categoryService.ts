import BaseService from "../baseService";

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
}

export const categoryService = new CategoryService();
