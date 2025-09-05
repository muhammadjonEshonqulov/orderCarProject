import axios, {AxiosInstance, AxiosResponse} from 'axios';
import {useToast} from 'vue-toastification';
import type {
    ApiResponse,
    PaginatedResponse,
    LoginRequest,
    AuthResponse,
    User,
    CreateUserRequest,
    Car,
    CreateCarRequest,
    CarModel,
    CreateCarModelRequest,
    Order,
    CreateOrderRequest,
    CreateOrderRequestBackend,
    CarSearchFilters,
    CarModelSearchFilters,
    OrderSearchFilters,
    CarStatus,
    OrderStatus
} from '@/types';
import {UserRole} from '@/types';

class ApiService {
    private api: AxiosInstance;
    private toast = useToast();

    constructor() {
        this.api = axios.create({
            baseURL: '/api',
            timeout: 10000,
            headers: {
                'Content-Type': 'application/json',
            },
        });

        this.setupInterceptors();
    }

    private setupInterceptors() {
        // Request interceptor to add auth token
        this.api.interceptors.request.use(
            (config) => {
                const token = localStorage.getItem('auth_token');
                if (token) {
                    config.headers.Authorization = `Bearer ${token}`;
                }
                return config;
            },
            (error) => {
                return Promise.reject(error);
            }
        );

        // Response interceptor for error handling
        this.api.interceptors.response.use(
            (response: AxiosResponse) => {
                return response;
            },
            (error) => {
                if (error.response?.status === 401) {
                    localStorage.removeItem('auth_token');
                    localStorage.removeItem('user');
                    window.location.href = '/login';
                }

                const message = error.response?.data?.message || 'An error occurred';
                this.toast.error(message);

                return Promise.reject(error);
            }
        );
    }

    // Auth API
    async login(credentials: LoginRequest): Promise<AuthResponse> {
        const response = await this.api.post<ApiResponse<AuthResponse>>('/auth/login', credentials);
        return response.data.data;
    }

    // User API
    async getUsers(): Promise<User[]> {
        const response = await this.api.get<ApiResponse<User[]>>('/users');
        return response.data.data;
    }

    async getUsersPaginated(page: number = 0, size: number = 10): Promise<PaginatedResponse<User>> {
        const response = await this.api.get<ApiResponse<PaginatedResponse<User>>>(`/users/page?page=${page}&size=${size}`);
        return response.data.data;
    }

    async getUserById(id: number): Promise<User> {
        const response = await this.api.get<ApiResponse<User>>(`/users/${id}`);
        return response.data.data;
    }

    async createUser(userData: CreateUserRequest): Promise<User> {
        const response = await this.api.post<ApiResponse<User>>('/users', userData);
        return response.data.data;
    }

    async updateUser(id: number, userData: CreateUserRequest): Promise<User> {
        const response = await this.api.put<ApiResponse<User>>(`/users/${id}`, userData);
        return response.data.data;
    }

    async deleteUser(id: number): Promise<void> {
        await this.api.delete<ApiResponse<void>>(`/users/${id}`);
    }

    async toggleUserStatus(id: number): Promise<User> {
        const response = await this.api.patch<ApiResponse<User>>(`/users/${id}/toggle-status`);
        return response.data.data;
    }

    async getUsersByRole(role: UserRole): Promise<User[]> {
        const response = await this.api.get<ApiResponse<User[]>>(`/users/by-role/${role}`);
        return response.data.data;
    }

    // Car Model API
    async getCarModels(): Promise<CarModel[]> {
        const response = await this.api.get<ApiResponse<CarModel[]>>('/car-models');
        return response.data.data;
    }

    async getCarModelsPaginated(page: number = 0, size: number = 10): Promise<PaginatedResponse<CarModel>> {
        const response = await this.api.get<ApiResponse<PaginatedResponse<CarModel>>>(`/car-models/page?page=${page}&size=${size}`);
        return response.data.data;
    }

    async getCarModelById(id: number): Promise<CarModel> {
        const response = await this.api.get<ApiResponse<CarModel>>(`/car-models/${id}`);
        return response.data.data;
    }

    async createCarModel(modelData: CreateCarModelRequest): Promise<CarModel> {
        const response = await this.api.post<ApiResponse<CarModel>>('/car-models', modelData);
        return response.data.data;
    }

    async updateCarModel(id: number, modelData: CreateCarModelRequest): Promise<CarModel> {
        const response = await this.api.put<ApiResponse<CarModel>>(`/car-models/${id}`, modelData);
        return response.data.data;
    }

    async deleteCarModel(id: number): Promise<void> {
        await this.api.delete<ApiResponse<void>>(`/car-models/${id}`);
    }

    async toggleCarModelStatus(id: number): Promise<CarModel> {
        const response = await this.api.patch<ApiResponse<CarModel>>(`/car-models/${id}/toggle-status`);
        return response.data.data;
    }

    async getCarModelsByCategory(category: string): Promise<CarModel[]> {
        const response = await this.api.get<ApiResponse<CarModel[]>>(`/car-models/category/${category}`);
        return response.data.data;
    }

    async getActiveCarModels(): Promise<CarModel[]> {
        const response = await this.api.get<ApiResponse<CarModel[]>>('/car-models/active');
        return response.data.data;
    }

