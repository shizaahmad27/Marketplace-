import BaseService from "../baseService";
import type { Image } from "@/types/types";

class ImageService extends BaseService {

  constructor() {
    super('images');
  }

  async getImage(): Promise<Image[]> {
    const response = await this.get();
    console.log('Fetched items:', response);  // Logging based on the correct property
    return response;
  }

  async addImage(newImage: Omit<Image, 'id'>): Promise<Image> {
    console.log("add Image:", newImage);
    const response =  await this.post("add", newImage);
    console.log("response : " , response);
    return response
  }
}

export const imageService = new ImageService();
