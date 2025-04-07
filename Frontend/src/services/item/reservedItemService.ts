import BaseService from "../baseService";
import type { Item, Location } from "@/types/types";
import {useRouter} from "vue-router";

const router = useRouter()

class ReservedItemService extends BaseService {
  constructor() {
    super('archive');
  }

  // In your itemService.ts
  async reserveItem(itemId: number, userId: string | null): Promise<string> {
    return await this.post(`${itemId}/reserve`, null, {
      params: { userId },
    })
  }

  async unreserveItem(itemId: number): Promise<string> {
    const response = await this.post(`${itemId}/cancelReservation`, null)
    console.log('Response from unreserving item:', response)
    await router.push({ path: '/user/posts' })
    return response
  }
}

export const reservedItemService = new ReservedItemService();
