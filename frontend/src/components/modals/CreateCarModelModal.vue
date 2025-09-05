<template>
  <Modal
    :is-open="isOpen"
    title="Add New Car Model"
    :loading="loading"
    submit-text="Create Model"
    cancel-text="Cancel"
    loading-text="Creating..."
    @close="$emit('close')"
    @submit="handleSubmit"
  >
    <div class="space-y-4">
      <!-- Model Name -->
      <div>
        <label for="name" class="block text-sm font-medium text-gray-700 mb-1">
          Model Name *
        </label>
        <input
          id="name"
          v-model="form.name"
          type="text"
          placeholder="Enter model name"
          required
          maxlength="100"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.name" class="mt-1 text-sm text-red-600">{{ errors.name }}</p>
      </div>

      <!-- Brand -->
      <div>
        <label for="brand" class="block text-sm font-medium text-gray-700 mb-1">
          Brand *
        </label>
        <input
          id="brand"
          v-model="form.brand"
          type="text"
          placeholder="Enter brand name"
          required
          maxlength="100"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.brand" class="mt-1 text-sm text-red-600">{{ errors.brand }}</p>
      </div>

      <!-- Description -->
      <div>
        <label for="description" class="block text-sm font-medium text-gray-700 mb-1">
          Description
        </label>
        <textarea
          id="description"
          v-model="form.description"
          rows="3"
          placeholder="Enter model description"
          maxlength="1000"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        ></textarea>
        <p v-if="errors.description" class="mt-1 text-sm text-red-600">{{ errors.description }}</p>
      </div>

      <!-- Category -->
      <div>
        <label for="category" class="block text-sm font-medium text-gray-700 mb-1">
          Category *
        </label>
        <select
          id="category"
          v-model="form.category"
          required
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">Select a category</option>
          <option
            v-for="category in Object.values(CarCategory)"
            :key="category"
            :value="category"
          >
            {{ category }}
          </option>
        </select>
        <p v-if="errors.category" class="mt-1 text-sm text-red-600">{{ errors.category }}</p>
      </div>

      <!-- Price -->
      <div>
        <label for="price" class="block text-sm font-medium text-gray-700 mb-1">
          Price *
        </label>
        <div class="relative">
          <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
            <span class="text-gray-500 sm:text-sm">$</span>
          </div>
          <input
            id="price"
            v-model.number="form.price"
            type="number"
            step="0.01"
            min="0.01"
            placeholder="0.00"
            required
            class="w-full pl-7 pr-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
          />
        </div>
        <p v-if="errors.price" class="mt-1 text-sm text-red-600">{{ errors.price }}</p>
      </div>
    </div>
  </Modal>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue';
import { useToast } from 'vue-toastification';
import Modal from '../ui/Modal.vue';
import { useCarModelStore } from '@/stores/carModels';
import type { CreateCarModelRequest } from '@/types';
import { CarCategory } from '@/types';

interface Props {
  isOpen: boolean;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  close: [];
  success: [];
}>();

const toast = useToast();
const carModelStore = useCarModelStore();

const loading = ref(false);

const form = reactive<CreateCarModelRequest>({
  name: '',
  description: '',
  brand: '',
  category: CarCategory.SEDAN,
  price:  0
});

const errors = reactive({
  name: '',
  description: '',
  brand: '',
  category: '',
  price: ''
});

const validateForm = () => {
  errors.name = '';
  errors.description = '';
  errors.brand = '';
  errors.category = '';
  errors.price = '';

  if (!form.name || form.name.trim().length === 0) {
    errors.name = 'Please enter a model name';
  } else if (form.name.length > 100) {
    errors.name = 'Model name must be 100 characters or less';
  }

  if (!form.brand || form.brand.trim().length === 0) {
    errors.brand = 'Please enter a brand name';
  } else if (form.brand.length > 100) {
    errors.brand = 'Brand name must be 100 characters or less';
  }

  if (form.description && form.description.length > 1000) {
    errors.description = 'Description must be 1000 characters or less';
  }

  if (!form.category) {
    errors.category = 'Please select a category';
  }

  if (!form.price || form.price <= 0) {
    errors.price = 'Please enter a valid price';
  }

  return !Object.values(errors).some(error => error !== '');
};

const handleSubmit = async () => {
  if (!validateForm()) {
    return;
  }

  loading.value = true;

  try {
    await carModelStore.createCarModel(form);
    toast.success('Car model created successfully!');
    emit('success');
    resetForm();
  } catch (error: any) {
    toast.error(error.message || 'Failed to create car model');
  } finally {
    loading.value = false;
  }
};

const resetForm = () => {
  form.name = '';
  form.description = '';
  form.brand = '';
  form.category = CarCategory.SEDAN;
  form.price = 0;
  
  Object.keys(errors).forEach(key => {
    errors[key as keyof typeof errors] = '';
  });
};

// Reset form when modal closes
watch(() => props.isOpen, (isOpen) => {
  if (!isOpen) {
    resetForm();
  }
});
</script>
