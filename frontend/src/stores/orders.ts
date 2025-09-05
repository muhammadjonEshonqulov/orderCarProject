import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { Order, CreateOrderRequest, OrderSearchFilters } from '@/types';
import { OrderStatus } from '@/types';
import { apiService } from '@/services/api';

export const useOrderStore = defineStore('orders', () => {
  const orders = ref<Order[]>([]);
  const isLoading = ref(false);
  const error = ref<string | null>(null);

  const fetchOrders = async () => {
    isLoading.value = true;
    error.value = null;
    try {
      orders.value = await apiService.getOrders();
    } catch (err) {
      error.value = 'Failed to fetch orders';
      throw err;
    } finally {
      isLoading.value = false;
    }
  };

  const fetchOrderById = async (id: number): Promise<Order> => {
    isLoading.value = true;
    try {
      return await apiService.getOrderById(id);
    } finally {
      isLoading.value = false;
    }
  };

  const fetchOrderByOrderNumber = async (orderNumber: string): Promise<Order> => {
    isLoading.value = true;
    try {
      return await apiService.getOrderByOrderNumber(orderNumber);
    } finally {
      isLoading.value = false;
    }
  };

  const createOrder = async (orderData: CreateOrderRequest): Promise<Order> => {
    isLoading.value = true;
    try {
      const newOrder = await apiService.createOrder(orderData);
      orders.value.push(newOrder);
      return newOrder;
    } finally {
      isLoading.value = false;
    }
  };

  const updateOrderStatus = async (id: number, status: OrderStatus): Promise<Order> => {
    isLoading.value = true;
    try {
      const updatedOrder = await apiService.updateOrderStatus(id, status);
      const index = orders.value.findIndex(order => order.id === id);
      if (index !== -1) {
        orders.value[index] = updatedOrder;
      }
      return updatedOrder;
    } finally {
      isLoading.value = false;
    }
  };

  const deleteOrder = async (id: number): Promise<void> => {
    isLoading.value = true;
    try {
      await apiService.deleteOrder(id);
      orders.value = orders.value.filter(order => order.id !== id);
    } finally {
      isLoading.value = false;
    }
  };

  const getOrdersByStatus = async (status: OrderStatus): Promise<Order[]> => {
    isLoading.value = true;
    try {
      return await apiService.getOrdersByStatus(status);
    } finally {
      isLoading.value = false;
    }
  };

  const searchOrders = async (filters: OrderSearchFilters): Promise<Order[]> => {
    isLoading.value = true;
    try {
      return await apiService.searchOrders(filters);
    } finally {
      isLoading.value = false;
    }
  };

  return {
    orders,
    isLoading,
    error,
    fetchOrders,
    fetchOrderById,
    fetchOrderByOrderNumber,
    createOrder,
    updateOrderStatus,
    deleteOrder,
    getOrdersByStatus,
    searchOrders
  };
});
