<template>
  <Modal
    :is-open="isOpen"
    title="Add New User"
    :loading="loading"
    submit-text="Create User"
    cancel-text="Cancel"
    loading-text="Creating..."
    @close="$emit('close')"
    @submit="handleSubmit"
  >
    <div class="space-y-4">
      <!-- Username -->
      <div>
        <label for="username" class="block text-sm font-medium text-gray-700 mb-1">
          Username *
        </label>
        <input
          id="username"
          v-model="form.username"
          type="text"
          placeholder="Enter username"
          required
          minlength="3"
          maxlength="50"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.username" class="mt-1 text-sm text-red-600">{{ errors.username }}</p>
      </div>

      <!-- Password -->
      <div>
        <label for="password" class="block text-sm font-medium text-gray-700 mb-1">
          Password *
        </label>
        <input
          id="password"
          v-model="form.password"
          type="password"
          placeholder="Enter password"
          required
          minlength="6"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.password" class="mt-1 text-sm text-red-600">{{ errors.password }}</p>
      </div>

      <!-- Full Name -->
      <div>
        <label for="fullName" class="block text-sm font-medium text-gray-700 mb-1">
          Full Name *
        </label>
        <input
          id="fullName"
          v-model="form.fullName"
          type="text"
          placeholder="Enter full name"
          required
          maxlength="100"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.fullName" class="mt-1 text-sm text-red-600">{{ errors.fullName }}</p>
      </div>

      <!-- Email -->
      <div>
        <label for="email" class="block text-sm font-medium text-gray-700 mb-1">
          Email *
        </label>
        <input
          id="email"
          v-model="form.email"
          type="email"
          placeholder="Enter email address"
          required
          maxlength="100"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.email" class="mt-1 text-sm text-red-600">{{ errors.email }}</p>
      </div>

      <!-- Phone -->
      <div>
        <label for="phone" class="block text-sm font-medium text-gray-700 mb-1">
          Phone
        </label>
        <input
          id="phone"
          v-model="form.phone"
          type="tel"
          placeholder="Enter phone number"
          maxlength="20"
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        />
        <p v-if="errors.phone" class="mt-1 text-sm text-red-600">{{ errors.phone }}</p>
      </div>

      <!-- Role -->
      <div>
        <label for="role" class="block text-sm font-medium text-gray-700 mb-1">
          Role *
        </label>
        <select
          id="role"
          v-model="form.role"
          required
          class="w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500"
        >
          <option value="">Select a role</option>
          <option
            v-for="role in Object.values(UserRole)"
            :key="role"
            :value="role"
          >
            {{ role }}
          </option>
        </select>
        <p v-if="errors.role" class="mt-1 text-sm text-red-600">{{ errors.role }}</p>
      </div>
    </div>
  </Modal>
</template>

<script setup lang="ts">
import { ref, reactive, watch } from 'vue';
import { useToast } from 'vue-toastification';
import Modal from '../ui/Modal.vue';
import { useUserStore } from '@/stores/users';
import type { CreateUserRequest } from '@/types';
import { UserRole } from '@/types';

interface Props {
  isOpen: boolean;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  close: [];
  success: [];
}>();

const toast = useToast();
const userStore = useUserStore();

const loading = ref(false);

const form = reactive<CreateUserRequest>({
  username: '',
  password: '',
  fullName: '',
  email: '',
  phone: '',
  role: UserRole.USER
});

const errors = reactive({
  username: '',
  password: '',
  fullName: '',
  email: '',
  phone: '',
  role: ''
});

const validateForm = () => {
  errors.username = '';
  errors.password = '';
  errors.fullName = '';
  errors.email = '';
  errors.phone = '';
  errors.role = '';

  if (!form.username || form.username.trim().length < 3) {
    errors.username = 'Username must be at least 3 characters';
  } else if (form.username.length > 50) {
    errors.username = 'Username must be 50 characters or less';
  }

  if (!form.password || form.password.length < 6) {
    errors.password = 'Password must be at least 6 characters';
  }

  if (!form.fullName || form.fullName.trim().length === 0) {
    errors.fullName = 'Please enter full name';
  } else if (form.fullName.length > 100) {
    errors.fullName = 'Full name must be 100 characters or less';
  }

  if (!form.email || !isValidEmail(form.email)) {
    errors.email = 'Please enter a valid email address';
  } else if (form.email.length > 100) {
    errors.email = 'Email must be 100 characters or less';
  }

  if (form.phone && form.phone.length > 20) {
    errors.phone = 'Phone number must be 20 characters or less';
  }

  if (!form.role) {
    errors.role = 'Please select a role';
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
    await userStore.createUser(form);
    toast.success('User created successfully!');
    emit('success');
    resetForm();
  } catch (error: any) {
    toast.error(error.message || 'Failed to create user');
  } finally {
    loading.value = false;
  }
};

const resetForm = () => {
  form.username = '';
  form.password = '';
  form.fullName = '';
  form.email = '';
  form.phone = '';
  form.role = UserRole.USER;
  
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
