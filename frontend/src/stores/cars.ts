import { defineStore } from 'pinia';
import { ref } from 'vue';
import type { Car, CreateCarRequest, CarSearchFilters, CarStatus } from '@/types';
import { CarColor } from '@/types';
import { apiService } from '@/services/api';

export const useCarStore = defineStore('cars', () => {
  const cars = ref<Car[]>([]);
  const isLoading = ref(false);
  const error = ref<string | null>(null);

  const fetchCars = async () => {
    isLoading.value = true;
    error.value = null;
    try {
      cars.value = await apiService.getCars();
    } catch (err) {
      error.value = 'Failed to fetch cars';
      throw err;
    } finally {
      isLoading.value = false;
    }
  };

  const fetchCarById = async (id: number): Promise<Car> => {
    isLoading.value = true;
    try {
      return await apiService.getCarById(id);
    } finally {
      isLoading.value = false;
    }
  };

  const createCar = async (carData: CreateCarRequest): Promise<Car> => {
    isLoading.value = true;
    try {
      const newCar = await apiService.createCar(carData);
      cars.value.push(newCar);
      return newCar;
    } finally {
      isLoading.value = false;
    }
  };

  const updateCar = async (id: number, carData: CreateCarRequest): Promise<Car> => {
    isLoading.value = true;
    try {
      const updatedCar = await apiService.updateCar(id, carData);
      const index = cars.value.findIndex(car => car.id === id);
      if (index !== -1) {
        cars.value[index] = updatedCar;
      }
      return updatedCar;
    } finally {
      isLoading.value = false;
    }
  };

  const deleteCar = async (id: number): Promise<void> => {
    isLoading.value = true;
    try {
      await apiService.deleteCar(id);
      cars.value = cars.value.filter(car => car.id !== id);
    } finally {
      isLoading.value = false;
    }
  };

  const updateCarStatus = async (id: number, status: CarStatus): Promise<Car> => {
    isLoading.value = true;
    try {
      const updatedCar = await apiService.updateCarStatus(id, status);
      const index = cars.value.findIndex(car => car.id === id);
      if (index !== -1) {
        cars.value[index] = updatedCar;
      }
      return updatedCar;
    } finally {
      isLoading.value = false;
    }
  };

  const searchCars = async (filters: CarSearchFilters): Promise<Car[]> => {
    isLoading.value = true;
    try {
      return await apiService.searchCars(filters);
    } finally {
      isLoading.value = false;
    }
  };

  const getAvailableCars = async (): Promise<Car[]> => {
    isLoading.value = true;
    try {
      return await apiService.getAvailableCars();
    } finally {
      isLoading.value = false;
    }
  };

  const getCarsByModel = async (modelId: number): Promise<Car[]> => {
    isLoading.value = true;
    try {
      return await apiService.getCarsByModel(modelId);
    } finally {
      isLoading.value = false;
    }
  };

  return {
    cars,
    isLoading,
    error,
    fetchCars,
    fetchCarById,
    createCar,
    updateCar,
    deleteCar,
    updateCarStatus,
    searchCars,
    getAvailableCars,
    getCarsByModel
  };
});
