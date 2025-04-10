export interface Category {
  id: number;
  name: string;
  description?: string;
  slug?: string;
  iconName?: string;
}

export interface Location {
  id: number;
  latitude: string;
  longitude: string;
  address: string;
  city: string;
  areaCode: string;
  country: string;
}

export interface ItemProps {
  id: number;
  name: string;
  briefDescription: string;
  fullDescription: string;
  price: string | number;
  categoryId: number;
  images?: any[];
}

export interface Props {
  errorMessage?: string;
  initialItem: ItemProps;
}
export interface User {
  id: number
  firstname: string
  lastname: string
  username: string
  password: string
  email: string
  role?: Role
  profilePictureUrl?: string
}

export interface ApiResponse {
  data: {
    profileData: string;
    profileDataType?: string;
  };
}

export enum Role {
  USER = "USER",
  ADMIN = "ADMIN"
}

export interface Item {
  id: number;
  name: string;
  briefDescription: string;
  fullDescription: string;
  price: number;
  archived: boolean;
  archivedDate?: string;
  status: string;
  category: Category;
  location: Location;
  seller: User;
  buyer?: User;
  imageUrl?: string;
  actions?: Array<{
    class?: string;
    onClick?: () => void;
    label?: string;
    icon?: string;
  }>;
}

interface FormattedItem {
  id: number;
  title: string;
  price: number;
  status: string;
  actions?: Array<{
    icon: string;
    label: string;
    class: string;
    onClick: () => Promise<void>;
  }>;
  image?: any;
}

export interface FileItem {
  id?: number;
  image: File;
  fileType: string;
  data: any;
}

export interface Image {
  id?: number;
  image: File;
  item: Item;
  primary?: boolean;
}
export interface RecommendedItem {
  id: number;
  userId: number;
  itemId: number;
  recommendationDate: string;
  user: User;
  item: Item;
}

export interface UserSearchHistory {
  id: number;
  userId: number;
  searchQuery: string;
  searchTimestamp: string;
  user: User;
}
export interface AuthResponse {
  message: string;
  user: User | null;
  token: string;
}

export interface Message {
  id: number;
  senderId: number;
  receiverId: number;
  content: string;
  timestamp: string;
  read: boolean;
  isSentByMe?: boolean;
  itemId?: number;
}

export interface Conversation {
  userId: number;
  userName: string;
  messages: Message[];
  unreadCount: number;
  lastMessage?: Message;
  isRemoteUser?: boolean;
  itemId?: number;
  conversationKey?: string;
}

export interface CustomNotification {
  id: number;
  type: 'message' | 'system' | 'sold' | 'reserved' | 'bought' | 'bookmark';
  time: string;
  clickable: boolean;
  unread: boolean;
  data?: {
    name?: string;
    userId?: number;
    conversationId?: number;
    itemId?: number;
    itemName?: string;
  }
}

export interface Bookmark {
    id: number;
    userId: number;
    itemId: number;
    item?: Item;
    createdAt: string;
  }

// Add to types.ts
export interface Rating {
  id?: number;
  score: number;
  comment?: string;
  ratingDate: string;
  buyer: User;
  seller: User;
  item: Item;
}

export interface RatingSummary {
  averageRating: number;
  totalRatings: number;
}

export interface ValidationRule {
  message: string;
  validator: (v: string) => boolean;
}

export interface InputFieldProps {
  modelValue: string;
  fieldId: string;
  placeholder: string;
  isPassword: boolean;
  isValid: boolean;
  validationRules: Record<string, ValidationRule>;
}

