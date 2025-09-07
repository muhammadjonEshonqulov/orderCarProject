<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div>
        <h1 class="text-xl sm:text-2xl font-bold text-gray-900">Orders Management</h1>
        <p class="text-gray-600">Manage customer orders</p>
      </div>
      <div class="flex flex-wrap gap-2 w-full sm:w-auto">
        <Button @click="openCreateModal" icon="Plus" class="flex-1 sm:flex-none">
          <span class="hidden sm:inline">Create New Order</span>
          <span class="sm:hidden">New Order</span>
        </Button>
        <Button
            variant="outline"
            @click="refreshData"
            icon="RefreshCw"
            :loading="orderStore.isLoading"
            class="flex-1 sm:flex-none"
        >
          Refresh
        </Button>
        <Button
            variant="outline"
            @click="exportData"
            icon="Download"
            class="flex-1 sm:flex-none"
        >
          Export
        </Button>
      </div>
    </div>

    <!-- Stats Cards -->
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-4">
      <Card title="Total Orders">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
              <ShoppingCart class="w-5 h-5 text-blue-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Total Orders</p>
            <p class="text-2xl font-semibold text-gray-900">{{ orderStore.orders.length }}</p>
          </div>
        </div>
      </Card>

      <Card title="Pending Orders">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-yellow-100 rounded-lg flex items-center justify-center">
              <Clock class="w-5 h-5 text-yellow-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Pending</p>
            <p class="text-2xl font-semibold text-gray-900">{{ pendingCount }}</p>
          </div>
        </div>
      </Card>

      <Card title="In Production Orders">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-purple-100 rounded-lg flex items-center justify-center">
              <Cog class="w-5 h-5 text-purple-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">In Production</p>
            <p class="text-2xl font-semibold text-gray-900">{{ inProductionCount }}</p>
          </div>
        </div>
      </Card>

      <Card title="Delivered Orders">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
              <CheckCircle class="w-5 h-5 text-green-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Delivered</p>
            <p class="text-2xl font-semibold text-gray-900">{{ deliveredCount }}</p>
          </div>
        </div>
      </Card>

      <Card title="Cancelled Orders">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-red-100 rounded-lg flex items-center justify-center">
              <XCircle class="w-5 h-5 text-red-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Cancelled</p>
            <p class="text-2xl font-semibold text-gray-900">{{ cancelledCount }}</p>
          </div>
        </div>
      </Card>
    </div>

    <!-- Filters -->
    <Card title="Filters">
      <div class="grid grid-cols-1 md:grid-cols-4 gap-4">
        <Select
            v-model="filters.status"
            label="Status"
            placeholder="All Statuses"
            :options="statusOptions"
            @change="applyFilters"
        />
        <Select
            v-model="filters.modelId"
            label="Model"
            placeholder="All Models"
            :options="modelOptions"
            @change="applyFilters"
        />
        <Input
            v-model="filters.startDate"
            type="date"
            label="Start Date"
            placeholder="Select date"
            @change="applyFilters"
        />
        <div class="flex items-end">
          <Button variant="outline" @click="clearFilters" class="w-full">
            Clear Filters
          </Button>
        </div>
      </div>
    </Card>

    <!-- Data Table -->
    <DataTable
        title="Orders"
        :columns="columns"
        :data="filteredOrders"
        :actions="tableActions"
        :loading="orderStore.isLoading"
        @action-click="handleAction"
    >
      <template #cell-status="{ value }">
        <span
            :class="getStatusBadgeClass(value)"
            class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
        >
          {{ value.replace('_', ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase()) }}
        </span>
      </template>

      <template #cell-totalAmount="{ value }">
        {{ formatCurrency(value) }}
      </template>

      <template #cell-orderDate="{ value }">
        {{ formatDate(value) }}
      </template>

      <template #cell-car="{ value }">
        {{ value?.model?.name || 'Unknown Model' }} ({{ value?.model?.brand || 'Unknown Brand' }})
      </template>
    </DataTable>

    <!-- Status Update Modal -->
    <div
        v-if="showStatusModal"
        class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50"
        @click="closeStatusModal"
    >
      <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white" @click.stop>
        <div class="mt-3">
          <h3 class="text-lg font-medium text-gray-900 mb-4">
            Update Order Status
          </h3>

          <form @submit.prevent="handleStatusUpdate" class="space-y-4">
            <Select
                v-model="statusForm.status"
                label="Status"
                :options="statusOptions"
                required
            />

            <div class="flex justify-end space-x-3 pt-4">
              <Button type="button" variant="outline" @click="closeStatusModal">
                Cancel
              </Button>
              <Button type="submit" :loading="isSubmitting">
                Update Status
              </Button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Create Order Modal -->
    <CreateOrderModal
        :is-open="showCreateModal"
        @close="closeCreateModal"
        @success="handleCreateSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import {ref, computed, onMounted, reactive} from 'vue';