    async searchCarModels(filters: CarModelSearchFilters): Promise<CarModel[]> {
        const params = new URLSearchParams();
        if (filters.category) params.append('category', filters.category);
        if (filters.active !== undefined) params.append('active', filters.active.toString());

        const response = await this.api.get<ApiResponse<CarModel[]>>(`/car-models/search?${params}`);
        return response.data.data;
    }

    // Car API
    async getCars(): Promise<Car[]> {
        const response = await this.api.get<ApiResponse<Car[]>>('/cars');
        return response.data.data;
    }

    async getCarsPaginated(page: number = 0, size: number = 10): Promise<PaginatedResponse<Car>> {
        const response = await this.api.get<ApiResponse<PaginatedResponse<Car>>>(`/cars/page?page=${page}&size=${size}`);
        return response.data.data;
    }

    async getCarById(id: number): Promise<Car> {
        const response = await this.api.get<ApiResponse<Car>>(`/cars/${id}`);
        return response.data.data;
    }

    async createCar(carData: CreateCarRequest): Promise<Car> {
        const response = await this.api.post<ApiResponse<Car>>('/cars', carData);
        return response.data.data;
    }

    async updateCar(id: number, carData: CreateCarRequest): Promise<Car> {
        const response = await this.api.put<ApiResponse<Car>>(`/cars/${id}`, carData);
        return response.data.data;
    }

    async deleteCar(id: number): Promise<void> {
        await this.api.delete<ApiResponse<void>>(`/cars/${id}`);
    }

    async updateCarStatus(id: number, status: CarStatus): Promise<Car> {
        const response = await this.api.patch<ApiResponse<Car>>(`/cars/${id}/status?status=${status}`);
        return response.data.data;
    }

    async searchCars(filters: CarSearchFilters): Promise<Car[]> {
        const params = new URLSearchParams();
        if (filters.modelId) params.append('modelId', filters.modelId.toString());
        if (filters.color) params.append('color', filters.color);
        if (filters.status) params.append('status', filters.status);
        if (filters.productionYear) params.append('productionYear', filters.productionYear.toString());

        const response = await this.api.get<ApiResponse<Car[]>>(`/cars/search?${params}`);
        return response.data.data;
    }

    async getAvailableCars(): Promise<Car[]> {
        const response = await this.api.get<ApiResponse<Car[]>>('/cars/available');
        return response.data.data;
    }

    async getCarsByModel(modelId: number): Promise<Car[]> {
        const response = await this.api.get<ApiResponse<Car[]>>(`/cars/model/${modelId}`);
        return response.data.data;
    }

    // Order API
    async getOrders(): Promise<Order[]> {
        const response = await this.api.get<ApiResponse<Order[]>>('/orders');
        return response.data.data;
    }

    async getOrdersPaginated(page: number = 0, size: number = 10): Promise<PaginatedResponse<Order>> {
        const response = await this.api.get<ApiResponse<PaginatedResponse<Order>>>(`/orders/page?page=${page}&size=${size}`);
        return response.data.data;
    }

    async getOrderById(id: number): Promise<Order> {
        const response = await this.api.get<ApiResponse<Order>>(`/orders/${id}`);
        return response.data.data;
    }

    async getOrderByOrderNumber(orderNumber: string): Promise<Order> {
        const response = await this.api.get<ApiResponse<Order>>(`/orders/number/${orderNumber}`);
        return response.data.data;
    }

    async createOrder(orderData: CreateOrderRequest): Promise<Order> {
        // Convert frontend CreateOrderRequest to backend CreateOrderRequestBackend
        const backendData: CreateOrderRequestBackend = {
            carModelId: orderData.carModelId!,
            customerName: orderData.customerName,
            customerPhone: orderData.customerPhone,
            customerEmail: orderData.customerEmail,
            quantity: orderData.quantity!,
            color: orderData.color!,
            deliveryDate: orderData.deliveryDate,
            notes: orderData.notes
        };
        
        const response = await this.api.post<ApiResponse<Order>>('/orders', backendData);
        return response.data.data;
    }

    async updateOrderStatus(id: number, status: OrderStatus): Promise<Order> {
        const response = await this.api.patch<ApiResponse<Order>>(`/orders/${id}/status?status=${status}`);
        return response.data.data;
    }

    async deleteOrder(id: number): Promise<void> {
        await this.api.delete<ApiResponse<void>>(`/orders/${id}`);
    }

    async getOrdersByStatus(status: OrderStatus): Promise<Order[]> {
        const response = await this.api.get<ApiResponse<Order[]>>(`/orders/status/${status}`);
        return response.data.data;
    }

    async searchOrders(filters: OrderSearchFilters): Promise<Order[]> {
        const params = new URLSearchParams();
        if (filters.status) params.append('status', filters.status);
        if (filters.modelId) params.append('modelId', filters.modelId.toString());
        if (filters.startDate) params.append('startDate', filters.startDate);
        if (filters.endDate) params.append('endDate', filters.endDate);

        const response = await this.api.get<ApiResponse<Order[]>>(`/orders/search?${params}`);
        return response.data.data;
    }
}

export const apiService = new ApiService();
