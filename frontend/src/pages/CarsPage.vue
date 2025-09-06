<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div>
        <h1 class="text-xl sm:text-2xl font-bold text-gray-900">Cars Management</h1>
        <p class="text-gray-600">Manage your car inventory</p>
      </div>
      <div class="flex flex-wrap gap-2 w-full sm:w-auto">
        <Button
          v-if="authStore.isManager"
          @click="openCreateModal"
          icon="Plus"
          class="flex-1 sm:flex-none"
        >
          <span class="hidden sm:inline">Add New Car</span>
          <span class="sm:hidden">Add Car</span>
        </Button>
        <Button
          variant="outline"
          @click="refreshData"
          icon="RefreshCw"
          :loading="carStore.isLoading"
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
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
      <Card title="Total Cars">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
              <CarIcon class="w-5 h-5 text-blue-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Total Cars</p>
            <p class="text-2xl font-semibold text-gray-900">{{ (carStore.cars || []).length }}</p>
          </div>
        </div>
      </Card>

      <Card title="Available Cars">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
              <CheckCircle class="w-5 h-5 text-green-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Available</p>
            <p class="text-2xl font-semibold text-gray-900">{{ availableCount }}</p>
          </div>
        </div>
      </Card>

      <Card title="Reserved Cars">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-yellow-100 rounded-lg flex items-center justify-center">
              <Clock class="w-5 h-5 text-yellow-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Reserved</p>
            <p class="text-2xl font-semibold text-gray-900">{{ reservedCount }}</p>
          </div>
        </div>
      </Card>

      <Card title="Maintenance Cars">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-red-100 rounded-lg flex items-center justify-center">
              <Wrench class="w-5 h-5 text-red-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Maintenance</p>
            <p class="text-2xl font-semibold text-gray-900">{{ maintenanceCount }}</p>
          </div>
        </div>
      </Card>
    </div>

    <!-- Filters -->
    <Card title="Filters">
      <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <Select
          v-model="filters.modelId"
          label="Model"
          placeholder="All Models"
          :options="modelOptions"
          @change="applyFilters"
        />
        <Select
          v-model="filters.color"
          label="Color"
          placeholder="All Colors"
          :options="colorOptions"
          @change="applyFilters"
        />
        <Select
          v-model="filters.status"
          label="Status"
          placeholder="All Statuses"
          :options="statusOptions"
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
      title="Cars"
      :columns="columns"
      :data="filteredCars"
      :actions="tableActions"
      :loading="carStore.isLoading"
      @action-click="handleAction"
    >
      <template #cell-status="{ value }">
        <span
          :class="getStatusBadgeClass(value)"
          class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
        >
          {{ value }}
        </span>
      </template>

<!--      <template #cell-price="{ value }">-->
<!--        {{ formatCurrency(value) }}-->
<!--      </template>-->

      <template #cell-price="{ value }">
        {{ formatCurrency(value?.price ?? value?.model?.price ?? 0) }}
      </template>

      <template #cell-model="{ value }">
        {{ value?.name ?? 'N/A' }} ({{ value?.brand ?? 'N/A' }})
      </template>

      <template #cell-color="{ value }">
        {{ value || 'N/A' }}
      </template>

      <template #cell-productionYear="{ value }">
        {{ value || 'N/A' }}
      </template>

      <template #cell-vin="{ value }">
        {{ value || 'N/A' }}
      </template>
    </DataTable>

    <!-- Create/Edit Modal -->
    <div
      v-if="showModal"
      class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50"
      @click="closeModal"
    >
      <div class="relative top-4 sm:top-20 mx-auto p-4 sm:p-5 border w-full max-w-sm sm:w-96 shadow-lg rounded-md bg-white m-4" @click.stop>
        <div class="mt-3">
          <h3 class="text-lg font-medium text-gray-900 mb-4">
            {{ editingCar ? 'Edit Car' : 'Add New Car' }}
          </h3>

          <form @submit.prevent="handleSubmit" class="space-y-4">
            <Select
              v-model="form.modelId"
              label="Model"
              :options="modelOptions"
              required
              :error="errors.modelId"
            />

            <Select
              v-model="form.color"
              label="Color"
              :options="colorOptions"
              required
              :error="errors.color"
            />

            <Input
              v-model="form.productionYear"
              type="number"
              label="Production Year"
              placeholder="2024"
              required
              :error="errors.productionYear"
            />

            <Input
              v-model="form.price"
              type="number"
              label="Price"
              placeholder="50000"
              required
              :error="errors.price"
            />

            <Input
              v-model="form.vin"
              label="VIN"
              placeholder="Enter VIN number"
              required
              :error="errors.vin"
            />

            <div class="flex justify-end space-x-3 pt-4">
              <Button type="button" variant="outline" @click="closeModal">
                Cancel
              </Button>
              <Button type="submit" :loading="isSubmitting">
                {{ editingCar ? 'Update' : 'Create' }}
              </Button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Status Update Modal -->
    <div
      v-if="showStatusModal"
      class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50"
      @click="closeStatusModal"
    >
      <div class="relative top-4 sm:top-20 mx-auto p-4 sm:p-5 border w-full max-w-sm sm:w-96 shadow-lg rounded-md bg-white m-4" @click.stop>
        <div class="mt-3">
          <h3 class="text-lg font-medium text-gray-900 mb-4">
            Update Car Status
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

    <!-- Create Car Modal -->
    <CreateCarModal
      :is-open="showCreateModal"
      @close="closeCreateModal"
      @success="handleCreateSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue';