import {useToast} from 'vue-toastification';
import {Trash2, Settings, ShoppingCart, Clock, Cog, CheckCircle, XCircle, Plus, RefreshCw, Download} from 'lucide-vue-next';
import {useAuthStore} from '@/stores/auth';
import {useOrderStore} from '@/stores/orders';
import {useCarStore} from '@/stores/cars';
import {useCarModelStore} from '@/stores/carModels';
import Card from '@/components/ui/Card.vue';
import Button from '@/components/ui/Button.vue';
import Input from '@/components/ui/Input.vue';
import Select from '@/components/ui/Select.vue';
import DataTable from '@/components/ui/DataTable.vue';
import CreateOrderModal from '@/components/modals/CreateOrderModal.vue';
import type {Order} from '@/types';
import {OrderStatus, CarColor} from '@/types';

const toast = useToast();
const authStore = useAuthStore();
const orderStore = useOrderStore();
const carStore = useCarStore();
const carModelStore = useCarModelStore();

const showCreateModal = ref(false);
const showStatusModal = ref(false);
const selectedOrder = ref<Order | null>(null);
const isSubmitting = ref(false);

const filters = reactive({
  status: '',
  modelId: '',
  startDate: ''
});

const statusForm = reactive({
  status: 'PENDING' as OrderStatus
});

const columns = [
  {key: 'id', label: 'ID', width: '16'},
  {key: 'orderNumber', label: 'Order #', sortable: true},
  {key: 'customerName', label: 'Customer', sortable: true},
  {key: 'car', label: 'Car', sortable: true},
  {key: 'totalAmount', label: 'Amount', sortable: true},
  {key: 'status', label: 'Status', sortable: true},
  {key: 'orderDate', label: 'Order Date', sortable: true}
];

const tableActions = computed(() => {
  const actions = [];

  if (authStore.isOperator) {
    actions.push({key: 'status', icon: Settings, classes: 'text-green-600 hover:text-green-800'});
  }

  if (authStore.isManager) {
    actions.push({key: 'delete', icon: Trash2, classes: 'text-red-600 hover:text-red-800'});
  }

  return actions;
});

const statusOptions = Object.values(OrderStatus).map(status => ({
  value: status,
  label: status.replace('_', ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase())
}));
const colorOptions = Object.values(CarColor).map(color => ({
  value: color,
  label: color.charAt(0) + color.slice(1).toLowerCase()
}));
const modelOptions = computed(() => {
  return carModelStore.carModels.map(model => ({
    value: model.id,
    label: `${model.name} (${model.brand})`
  }));
});
computed(() => {
  return carStore.cars
      .filter(car => car && car.status === 'AVAILABLE')
      .map(car => ({
        value: car.id,
        label: `${car.model?.name || 'Unknown Model'} (${car.model?.brand || 'Unknown Brand'}) - ${car.color || 'Unknown Color'} - ${formatCurrency(car.price || 0)}`
      }));
});
const filteredOrders = computed(() => {
  let orders = orderStore.orders;

  if (filters.status) {
    orders = orders.filter(order => order && order.status === filters.status);
  }

  if (filters.modelId) {
    orders = orders.filter(order => order && order.car && order.car.model && order.car.model.id === Number(filters.modelId));
  }

  if (filters.startDate) {
    const startDate = new Date(filters.startDate);
    orders = orders.filter(order => order && order.orderDate && new Date(order.orderDate) >= startDate);
  }

  return orders;
});

