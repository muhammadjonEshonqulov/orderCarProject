<template>
  <div class="space-y-6">
    <!-- Header -->
    <div class="flex flex-col sm:flex-row justify-between items-start sm:items-center gap-4">
      <div>
        <h1 class="text-xl sm:text-2xl font-bold text-gray-900">Users Management</h1>
        <p class="text-gray-600">Manage system users</p>
      </div>
      <div class="flex flex-wrap gap-2 w-full sm:w-auto">
        <Button @click="openCreateModal" icon="Plus" class="flex-1 sm:flex-none">
          <span class="hidden sm:inline">Add New User</span>
          <span class="sm:hidden">Add User</span>
        </Button>
        <Button
          variant="outline"
          @click="refreshData"
          icon="RefreshCw"
          :loading="userStore.isLoading"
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
      <Card title="Total Users">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
              <Users class="w-5 h-5 text-blue-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Total Users</p>
            <p class="text-2xl font-semibold text-gray-900">{{ userStore.users.length }}</p>
          </div>
        </div>
      </Card>
      
      <Card title="Admin Users">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-red-100 rounded-lg flex items-center justify-center">
              <Shield class="w-5 h-5 text-red-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Admins</p>
            <p class="text-2xl font-semibold text-gray-900">{{ adminCount }}</p>
          </div>
        </div>
      </Card>
      
      <Card title="Manager Users">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-blue-100 rounded-lg flex items-center justify-center">
              <UserCheck class="w-5 h-5 text-blue-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Managers</p>
            <p class="text-2xl font-semibold text-gray-900">{{ managerCount }}</p>
          </div>
        </div>
      </Card>
      
      <Card title="Active Users">
        <div class="flex items-center">
          <div class="flex-shrink-0">
            <div class="w-8 h-8 bg-green-100 rounded-lg flex items-center justify-center">
              <CheckCircle class="w-5 h-5 text-green-600" />
            </div>
          </div>
          <div class="ml-4">
            <p class="text-sm font-medium text-gray-500">Active Users</p>
            <p class="text-2xl font-semibold text-gray-900">{{ activeCount }}</p>
          </div>
        </div>
      </Card>
    </div>

    <!-- Filters -->
    <Card title="Filters">
      <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
        <Select
          v-model="filters.role"
          label="Role"
          placeholder="All Roles"
          :options="roleOptions"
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
      title="Users"
      :columns="columns"
      :data="filteredUsers"
      :actions="tableActions"
      :loading="userStore.isLoading"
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
      
      <template #cell-role="{ value }">
        <span
          :class="getRoleBadgeClass(value)"
          class="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium"
        >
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
            {{ editingUser ? 'Edit User' : 'Add New User' }}
          </h3>
          
          <form @submit.prevent="handleSubmit" class="space-y-4">
            <Input
              v-model="form.username"
              label="Username"
              placeholder="Enter username"
              required
              :error="errors.username"
            />
            
            <Input
              v-model="form.password"
              type="password"
              label="Password"
              placeholder="Enter password"
              :required="!editingUser"
              :error="errors.password"
            />
            
            <Input
              v-model="form.fullName"
              label="Full Name"
              placeholder="Enter full name"
              required
              :error="errors.fullName"
            />
            
            <Input
              v-model="form.email"
              type="email"
              label="Email"
              placeholder="Enter email"
              required
              :error="errors.email"
            />
            
            <Select
              v-model="form.role"
              label="Role"
              :options="roleOptions"
              required
              :error="errors.role"
            />
            
            <div class="flex justify-end space-x-3 pt-4">
              <Button type="button" variant="outline" @click="closeModal">
                Cancel
              </Button>
              <Button type="submit" :loading="isSubmitting">
                {{ editingUser ? 'Update' : 'Create' }}
              </Button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Create User Modal -->
    <CreateUserModal
      :is-open="showCreateModal"
      @close="closeCreateModal"
      @success="handleCreateSuccess"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, reactive } from 'vue';
import { useToast } from 'vue-toastification';
import { Edit, Trash2, ToggleLeft, Users, Shield, UserCheck, CheckCircle } from 'lucide-vue-next';
import { useUserStore } from '@/stores/users';
import Card from '@/components/ui/Card.vue';
import Button from '@/components/ui/Button.vue';
import Input from '@/components/ui/Input.vue';
import Select from '@/components/ui/Select.vue';
import DataTable from '@/components/ui/DataTable.vue';
import CreateUserModal from '@/components/modals/CreateUserModal.vue';
import type { User, CreateUserRequest } from '@/types';
import { UserRole } from '@/types';

const toast = useToast();
const userStore = useUserStore();

const showModal = ref(false);
const showCreateModal = ref(false);
const editingUser = ref<User | null>(null);
const isSubmitting = ref(false);

const filters = reactive({
  role: ''
});

const form = reactive<CreateUserRequest>({
  username: '',
  password: '',
  fullName: '',
  email: '',
  role: UserRole.OPERATOR
});

const errors = reactive({
  username: '',
  password: '',
  fullName: '',
  email: '',
  role: ''
});

