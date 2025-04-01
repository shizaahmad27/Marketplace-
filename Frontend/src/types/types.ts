export interface Category {
  id: number
  name: string
  slug: string
}

export interface Item {
  id: number;
  name: string;
  briefDescription: string;
  fullDescription: string;
  price: number;
  archived: boolean;
  archivedDate: Date | null;
  status: Status;
}

export enum Status {
  AVAILABLE = "AVAILABLE",
  RESERVED = "RESERVED",
  SOLD = "SOLD"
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


