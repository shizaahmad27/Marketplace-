export interface Category {
  id: number
  name: string
  slug: string
}

export interface Item{
  id?: number
  title: string
  description: string
  price: number
  categoryId: number
  imageUrl?: string
  long: number
  lat: number
}

