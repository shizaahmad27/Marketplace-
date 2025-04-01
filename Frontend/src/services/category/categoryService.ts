import BaseService from "../baseService";

class CategoryService extends BaseService {
  constructor() {
    super('categories');
  }
  async getCategories(): Promise<any> {
    const response = await this.get("all");
    return response.categories;
  }
}

export const categoryService = new CategoryService();