import { useToast } from 'vue-toastification';
import { Edit, Trash2, Settings, Car as CarIcon, CheckCircle, Clock, Wrench } from 'lucide-vue-next';
import { useAuthStore } from '@/stores/auth';
import { useCarStore } from '@/stores/cars';
import { useCarModelStore } from '@/stores/carModels';
import Card from '@/components/ui/Card.vue';
import Button from '@/components/ui/Button.vue';
import Input from '@/components/ui/Input.vue';
import Select from '@/components/ui/Select.vue';
import DataTable from '@/components/ui/DataTable.vue';
import CreateCarModal from '@/components/modals/CreateCarModal.vue';
import type { Car, CreateCarRequest } from '@/types';
import { CarColor, CarStatus } from '@/types';

const toast = useToast();
const authStore = useAuthStore();
const carStore = useCarStore();
const carModelStore = useCarModelStore();

const showModal = ref(false);
const showCreateModal = ref(false);
const showStatusModal = ref(false);
const editingCar = ref<Car | null>(null);
const selectedCar = ref<Car | null>(null);
const isSubmitting = ref(false);

const filters = reactive({
  modelId: '',
  color: '',
  status: ''
});

const form = reactive<CreateCarRequest>({
  modelId: 0,
  color: 'WHITE' as CarColor,
  productionYear: new Date().getFullYear(),
  price: 0,
  vin: ''
});

const statusForm = reactive({
  status: 'AVAILABLE' as CarStatus
});

const errors = reactive({
  modelId: '',
  color: '',
  productionYear: '',
  price: '',
  vin: ''
});

const columns = [
  { key: 'id', label: 'ID', width: '16' },
  { key: 'model', label: 'Model', sortable: true },
  { key: 'color', label: 'Color', sortable: true },
  { key: 'productionYear', label: 'Year', sortable: true },
  { key: 'price', label: 'Price', sortable: true },
  { key: 'status', label: 'Status', sortable: true },
  { key: 'vin', label: 'VIN' }
];

const tableActions = computed(() => {
  const actions = [];

  if (authStore.isManager) {
    actions.push(
      { key: 'edit', icon: Edit, classes: 'text-blue-600 hover:text-blue-800' },
      { key: 'status', icon: Settings, classes: 'text-green-600 hover:text-green-800' }
    );
  }

  if (authStore.isAdmin) {
    actions.push({ key: 'delete', icon: Trash2, classes: 'text-red-600 hover:text-red-800' });
  }

  return actions;
});

const modelOptions = computed(() => {
  return carModelStore.carModels.map(model => ({
    value: model.id,
    label: `${model.name} (${model.brand})`
  }));
});

const colorOptions = Object.values(CarColor).map(color => ({
  value: color,
  label: color.charAt(0) + color.slice(1).toLowerCase()
}));

const statusOptions = Object.values(CarStatus).map(status => ({
  value: status,
  label: status.replace('_', ' ').toLowerCase().replace(/\b\w/g, l => l.toUpperCase())
}));

const filteredCars = computed(() => {
  let cars = carStore.cars || [];

  if (filters.modelId) {
    cars = cars.filter(car => car && car.model && car.model.id === Number(filters.modelId));
  }

  if (filters.color) {
    cars = cars.filter(car => car && car.color === filters.color);
  }

  if (filters.status) {
    cars = cars.filter(car => car && car.status === filters.status);
  }

  return cars;
});

// Stats computed properties
const availableCount = computed(() =>
  (carStore.cars || []).filter(car => car && car.status === 'AVAILABLE').length
);

const reservedCount = computed(() =>
  (carStore.cars || []).filter(car => car && car.status === 'RESERVED').length
);

const maintenanceCount = computed(() =>
  (carStore.cars || []).filter(car => car && car.status === 'MAINTENANCE').length
);

