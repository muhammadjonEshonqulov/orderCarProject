<template>
  <div class="space-y-6">
    <!-- Welcome Section -->
    <div class="bg-gradient-to-r from-blue-600 to-blue-700 rounded-lg shadow-lg p-6 text-white">
      <h1 class="text-2xl font-bold mb-2">
        Welcome back, {{ authStore.user?.fullName }}!
      </h1>
      <p class="text-blue-100">
        Here's what's happening with your car orders today.
      </p>
    </div>

    <!-- Stats Grid -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 sm:gap-6">
      <div class="bg-white rounded-lg shadow p-6">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
              <Car class="w-5 h-5 text-blue-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Total Cars</p>
            <p class="text-2xl font-semibold text-gray-900">{{ stats.totalCars }}</p>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-lg shadow p-6">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
              <Package class="w-5 h-5 text-green-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Car Models</p>
            <p class="text-2xl font-semibold text-gray-900">{{ stats.totalModels }}</p>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-lg shadow p-6">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-yellow-100 rounded-lg flex items-center justify-center">
              <ShoppingCart class="w-5 h-5 text-yellow-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Total Orders</p>
            <p class="text-2xl font-semibold text-gray-900">{{ stats.totalOrders }}</p>
          </div>
        </div>
      </div>

      <div class="bg-white rounded-lg shadow p-6">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-purple-100 rounded-lg flex items-center justify-center">
              <Users class="w-5 h-5 text-purple-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Users</p>
            <p class="text-2xl font-semibold text-gray-900">{{ stats.totalUsers }}</p>
          </div>
        </div>
      </div>
    </div>

    <!-- Recent Activity -->
    <div class="grid grid-cols-1 xl:grid-cols-2 gap-4 sm:gap-6">
      <!-- Recent Orders -->
      <Card title="Recent Orders" description="Latest orders in the system">
        <div class="space-y-4">
          <div
            v-for="order in recentOrders"
            :key="order.id"
            class="flex items-center justify-between p-4 bg-gray-50 rounded-lg"
          >
            <div>
              <p class="font-medium text-gray-900">{{ order.orderNumber }}</p>
              <p class="text-sm text-gray-500">{{ order.customerName }}</p>
            </div>
            <div class="text-right">
              <span
                :class="getStatusBadgeClass(order.status)"
                class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
              >
                {{ order.status }}
              </span>
              <p class="text-sm text-gray-500 mt-1">
                {{ formatCurrency(order.totalAmount) }}
              </p>
            </div>
          </div>
          <div v-if="recentOrders.length === 0" class="text-center text-gray-500 py-4">
            No recent orders
          </div>
        </div>
      </Card>

      <!-- Available Cars -->
      <Card title="Available Cars" description="Cars ready for order">
        <div class="space-y-4">
          <div
            v-for="car in availableCars"
            :key="car.id"
            class="flex items-center justify-between p-4 bg-gray-50 rounded-lg"
          >
            <div>
              <p class="font-medium text-gray-900">{{ car.model.name }}</p>
              <p class="text-sm text-gray-500">{{ car.model.brand }} • {{ car.color }}</p>
            </div>
            <div class="text-right">
              <p class="font-medium text-gray-900">{{ formatCurrency(car.model?.price) }}</p>
              <p class="text-sm text-gray-500">{{ car.productionYear }}</p>
            </div>
          </div>
          <div v-if="availableCars.length === 0" class="text-center text-gray-500 py-4">
            No available cars
          </div>
        </div>
      </Card>
    </div>

    <!-- Quick Actions -->
    <Card title="Quick Actions" description="Common tasks">
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <Button
          variant="outline"
          class="h-20 flex-col space-y-2"
          @click="$router.push('/cars')"
        >
          <Car class="h-6 w-6" />
          <span>Manage Cars</span>
        </Button>
        <Button
          variant="outline"
          class="h-20 flex-col space-y-2"
          @click="$router.push('/orders')"
        >
          <ShoppingCart class="h-6 w-6" />
          <span>View Orders</span>
        </Button>
        <Button
          v-if="authStore.isAdmin"
          variant="outline"
          class="h-20 flex-col space-y-2"
          @click="$router.push('/users')"
        >
          <Users class="h-6 w-6" />
          <span>Manage Users</span>
        </Button>
      </div>
    </Card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useToast } from 'vue-toastification';
import { Car, Package, ShoppingCart, Users } from 'lucide-vue-next';
import { useAuthStore } from '@/stores/auth';
import { useCarStore } from '@/stores/cars';
import { useCarModelStore } from '@/stores/carModels';
import { useOrderStore } from '@/stores/orders';
import { useUserStore } from '@/stores/users';
import Card from '@/components/ui/Card.vue';
import Button from '@/components/ui/Button.vue';
import type { Order, Car as CarType, OrderStatus } from '@/types';

const toast = useToast();
const authStore = useAuthStore();
const carStore = useCarStore();
const carModelStore = useCarModelStore();
const orderStore = useOrderStore();
const userStore = useUserStore();

const stats = ref({
  totalCars: 0,
  totalModels: 0,
  totalOrders: 0,
  totalUsers: 0
});

const recentOrders = ref<Order[]>([]);
const availableCars = ref<CarType[]>([]);

const getStatusBadgeClass = (status: OrderStatus): string => {
  const statusClasses = {
    PENDING: 'bg-yellow-100 text-yellow-800',
    CONFIRMED: 'bg-blue-100 text-blue-800',
    IN_PRODUCTION: 'bg-purple-100 text-purple-800',
    READY_FOR_DELIVERY: 'bg-green-100 text-green-800',
    DELIVERED: 'bg-gray-100 text-gray-800',
    CANCELLED: 'bg-red-100 text-red-800'
  };
  return statusClasses[status] || 'bg-gray-100 text-gray-800';
};

const formatCurrency = (amount: number): string => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD'
  }).format(amount);
};

const loadDashboardData = async () => {
  try {
    // Load all data in parallel
    await Promise.all([
      carStore.fetchCars(),
      carModelStore.fetchCarModels(),
      orderStore.fetchOrders(),
      authStore.isAdmin ? userStore.fetchUsers() : Promise.resolve()
    ]);

    stats.value = {
      totalCars: carStore.cars.length,
      totalModels: carModelStore.carModels.length,
      totalOrders: orderStore.orders.length,
      totalUsers: authStore.isAdmin ? userStore.users.length : 0
    };

    // Get recent orders (last 5)
    recentOrders.value = orderStore.orders
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 5);

    // Get available cars
    availableCars.value = carStore.cars.filter(car => car.status === 'AVAILABLE').slice(0, 5);

  } catch (error) {
    toast.error('Failed to load dashboard data');
    console.error('Dashboard data loading error:', error);
  }
};

onMounted(() => {
  loadDashboardData();
});
</script>
