// Common types
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  timestamp: string;
}

export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
}

// Auth types
export interface LoginRequest {
  username: string;
  password: string;
}

export interface AuthResponse {
  token: string;
  id: number;
  username: string;
  fullName: string;
  email: string;
  role: string;
}

export interface User {
  id: number;
  username: string;
  fullName: string;
  email: string;
  role: UserRole;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export enum UserRole {
  ADMIN = 'ADMIN',
  MANAGER = 'MANAGER',
  OPERATOR = 'OPERATOR',
  USER = 'USER'
}

// Car Model types
export interface CarModel {
  id: number;
  name: string;
  brand: string;
  description?: string;
  price: number;
  category: CarCategory;
  active: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface CreateCarModelRequest {
  name: string;
  description?: string;
  brand: string;
  category: CarCategory;
  price: number;
}

export enum CarCategory {
  SEDAN = 'SEDAN',
  SUV = 'SUV',
  HATCHBACK = 'HATCHBACK',
  COUPE = 'COUPE',
  CONVERTIBLE = 'CONVERTIBLE',
  WAGON = 'WAGON',
  PICKUP = 'PICKUP',
  VAN = 'VAN'
}

// Car types
export interface Car {
  id: number;
  model: CarModel;
  color: CarColor;
  productionYear: number;
  price: number;
  status: CarStatus;
  vin: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateCarRequest {
  modelId: number;
  color: CarColor;
  productionYear: number;
  price: number;
  vin: string;
}

export enum CarColor {
  WHITE = 'WHITE',
  BLACK = 'BLACK',
  SILVER = 'SILVER',
  GRAY = 'GRAY',
  RED = 'RED',
  BLUE = 'BLUE',
  GREEN = 'GREEN',
  YELLOW = 'YELLOW',
  ORANGE = 'ORANGE',
  BROWN = 'BROWN',
  PURPLE = 'PURPLE',
  PINK = 'PINK'
}

export enum CarStatus {
  AVAILABLE = 'AVAILABLE',
  RESERVED = 'RESERVED',
  SOLD = 'SOLD',
  MAINTENANCE = 'MAINTENANCE'
}

// Order types
export interface Order {
  id: number;
  orderNumber: string;
  customerName: string;
  customerEmail: string;
  customerPhone: string;
  car: Car;
  status: OrderStatus;
  totalAmount: number;
  orderDate: string;
  deliveryDate?: string;
  notes?: string;
  createdAt: string;
  updatedAt: string;
}

export interface CreateOrderRequest {
    carModelId: number | null;
    customerName: string;
    customerPhone: string;
    customerEmail?: string;
    quantity: number | null;
    color: CarColor | null;
    deliveryDate?: string;
    notes?: string;
}

export interface CreateOrderRequestBackend {
    carModelId: number;
    customerName: string;
    customerPhone: string;
    customerEmail?: string;
    quantity: number;
    color: CarColor;
    deliveryDate?: string;
    notes?: string;
}

export enum OrderStatus {
  PENDING = 'PENDING',
  CONFIRMED = 'CONFIRMED',
  IN_PRODUCTION = 'IN_PRODUCTION',
  READY_FOR_DELIVERY = 'READY_FOR_DELIVERY',
  DELIVERED = 'DELIVERED',
  CANCELLED = 'CANCELLED'
}

// User Management types
export interface CreateUserRequest {
  username: string;
  password: string;
  fullName: string;
  email: string;
  phone?: string;
  role: UserRole;
}

// Search and filter types
export interface CarSearchFilters {
  modelId?: number;
  color?: CarColor;
  status?: CarStatus;
  productionYear?: number;
}

export interface CarModelSearchFilters {
  category?: CarCategory;
  active?: boolean;
}

export interface OrderSearchFilters {
  status?: OrderStatus;
  modelId?: number;
  startDate?: string;
  endDate?: string;
}

// Table and pagination types
export interface TableColumn {
  key: string;
  label: string;
  sortable?: boolean;
  width?: string;
}

export interface SortConfig {
  field: string;
  direction: 'asc' | 'desc';
}

export interface PaginationConfig {
  page: number;
  size: number;
  total: number;
}