const columns = [
  { key: 'id', label: 'ID', width: '16' },
  { key: 'username', label: 'Username', sortable: true },
  { key: 'fullName', label: 'Full Name', sortable: true },
  { key: 'email', label: 'Email', sortable: true },
  { key: 'role', label: 'Role', sortable: true },
  { key: 'active', label: 'Status', sortable: true }
];

const tableActions = computed(() => {
  const actions = [];
  
  actions.push(
    { key: 'edit', icon: Edit, classes: 'text-blue-600 hover:text-blue-800' },
    { key: 'toggle', icon: ToggleLeft, classes: 'text-green-600 hover:text-green-800' }
  );
  
  actions.push({ key: 'delete', icon: Trash2, classes: 'text-red-600 hover:text-red-800' });
  
  return actions;
});

const roleOptions = Object.values(UserRole).map(role => ({
  value: role,
  label: role.charAt(0) + role.slice(1).toLowerCase()
}));

const filteredUsers = computed(() => {
  let users = userStore.users;
  
  if (filters.role) {
    users = users.filter(user => user && user.role === filters.role);
  }
  
  return users;
});

// Stats computed properties
const adminCount = computed(() => 
  userStore.users.filter(user => user && user.role === 'ADMIN').length
);

const managerCount = computed(() => 
  userStore.users.filter(user => user && user.role === 'MANAGER').length
);

const activeCount = computed(() => 
  userStore.users.filter(user => user && user.active).length
);

const getRoleBadgeClass = (role: UserRole): string => {
  const roleClasses = {
    ADMIN: 'bg-red-100 text-red-800',
    MANAGER: 'bg-blue-100 text-blue-800',
    OPERATOR: 'bg-green-100 text-green-800'
  };
  return roleClasses[role] || 'bg-green-100 text-green-800';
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

const openEditModal = (user: User) => {
  editingUser.value = user;
  form.username = user.username;
  form.password = '';
  form.fullName = user.fullName;
  form.email = user.email;
  form.role = user.role;
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  editingUser.value = null;
  resetForm();
};

const resetForm = () => {
  form.username = '';
  form.password = '';
  form.fullName = '';
  form.email = '';
  form.role = UserRole.OPERATOR;
  
  Object.keys(errors).forEach(key => {
    errors[key as keyof typeof errors] = '';
  });
};

const validateForm = (): boolean => {
  let isValid = true;
  
  if (!form.username.trim()) {
    errors.username = 'Username is required';
    isValid = false;
  }
  
  if (!editingUser.value && !form.password.trim()) {
    errors.password = 'Password is required';
    isValid = false;
  }
  
  if (!form.fullName.trim()) {
    errors.fullName = 'Full name is required';
    isValid = false;
  }
  
  if (!form.email.trim()) {
    errors.email = 'Email is required';
    isValid = false;
  }
  
  if (!form.role) {
    errors.role = 'Role is required';
    isValid = false;
  }
  
  return isValid;
};

const handleSubmit = async () => {
  if (!validateForm()) return;
  
  isSubmitting.value = true;
  
  try {
    if (editingUser.value) {
      await userStore.updateUser(editingUser.value.id, form);
      toast.success('User updated successfully');
    } else {
      await userStore.createUser(form);
      toast.success('User created successfully');
    }
    
    closeModal();
  } catch (error) {
    toast.error('Failed to save user');
  } finally {
    isSubmitting.value = false;
  }
};

const handleAction = async (action: string, user: User) => {
  switch (action) {
    case 'edit':
      openEditModal(user);
      break;
    case 'toggle':
      try {
        await userStore.toggleUserStatus(user.id);
        toast.success('User status updated successfully');
      } catch (error) {
        toast.error('Failed to update user status');
      }
      break;
    case 'delete':
      if (confirm('Are you sure you want to delete this user?')) {
        try {
          await userStore.deleteUser(user.id);
          toast.success('User deleted successfully');
        } catch (error) {
          toast.error('Failed to delete user');
        }
      }
      break;
  }
};

const applyFilters = () => {
  // Filters are applied reactively through computed property
};

const clearFilters = () => {
  filters.role = '';
};

const refreshData = async () => {
  try {
    await userStore.fetchUsers();
    toast.success('Data refreshed successfully');
  } catch (error) {
    toast.error('Failed to refresh data');
  }
};

const exportData = () => {
  // Create CSV content
  const headers = ['ID', 'Username', 'Full Name', 'Email', 'Role', 'Status', 'Created At'];
  const csvContent = [
    headers.join(','),
    ...filteredUsers.value.map(user => [
      user.id,
      user.username,
      user.fullName,
      user.email,
      user.role,
      user.active ? 'Active' : 'Inactive',
      new Date(user.createdAt).toLocaleDateString()
    ].join(','))
  ].join('\n');

  // Download CSV
  const blob = new Blob([csvContent], { type: 'text/csv' });
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = `users-${new Date().toISOString().split('T')[0]}.csv`;
  link.click();
  window.URL.revokeObjectURL(url);
  
  toast.success('Users data exported successfully');
};

onMounted(async () => {
  try {
    await userStore.fetchUsers();
  } catch (error) {
    toast.error('Failed to load users');
  }
});
</script>
