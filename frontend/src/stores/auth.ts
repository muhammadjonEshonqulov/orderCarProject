import { defineStore } from 'pinia';
import { ref, computed } from 'vue';
import type { User, AuthResponse } from '@/types';
import { UserRole } from '@/types';
import { apiService } from '@/services/api';

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null);
  const token = ref<string | null>(null);
  const isLoading = ref(false);

  const isAuthenticated = computed(() => !!token.value && !!user.value);
  const isAdmin = computed(() => user.value?.role === 'ADMIN');
  const isManager = computed(() => user.value?.role === 'MANAGER' || isAdmin.value);
  const isOperator = computed(() => ['ADMIN', 'MANAGER', 'OPERATOR'].includes(user.value?.role || ''));

  const login = async (username: string, password: string): Promise<AuthResponse> => {
    isLoading.value = true;
    try {
      const response = await apiService.login({ username, password });
      
      token.value = response.token;
      user.value = {
        id: response.id,
        username: response.username,
        fullName: response.fullName,
        email: response.email,
        role: response.role as UserRole,
        active: true,
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString()
      };

      localStorage.setItem('auth_token', response.token);
      localStorage.setItem('user', JSON.stringify(user.value));
      
      return response;
    } finally {
      isLoading.value = false;
    }
  };

  const logout = () => {
    user.value = null;
    token.value = null;
    localStorage.removeItem('auth_token');
    localStorage.removeItem('user');
  };

  const initializeAuth = () => {
    const storedToken = localStorage.getItem('auth_token');
    const storedUser = localStorage.getItem('user');
    
    if (storedToken && storedUser) {
      token.value = storedToken;
      user.value = JSON.parse(storedUser);
    }
  };

  const hasPermission = (requiredRoles: UserRole[]): boolean => {
    if (!user.value) return false;
    return requiredRoles.includes(user.value.role);
  };

  return {
    user,
    token,
    isLoading,
    isAuthenticated,
    isAdmin,
    isManager,
    isOperator,
    login,
    logout,
    initializeAuth,
    hasPermission
  };
});