const getStatusBadgeClass = (status: CarStatus): string => {
  const statusClasses = {
    AVAILABLE: 'bg-green-100 text-green-800',
    RESERVED: 'bg-yellow-100 text-yellow-800',
    SOLD: 'bg-blue-100 text-blue-800',
    MAINTENANCE: 'bg-red-100 text-red-800'
  };
  return statusClasses[status] || 'bg-gray-100 text-gray-800';
};

const formatCurrency = (amount: number | string | null | undefined) => {
  const n = Number(amount)
  if (!Number.isFinite(n)) return '—'           // yoki $0.00
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(n)
}

// const formatCurrency = (amount: number): string => {
//   return new Intl.NumberFormat('en-US', {
//     style: 'currency',
//     currency: 'USD'
//   }).format(amount);
// };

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

const openEditModal = (car: Car) => {
  editingCar.value = car;
  form.modelId = car.model.id;
  form.color = car.color;
  form.productionYear = car.productionYear;
  form.price = car.price;
  form.vin = car.vin;
  showModal.value = true;
};

const openStatusModal = (car: Car) => {
  selectedCar.value = car;
  statusForm.status = car.status;
  showStatusModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  editingCar.value = null;
  resetForm();
};

const closeStatusModal = () => {
  showStatusModal.value = false;
  selectedCar.value = null;
};

const resetForm = () => {
  form.modelId = 0;
  form.color = 'WHITE' as CarColor;
  form.productionYear = new Date().getFullYear();
  form.price = 0;
  form.vin = '';

  Object.keys(errors).forEach(key => {
    errors[key as keyof typeof errors] = '';
  });
};

const validateForm = (): boolean => {
  let isValid = true;

  if (!form.modelId) {
    errors.modelId = 'Model is required';
    isValid = false;
  }

  if (!form.color) {
    errors.color = 'Color is required';
    isValid = false;
  }

  if (!form.productionYear || form.productionYear < 1900 || form.productionYear > new Date().getFullYear() + 1) {
    errors.productionYear = 'Valid production year is required';
    isValid = false;
  }

  if (!form.price || form.price <= 0) {
    errors.price = 'Valid price is required';
    isValid = false;
  }

  if (!form.vin.trim()) {
    errors.vin = 'VIN is required';
    isValid = false;
  }

  return isValid;
};

const handleSubmit = async () => {
  if (!validateForm()) return;

  isSubmitting.value = true;

  try {
    if (editingCar.value) {
      await carStore.updateCar(editingCar.value.id, form);
      toast.success('Car updated successfully');
    } else {
      await carStore.createCar(form);
      toast.success('Car created successfully');
    }

    closeModal();
  } catch (error) {
    toast.error('Failed to save car');
  } finally {
    isSubmitting.value = false;
  }
};

const handleStatusUpdate = async () => {
  if (!selectedCar.value) return;

  isSubmitting.value = true;

  try {
    await carStore.updateCarStatus(selectedCar.value.id, statusForm.status);
    toast.success('Car status updated successfully');
    closeStatusModal();
  } catch (error) {
    toast.error('Failed to update car status');
  } finally {
    isSubmitting.value = false;
  }
};

const handleAction = async (action: string, car: Car) => {
  switch (action) {
    case 'edit':
      openEditModal(car);
      break;
    case 'status':
      openStatusModal(car);
      break;
    case 'delete':
      if (confirm('Are you sure you want to delete this car?')) {
        try {
          await carStore.deleteCar(car.id);
          toast.success('Car deleted successfully');
        } catch (error) {
          toast.error('Failed to delete car');
        }
      }
      break;
  }
};

const applyFilters = () => {
  // Filters are applied reactively through computed property
};

const clearFilters = () => {
  filters.modelId = '';
  filters.color = '';
  filters.status = '';
};

const refreshData = async () => {
  try {
    await Promise.all([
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
  const headers = ['ID', 'Model', 'Brand', 'Color', 'Year', 'Price', 'Status', 'VIN'];
  const csvContent = [
    headers.join(','),
    ...filteredCars.value.map(car => [
      car.id,
      car.model.name,
      car.model.brand,
      car.color,
      car.productionYear,
      car.price,
      car.status,
      car.vin
    ].join(','))
  ].join('\n');

  // Download CSV
  const blob = new Blob([csvContent], { type: 'text/csv' });
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `cars-${new Date().toISOString().split('T')[0]}.csv`;
  link.click();
  window.URL.revokeObjectURL(url);

  toast.success('Cars data exported successfully');
};

onMounted(async () => {
  try {
    await Promise.all([
      carStore.fetchCars(),
      carModelStore.fetchCarModels()
    ]);
  } catch (error) {
    toast.error('Failed to load data');
  }
});
</script>
