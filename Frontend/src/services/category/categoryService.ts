import BaseService from "../baseService";

class CategoryService extends BaseService {
  constructor() {
    super('category');
  }
  async getCategories(): Promise<any> {
      return await this.get();
  }
}

export const categoryService = new CategoryService();
