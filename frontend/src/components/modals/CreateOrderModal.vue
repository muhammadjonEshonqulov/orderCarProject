<template>
  <Modal
    :is-open="isOpen"
    title="Create New Order"
    :loading="loading"
    submit-text="Create Order"
    cancel-text="Cancel"
    loading-text="Creating..."
    @close="$emit('close')"
    @submit="handleSubmit"
  >
    <div class="space-y-4">
      <!-- Car Model Selection -->
      <div>
        <label for="carModelId" class="block text-sm font-medium text-gray-700 mb-1">
          Car Model *
        </label>
        <select
          id="carModelId"
          v-model="form.carModelId"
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
        <p v-if="errors.carModelId" class="mt-1 text-sm text-red-600">{{ errors.carModelId }}</p>
      </div>

      <!-- Customer Information -->
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <!-- Customer Name -->
        <div>
          <label for="customerName" class="block text-sm font-medium text-gray-700 mb-1">
            Customer Name *
          </label>
          <input
            id="customerName"
            v-model="form.customerName"
            type="text"
            placeholder="Enter customer name"
            required
            maxlength="100"
            class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
          />
          <p v-if="errors.customerName" class="mt-1 text-sm text-red-600">{{ errors.customerName }}</p>
        </div>

        <!-- Customer Phone -->
        <div>
          <label for="customerPhone" class="block text-sm font-medium text-gray-700 mb-1">
            Customer Phone *
          </label>
          <input
            id="customerPhone"
            v-model="form.customerPhone"
            type="tel"
            placeholder="Enter phone number"
            required
            maxlength="20"
            class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
          />
          <p v-if="errors.customerPhone" class="mt-1 text-sm text-red-600">{{ errors.customerPhone }}</p>
        </div>
      </div>

      <!-- Customer Email -->
      <div>
        <label for="customerEmail" class="block text-sm font-medium text-gray-700 mb-1">
          Customer Email
        </label>
        <input
          id="customerEmail"
          v-model="form.customerEmail"
          type="email"
          placeholder="Enter email address"
          maxlength="100"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.customerEmail" class="mt-1 text-sm text-red-600">{{ errors.customerEmail }}</p>
      </div>

      <!-- Order Details -->
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <!-- Quantity -->
        <div>
          <label for="quantity" class="block text-sm font-medium text-gray-700 mb-1">
            Quantity *
          </label>
          <input
            id="quantity"
            v-model.number="form.quantity"
            type="number"
            min="1"
            placeholder="Enter quantity"
            required
            class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
          />
          <p v-if="errors.quantity" class="mt-1 text-sm text-red-600">{{ errors.quantity }}</p>
        </div>

        <!-- Color -->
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
      </div>

      <!-- Delivery Date -->
      <div>
        <label for="deliveryDate" class="block text-sm font-medium text-gray-700 mb-1">
          Delivery Date
        </label>
        <input
          id="deliveryDate"
          v-model="form.deliveryDate"
          type="date"
          :min="tomorrow"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.deliveryDate" class="mt-1 text-sm text-red-600">{{ errors.deliveryDate }}</p>
      </div>

      <!-- Notes -->
      <div>
        <label for="notes" class="block text-sm font-medium text-gray-700 mb-1">
          Notes
        </label>
        <textarea
          id="notes"
          v-model="form.notes"
          rows="3"
          placeholder="Enter any additional notes"
          maxlength="500"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        ></textarea>
        <p v-if="errors.notes" class="mt-1 text-sm text-red-600">{{ errors.notes }}</p>
      </div>
    </div>
  </Modal>
</template>

<script setup lang="ts">
import { ref, reactive, watch, computed } from 'vue';
import { useToast } from 'vue-toastification';
import Modal from '../ui/Modal.vue';
import { useOrderStore } from '@/stores/orders';
import { useCarModelStore } from '@/stores/carModels';
import type { CreateOrderRequest } from '@/types';
import { CarColor } from '@/types';

interface Props {
  isOpen: boolean;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  close: [];
  success: [];
}>();

const toast = useToast();
const orderStore = useOrderStore();
const carModelStore = useCarModelStore();

const loading = ref(false);

const form = reactive<CreateOrderRequest>({
  carModelId: null,
  customerName: '',
  customerPhone: '',
  customerEmail: '',
  quantity: null,
  color: null,
  deliveryDate: '',
  notes: ''
});

const errors = reactive({
  carModelId: '',
  customerName: '',
  customerPhone: '',
  customerEmail: '',
  quantity: '',
  color: '',
  deliveryDate: '',
  notes: ''
});

const carModels = computed(() => carModelStore.carModels);

const tomorrow = computed(() => {
  const date = new Date();
  date.setDate(date.getDate() + 1);
  return date.toISOString().split('T')[0];
});

const formatPrice = (price: number) => {
  return new Intl.NumberFormat('en-US', {
    style: 'currency',
    currency: 'USD'
  }).format(price);
};

const validateForm = () => {
  errors.carModelId = '';
  errors.customerName = '';
  errors.customerPhone = '';
  errors.customerEmail = '';
  errors.quantity = '';
  errors.color = '';
  errors.deliveryDate = '';
  errors.notes = '';

  if (!form.carModelId) {
    errors.carModelId = 'Please select a car model';
  }

  if (!form.customerName || form.customerName.trim().length === 0) {
    errors.customerName = 'Please enter customer name';
  } else if (form.customerName.length > 100) {
    errors.customerName = 'Customer name must be 100 characters or less';
  }

  if (!form.customerPhone || form.customerPhone.trim().length === 0) {
    errors.customerPhone = 'Please enter customer phone';
  } else if (form.customerPhone.length > 20) {
    errors.customerPhone = 'Phone number must be 20 characters or less';
  }

  if (form.customerEmail && !isValidEmail(form.customerEmail)) {
    errors.customerEmail = 'Please enter a valid email address';
  } else if (form.customerEmail && form.customerEmail.length > 100) {
    errors.customerEmail = 'Email must be 100 characters or less';
  }

  if (!form.quantity || form.quantity < 1) {
    errors.quantity = 'Please enter a valid quantity (minimum 1)';
  }

  if (!form.color) {
    errors.color = 'Please select a color';
  }

  if (form.deliveryDate && new Date(form.deliveryDate) <= new Date()) {
    errors.deliveryDate = 'Delivery date must be in the future';
  }

  if (form.notes && form.notes.length > 500) {
    errors.notes = 'Notes must be 500 characters or less';
  }

  return !Object.values(errors).some(error => error !== '');
};

const isValidEmail = (email: string) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return emailRegex.test(email);
};

const handleSubmit = async () => {
  if (!validateForm()) {
    return;
  }

  loading.value = true;

  try {
    await orderStore.createOrder(form);
    toast.success('Order created successfully!');
    emit('success');
    resetForm();
  } catch (error: any) {
    toast.error(error.message || 'Failed to create order');
  } finally {
    loading.value = false;
  }
};

const resetForm = () => {
  form.carModelId = null;
  form.customerName = '';
  form.customerPhone = '';
  form.customerEmail = '';
  form.quantity = null;
  form.color = null;
  form.deliveryDate = '';
  form.notes = '';
  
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
