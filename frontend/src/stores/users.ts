import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { User, CreateUserRequest } from '@/types';
import { UserRole } from '@/types';
import { apiService } from '@/services/api';

export const useUserStore = defineStore('users', () => {
  const users = ref<User[]>([]);
  const isLoading = ref(false);
  const error = ref<string | null>(null);

  const fetchUsers = async () => {
    isLoading.value = true;
    error.value = null;
    try {
      users.value = await apiService.getUsers();
    } catch (err) {
      error.value = 'Failed to fetch users';
      throw err;
    } finally {
      isLoading.value = false;
    }
  };

  const fetchUserById = async (id: number): Promise<User> => {
    isLoading.value = true;
    try {
      return await apiService.getUserById(id);
    } finally {
      isLoading.value = false;
    }
  };

  const createUser = async (userData: CreateUserRequest): Promise<User> => {
    isLoading.value = true;
    try {
      const newUser = await apiService.createUser(userData);
      users.value.push(newUser);
      return newUser;
    } finally {
      isLoading.value = false;
    }
  };

  const updateUser = async (id: number, userData: CreateUserRequest): Promise<User> => {
    isLoading.value = true;
    try {
      const updatedUser = await apiService.updateUser(id, userData);
      const index = users.value.findIndex(user => user.id === id);
      if (index !== -1) {
        users.value[index] = updatedUser;
      }
      return updatedUser;
    } finally {
      isLoading.value = false;
    }
  };

  const deleteUser = async (id: number): Promise<void> => {
    isLoading.value = true;
    try {
      await apiService.deleteUser(id);
      users.value = users.value.filter(user => user.id !== id);
    } finally {
      isLoading.value = false;
    }
  };

  const toggleUserStatus = async (id: number): Promise<User> => {
    isLoading.value = true;
    try {
      const updatedUser = await apiService.toggleUserStatus(id);
      const index = users.value.findIndex(user => user.id === id);
      if (index !== -1) {
        users.value[index] = updatedUser;
      }
      return updatedUser;
    } finally {
      isLoading.value = false;
    }
  };

  const getUsersByRole = async (role: UserRole): Promise<User[]> => {
    isLoading.value = true;
    try {
      return await apiService.getUsersByRole(role);
    } finally {
      isLoading.value = false;
    }
  };

  return {
    users,
    isLoading,
    error,
    fetchUsers,
    fetchUserById,
    createUser,
    updateUser,
    deleteUser,
    toggleUserStatus,
    getUsersByRole
  };
});
