import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { CarModel, CreateCarModelRequest, CarModelSearchFilters } from '@/types';
import { CarCategory } from '@/types';
import { apiService } from '@/services/api';

export const useCarModelStore = defineStore('carModels', () => {
  const carModels = ref<CarModel[]>([]);
  const isLoading = ref(false);
  const error = ref<string | null>(null);

  const fetchCarModels = async () => {
    isLoading.value = true;
    error.value = null;
    try {
      carModels.value = await apiService.getCarModels();
    } catch (err) {
      error.value = 'Failed to fetch car models';
      throw err;
    } finally {
      isLoading.value = false;
    }
  };

  const fetchCarModelById = async (id: number): Promise<CarModel> => {
    isLoading.value = true;
    try {
      return await apiService.getCarModelById(id);
    } finally {
      isLoading.value = false;
    }
  };

  const createCarModel = async (modelData: CreateCarModelRequest): Promise<CarModel> => {
    isLoading.value = true;
    try {
      const newModel = await apiService.createCarModel(modelData);
      carModels.value.push(newModel);
      return newModel;
    } finally {
      isLoading.value = false;
    }
  };

  const updateCarModel = async (id: number, modelData: CreateCarModelRequest): Promise<CarModel> => {
    isLoading.value = true;
    try {
      const updatedModel = await apiService.updateCarModel(id, modelData);
      const index = carModels.value.findIndex(model => model.id === id);
      if (index !== -1) {
        carModels.value[index] = updatedModel;
      }
      return updatedModel;
    } finally {
      isLoading.value = false;
    }
  };

  const deleteCarModel = async (id: number): Promise<void> => {
    isLoading.value = true;
    try {
      await apiService.deleteCarModel(id);
      carModels.value = carModels.value.filter(model => model.id !== id);
    } finally {
      isLoading.value = false;
    }
  };

  const toggleCarModelStatus = async (id: number): Promise<CarModel> => {
    isLoading.value = true;
    try {
      const updatedModel = await apiService.toggleCarModelStatus(id);
      const index = carModels.value.findIndex(model => model.id === id);
      if (index !== -1) {
        carModels.value[index] = updatedModel;
      }
      return updatedModel;
    } finally {
      isLoading.value = false;
    }
  };

  const getCarModelsByCategory = async (category: CarCategory): Promise<CarModel[]> => {
    isLoading.value = true;
    try {
      return await apiService.getCarModelsByCategory(category);
    } finally {
      isLoading.value = false;
    }
  };

  const getActiveCarModels = async (): Promise<CarModel[]> => {
    isLoading.value = true;
    try {
      return await apiService.getActiveCarModels();
    } finally {
      isLoading.value = false;
    }
  };

  const searchCarModels = async (filters: CarModelSearchFilters): Promise<CarModel[]> => {
    isLoading.value = true;
    try {
      return await apiService.searchCarModels(filters);
    } finally {
      isLoading.value = false;
    }
  };

  return {
    carModels,
    isLoading,
    error,
    fetchCarModels,
    fetchCarModelById,
    createCarModel,
    updateCarModel,
    deleteCarModel,
    toggleCarModelStatus,
    getCarModelsByCategory,
    getActiveCarModels,
    searchCarModels
  };
});
