<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div>
        <h1 class="text-xl sm:text-2xl font-bold text-gray-900">Car Models Management</h1>
        <p class="text-gray-600">Manage your car model catalog</p>
      </div>
      <div class="flex flex-wrap gap-2 w-full sm:w-auto">
        <Button
            v-if="authStore.isManager"
            @click="openCreateModal"
            icon="Plus"
            class="flex-1 sm:flex-none"
        >
          <span class="hidden sm:inline">Add New Model</span>
          <span class="sm:hidden">Add Model</span>
        </Button>
        <Button
            variant="outline"
            @click="refreshData"
            icon="RefreshCw"
            :loading="carModelStore.isLoading"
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
    <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
      <Card title="Total Models">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
              <Package class="w-5 h-5 text-blue-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Total Models</p>
            <p class="text-2xl font-semibold text-gray-900">{{ carModelStore.carModels.length }}</p>
          </div>
        </div>
      </Card>

      <Card title="Active Models">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
              <CheckCircle class="w-5 h-5 text-green-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Active Models</p>
            <p class="text-2xl font-semibold text-gray-900">{{ activeCount }}</p>
          </div>
        </div>
      </Card>

      <Card title="Inactive Models">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-gray-100 rounded-lg flex items-center justify-center">
              <XCircle class="w-5 h-5 text-gray-600"/>
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Inactive Models</p>
            <p class="text-2xl font-semibold text-gray-900">{{ inactiveCount }}</p>
          </div>
        </div>
      </Card>
    </div>

    <!-- Filters -->
    <Card title="Filters">
      <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
        <Select
            v-model="filters.category"
            label="Category"
            placeholder="All Categories"
            :options="categoryOptions"
            @change="applyFilters"
        />
        <Select
            v-model="filters.active"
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
        title="Car Models"
        :columns="columns"
        :data="filteredModels"
        :actions="tableActions"
        :loading="carModelStore.isLoading"
        @action-click="handleAction"
    >
      <template #cell-active="{ value }">
        <span
            :class="value ? 'bg-green-100 text-green-800' : 'bg-red-100 text-red-800'"
            class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
        >
          {{ value ? 'Active' : 'Inactive' }}
        </span>
      </template>

      <template #cell-category="{ value }">
        <span class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800">
          {{ value }}
        </span>
      </template>
    </DataTable>

    <!-- Create/Edit Modal -->
    <div
        v-if="showModal"
        class="fixed inset-0 bg-gray-600 bg-opacity-50 overflow-y-auto h-full w-full z-50"
        @click="closeModal"
    >
      <div class="relative top-20 mx-auto p-5 border w-96 shadow-lg rounded-md bg-white" @click.stop>
        <div class="mt-3">
          <h3 class="text-lg font-medium text-gray-900 mb-4">
            {{ editingModel ? 'Edit Model' : 'Add New Model' }}
          </h3>

          <form @submit.prevent="handleSubmit" class="space-y-4">
            <Input
                v-model="form.name"
                label="Model Name"
                placeholder="Enter model name"
                required
                :error="errors.name"
            />

            <Input
                v-model="form.brand"
                label="Brand"
                placeholder="Enter brand name"
                required
                :error="errors.brand"
            />

            <Select
                v-model="form.category"
                label="Category"
                :options="categoryOptions"
                required
                :error="errors.category"
            />

            <div class="flex justify-end space-x-3 pt-4">
              <Button type="button" variant="outline" @click="closeModal">
                Cancel
              </Button>
              <Button type="submit" :loading="isSubmitting">
                {{ editingModel ? 'Update' : 'Create' }}
              </Button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Create Car Model Modal -->
    <CreateCarModelModal
        :is-open="showCreateModal"
        @close="closeCreateModal"
        @success="handleCreateSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import {ref, computed, onMounted, reactive} from 'vue';
import {useToast} from 'vue-toastification';
import {Edit, Trash2, ToggleLeft, Package, CheckCircle, XCircle} from 'lucide-vue-next';
import {useAuthStore} from '@/stores/auth';
import {useCarModelStore} from '@/stores/carModels';
import Card from '@/components/ui/Card.vue';
import Button from '@/components/ui/Button.vue';
import Input from '@/components/ui/Input.vue';
import Select from '@/components/ui/Select.vue';
import DataTable from '@/components/ui/DataTable.vue';
import CreateCarModelModal from '@/components/modals/CreateCarModelModal.vue';
import type {CarModel, CreateCarModelRequest} from '@/types';
import {CarCategory} from '@/types';

const toast = useToast();
const authStore = useAuthStore();
const carModelStore = useCarModelStore();

const showModal = ref(false);
const showCreateModal = ref(false);
const editingModel = ref<CarModel | null>(null);
const isSubmitting = ref(false);

const filters = reactive({
  category: '',
  active: ''
});

const form = reactive<CreateCarModelRequest>({
  name: '',
  description: '',
  brand: '',
  category: 'SEDAN' as CarCategory,
  price: 0
});

const errors = reactive({
  name: '',
  description: '',
  brand: '',
  category: '',
  price: ''
});