// Stats computed properties
const pendingCount = computed(() =>
    orderStore.orders.filter(order => order && order.status === 'PENDING').length
);

const inProductionCount = computed(() =>
    orderStore.orders.filter(order => order && order.status === 'IN_PRODUCTION').length
);

const deliveredCount = computed(() =>
    orderStore.orders.filter(order => order && order.status === 'DELIVERED').length
);

const cancelledCount = computed(() =>
    orderStore.orders.filter(order => order && order.status === 'CANCELLED').length
);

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

const formatDate = (dateString: string): string => {
  return new Date(dateString).toLocaleDateString();
};

const openCreateModal = () => {
  showCreateModal.value = true;
};

const closeCreateModal = () => {
  showCreateModal.value = false;
};

const handleCreateSuccess = () => {
  showCreateModal.value = false;
  refreshData();
};

const openStatusModal = (order: Order) => {
  selectedOrder.value = order;
  statusForm.status = order.status;
  showStatusModal.value = true;
};

const closeStatusModal = () => {
  showStatusModal.value = false;
  selectedOrder.value = null;
};

const handleStatusUpdate = async () => {
  if (!selectedOrder.value) return;

  isSubmitting.value = true;

  try {
    await orderStore.updateOrderStatus(selectedOrder.value.id, statusForm.status);
    toast.success('Order status updated successfully');
    closeStatusModal();
  } catch (error) {
    toast.error('Failed to update order status');
  } finally {
    isSubmitting.value = false;
  }
};

const handleAction = async (action: string, order: Order) => {
  switch (action) {
    case 'status':
      openStatusModal(order);
      break;
    case 'delete':
      if (confirm('Are you sure you want to delete this order?')) {
        try {
          await orderStore.deleteOrder(order.id);
          toast.success('Order deleted successfully');
        } catch (error) {
          toast.error('Failed to delete order');
        }
      }
      break;
  }
};

const applyFilters = () => {
  // Filters are applied reactively through computed property
};

const clearFilters = () => {
  filters.status = '';
  filters.modelId = '';
  filters.startDate = '';
};

const refreshData = async () => {
  try {
    await Promise.all([
      orderStore.fetchOrders(),
      carStore.fetchCars(),
      carModelStore.fetchCarModels()
    ]);
    toast.success('Data refreshed successfully');
  } catch (error) {
    toast.error('Failed to refresh data');
  }
};

const exportData = () => {
  // Create CSV content
  const headers = ['Order #', 'Customer', 'Car', 'Amount', 'Status', 'Order Date', 'Delivery Date'];
  const csvContent = [
    headers.join(','),
    ...filteredOrders.value.map(order => [
      order.orderNumber,
      order.customerName,
      `${order.car?.model?.name || 'Unknown Model'} (${order.car?.model?.brand || 'Unknown Brand'})`,
      order.totalAmount,
      order.status,
      new Date(order.orderDate).toLocaleDateString(),
      order.deliveryDate ? new Date(order.deliveryDate).toLocaleDateString() : ''
    ].join(','))
  ].join('\n');

  // Download CSV
  const blob = new Blob([csvContent], {type: 'text/csv'});
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `orders-${new Date().toISOString().split('T')[0]}.csv`;
  link.click();
  window.URL.revokeObjectURL(url);

  toast.success('Orders data exported successfully');
};

onMounted(async () => {
  try {
    await Promise.all([
      orderStore.fetchOrders(),
      carStore.fetchCars(),
      carModelStore.fetchCarModels()
    ]);
  } catch (error) {
    toast.error('Failed to load data');
  }
});
</script>
