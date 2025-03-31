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

export interface User {
  email: string;
  password: string;
  name?: string;
}

export interface AuthResponse {
  token: string;
  user: User;
  message?: string;
}