const columns = [
  {key: 'id', label: 'ID', width: '16'},
  {key: 'name', label: 'Name', sortable: true},
  {key: 'brand', label: 'Brand', sortable: true},
  {key: 'category', label: 'Category', sortable: true},
  {key: 'active', label: 'Status', sortable: true}
];

const tableActions = computed(() => {
  const actions = [];

  if (authStore.isManager) {
    actions.push(
        {key: 'edit', icon: Edit, classes: 'text-blue-600 hover:text-blue-800'},
        {key: 'toggle', icon: ToggleLeft, classes: 'text-green-600 hover:text-green-800'}
    );
  }

  if (authStore.isAdmin) {
    actions.push({key: 'delete', icon: Trash2, classes: 'text-red-600 hover:text-red-800'});
  }

  return actions;
});

const categoryOptions = Object.values(CarCategory).map(category => ({
  value: category,
  label: category.charAt(0) + category.slice(1).toLowerCase()
}));

const statusOptions = [
  {value: '', label: 'All Statuses'},
  {value: 'true', label: 'Active'},
  {value: 'false', label: 'Inactive'}
];

const filteredModels = computed(() => {
  let models = carModelStore.carModels;

  if (filters.category) {
    models = models.filter(model => model && model.category === filters.category);
  }

  if (filters.active !== '') {
    const isActive = filters.active === 'true';
    models = models.filter(model => model && model.active === isActive);
  }

  return models;
});

// Stats computed properties
const activeCount = computed(() =>
    carModelStore.carModels.filter(model => model && model.active).length
);

const inactiveCount = computed(() =>
    carModelStore.carModels.filter(model => model && !model.active).length
);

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

const openEditModal = (model: CarModel) => {
  editingModel.value = model;
  form.name = model.name;
  form.description = model.description || '';
  form.brand = model.brand;
  form.category = model.category;
  form.price = model.price || 0;
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  editingModel.value = null;
  resetForm();
};

const resetForm = () => {
  form.name = '';
  form.description = '';
  form.brand = '';
  form.category = 'SEDAN' as CarCategory;
  form.price = 0;

  Object.keys(errors).forEach(key => {
    errors[key as keyof typeof errors] = '';
  });
};

const validateForm = (): boolean => {
  let isValid = true;

  if (!form.name.trim()) {
    errors.name = 'Model name is required';
    isValid = false;
  }

  if (form.description && form.description.length > 1000) {
    errors.description = 'Description must be 1000 characters or less';
    isValid = false;
  }

  if (!form.brand.trim()) {
    errors.brand = 'Brand is required';
    isValid = false;
  }

  if (!form.category) {
    errors.category = 'Category is required';
    isValid = false;
  }

  if (!form.price || form.price <= 0) {
    errors.price = 'Price is required and must be greater than 0';
    isValid = false;
  }

  return isValid;
};

const handleSubmit = async () => {
  if (!validateForm()) return;

  isSubmitting.value = true;

  try {
    if (editingModel.value) {
      await carModelStore.updateCarModel(editingModel.value.id, form);
      toast.success('Model updated successfully');
    } else {
      await carModelStore.createCarModel(form);
      toast.success('Model created successfully');
    }

    closeModal();
  } catch (error) {
    toast.error('Failed to save model');
  } finally {
    isSubmitting.value = false;
  }
};

const handleAction = async (action: string, model: CarModel) => {
  switch (action) {
    case 'edit':
      openEditModal(model);
      break;
    case 'toggle':
      try {
        await carModelStore.toggleCarModelStatus(model.id);
        toast.success('Model status updated successfully');
      } catch (error) {
        toast.error('Failed to update model status');
      }
      break;
    case 'delete':
      if (confirm('Are you sure you want to delete this model?')) {
        try {
          await carModelStore.deleteCarModel(model.id);
          toast.success('Model deleted successfully');
        } catch (error) {
          toast.error('Failed to delete model');
        }
      }
      break;
  }
};

const applyFilters = () => {
  // Filters are applied reactively through computed property
};

const clearFilters = () => {
  filters.category = '';
  filters.active = '';
};

const refreshData = async () => {
  try {
    await carModelStore.fetchCarModels();
    toast.success('Data refreshed successfully');
  } catch (error) {
    toast.error('Failed to refresh data');
  }
};

const exportData = () => {
  // Create CSV content
  const headers = ['ID', 'Name', 'Brand', 'Category', 'Status', 'Created At'];
  const csvContent = [
    headers.join(','),
    ...filteredModels.value.map(model => [
      model.id,
      model.name,
      model.brand,
      model.category,
      model.active ? 'Active' : 'Inactive',
      new Date(model.createdAt).toLocaleDateString()
    ].join(','))
  ].join('\n');

  // Download CSV
  const blob = new Blob([csvContent], {type: 'text/csv'});
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `car-models-${new Date().toISOString().split('T')[0]}.csv`;
  link.click();
  window.URL.revokeObjectURL(url);

  toast.success('Car models data exported successfully');
};

onMounted(async () => {
  try {
    await carModelStore.fetchCarModels();
  } catch (error) {
    toast.error('Failed to load car models');
  }
});
</script>
