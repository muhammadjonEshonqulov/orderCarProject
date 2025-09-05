<template>
  <Modal
    :is-open="isOpen"
    title="Add New Car"
    :loading="loading"
    submit-text="Create Car"
    cancel-text="Cancel"
    loading-text="Creating..."
    @close="$emit('close')"
    @submit="handleSubmit"
  >
    <div class="space-y-4">
      <!-- Car Model Selection -->
      <div>
        <label for="modelId" class="block text-sm font-medium text-gray-700 mb-1">
          Car Model *
        </label>
        <select
          id="modelId"
          v-model="form.modelId"
          required
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">Select a car model</option>
          <option
            v-for="model in carModels"
            :key="model.id"
            :value="model.id"
          >
            {{ model.name }} - {{ model.category }} ({{ formatPrice(model.price) }})
          </option>
        </select>
        <p v-if="errors.modelId" class="mt-1 text-sm text-red-600">{{ errors.modelId }}</p>
      </div>

      <!-- Color Selection -->
      <div>
        <label for="color" class="block text-sm font-medium text-gray-700 mb-1">
          Color *
        </label>
        <select
          id="color"
          v-model="form.color"
          required
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">Select a color</option>
          <option
            v-for="color in Object.values(CarColor)"
            :key="color"
            :value="color"
          >
            {{ color }}
          </option>
        </select>
        <p v-if="errors.color" class="mt-1 text-sm text-red-600">{{ errors.color }}</p>
      </div>

      <!-- VIN Number -->
      <div>
        <label for="vinNumber" class="block text-sm font-medium text-gray-700 mb-1">
          VIN Number
        </label>
        <input
          id="vinNumber"
          v-model="form.vin"
          type="text"
          placeholder="Enter VIN number"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.vinNumber" class="mt-1 text-sm text-red-600">{{ errors.vinNumber }}</p>
      </div>

      <!-- Production Year -->
      <div>
        <label for="productionYear" class="block text-sm font-medium text-gray-700 mb-1">
          Production Year *
        </label>
        <input
          id="productionYear"
          v-model.number="form.productionYear"
          type="number"
          min="1900"
          :max="new Date().getFullYear() + 1"
          placeholder="Enter production year"
          required
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.productionYear" class="mt-1 text-sm text-red-600">{{ errors.productionYear }}</p>
      </div>
    </div>
  </Modal>
</template>

<script setup lang="ts">
import {computed, reactive, ref, watch} from 'vue';
import {useToast} from 'vue-toastification';
import Modal from '../ui/Modal.vue';
import {useCarStore} from '@/stores/cars';
import {useCarModelStore} from '@/stores/carModels';
import {CarColor, CreateCarRequest} from '@/types';

interface Props {
  isOpen: boolean;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  close: [];
  success: [];
}>();

const toast = useToast();
const carStore = useCarStore();
const carModelStore = useCarModelStore();

const loading = ref(false);

const form = reactive<CreateCarRequest>({
  price: 0,
  modelId: 0,
  color: CarColor.WHITE,
  vin: '',
  productionYear: 2025
});

const errors = reactive({
  modelId: '',
  color: '',
  vinNumber: '',
  productionYear: ''
});

const carModels = computed(() => carModelStore.carModels);

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD'
  }).format(price);
};

const validateForm = () => {
  errors.modelId = '';
  errors.color = '';
  errors.vinNumber = '';
  errors.productionYear = '';

  if (!form.modelId) {
    errors.modelId = 'Please select a car model';
  }

  if (!form.color) {
    errors.color = 'Please select a color';
  }

  if (!form.productionYear) {
    errors.productionYear = 'Please enter production year';
  } else if (form.productionYear < 1900 || form.productionYear > new Date().getFullYear() + 1) {
    errors.productionYear = 'Please enter a valid production year';
  }

  return !Object.values(errors).some(error => error !== '');
};

const handleSubmit = async () => {
  if (!validateForm()) {
    return;
  }

  loading.value = true;

  try {
    await carStore.createCar(form);
    toast.success('Car created successfully!');
    emit('success');
    resetForm();
  } catch (error: any) {
    toast.error(error.message || 'Failed to create car');
  } finally {
    loading.value = false;
  }
};

const resetForm = () => {
  form.modelId = 0;
  form.color = CarColor.WHITE;
  form.vin = '';
  form.productionYear = 2025;
  
  Object.keys(errors).forEach(key => {
    errors[key as keyof typeof errors] = '';
  });
};

// Load car models when modal opens
watch(() => props.isOpen, (isOpen) => {
  if (isOpen) {
    carModelStore.fetchCarModels();
  } else {
    resetForm();
  }
});
</script>
