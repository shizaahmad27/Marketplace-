import BaseService from "../baseService";
import type { Image } from "@/types/types";

class ImageService extends BaseService {
  constructor() {
    super('images');
  }

  async getImage(): Promise<Image[]> {
    const response = await this.get();
    console.log('Fetched images:', response);
    return response;
  }

  // Accept a FormData payload instead of a plain object
  async addImage(data: FormData): Promise<Image> {
    console.log("add Image with FormData:", data);
    const response = await this.post("add", data);
    console.log("response:", response);
    return response;
  }
}

export const imageService = new ImageService();
