<template>
  <div class="card">
    <div v-if="title" class="card-header">
      <h3 class="card-title">{{ title }}</h3>
      <p v-if="description" class="card-description">{{ description }}</p>
    </div>
    
    <div class="card-content p-0">
      <div class="overflow-x-auto">
        <table class="min-w-full divide-y divide-gray-200">
          <thead class="bg-gray-50">
            <tr>
              <th
                v-for="column in columns"
                :key="column.key"
                :class="[
                  'px-3 sm:px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider',
                  column.width ? `w-${column.width}` : ''
                ]"
              >
                <div class="flex items-center space-x-1">
                  <span>{{ column.label }}</span>
                  <button
                    v-if="column.sortable"
                    @click="handleSort(column.key)"
                    class="text-gray-400 hover:text-gray-600"
                  >
                    <ArrowUpDown class="h-4 w-4" />
                  </button>
                </div>
              </th>
              <th v-if="actions.length > 0" class="px-3 sm:px-6 py-3 text-right text-xs font-medium text-gray-500 uppercase tracking-wider">
                Actions
              </th>
            </tr>
          </thead>
          <tbody class="bg-white divide-y divide-gray-200">
            <tr v-if="loading" class="animate-pulse">
              <td :colspan="columns.length + (actions.length > 0 ? 1 : 0)" class="px-3 sm:px-6 py-4">
                <div class="flex items-center justify-center">
                  <Loader2 class="h-6 w-6 animate-spin text-blue-500" />
                  <span class="ml-2 text-gray-500">Loading...</span>
                </div>
              </td>
            </tr>
            <tr v-else-if="data.length === 0">
              <td :colspan="columns.length + (actions.length > 0 ? 1 : 0)" class="px-3 sm:px-6 py-4 text-center text-gray-500">
                No data available
              </td>
            </tr>
            <tr
              v-else
              v-for="(item, index) in data"
              :key="getRowKey(item, index)"
              class="hover:bg-gray-50"
            >
              <td
                v-for="column in columns"
                :key="column.key"
                class="px-3 sm:px-6 py-4 whitespace-nowrap text-sm text-gray-900"
              >
                <slot
                  :name="`cell-${column.key}`"
                  :item="item"
                  :value="getNestedValue(item, column.key)"
                >
                  {{ formatValue(getNestedValue(item, column.key), column.key) }}
                </slot>
              </td>
              <td v-if="actions.length > 0" class="px-3 sm:px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                <div class="flex items-center justify-end space-x-1 sm:space-x-2">
                  <button
                    v-for="action in actions"
                    :key="action.key"
                    @click="handleAction(action.key, item)"
                    :class="action.classes"
                    :disabled="action.disabled?.(item)"
                  >
                    <component v-if="action.icon" :is="action.icon" class="h-4 w-4" />
                    <span v-if="action.label">{{ action.label }}</span>
                  </button>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
      
      <!-- Pagination -->
      <div v-if="pagination && pagination.total > pagination.size" class="px-3 sm:px-6 py-4 border-t border-gray-200">
        <div class="flex flex-col sm:flex-row items-center justify-between gap-4">
          <div class="text-sm text-gray-700 text-center sm:text-left">
            Showing {{ (pagination.page * pagination.size) + 1 }} to 
            {{ Math.min((pagination.page + 1) * pagination.size, pagination.total) }} of 
            {{ pagination.total }} results
          </div>
          <div class="flex items-center space-x-2">
            <Button
              variant="outline"
              size="sm"
              :disabled="pagination.page === 0"
              @click="$emit('page-change', pagination.page - 1)"
            >
              Previous
            </Button>
            <span class="text-sm text-gray-700">
              Page {{ pagination.page + 1 }} of {{ Math.ceil(pagination.total / pagination.size) }}
            </span>
            <Button
              variant="outline"
              size="sm"
              :disabled="pagination.page >= Math.ceil(pagination.total / pagination.size) - 1"
              @click="$emit('page-change', pagination.page + 1)"
            >
              Next
            </Button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { ArrowUpDown, Loader2 } from 'lucide-vue-next';
import Button from './Button.vue';

interface Column {
  key: string;
  label: string;
  sortable?: boolean;
  width?: string;
}

interface Action {
  key: string;
  label?: string;
  icon?: any;
  classes?: string;
  disabled?: (item: any) => boolean;
}

interface PaginationConfig {
  page: number;
  size: number;
  total: number;
}

interface Props {
  title?: string;
  description?: string;
  columns: Column[];
  data: any[];
  actions?: Action[];
  loading?: boolean;
  pagination?: PaginationConfig;
  getRowKey?: (item: any, index: number) => string | number;
}

const props = withDefaults(defineProps<Props>(), {
  actions: () => [],
  loading: false,
  getRowKey: (item: any, index: number) => item.id || index
});

const emit = defineEmits<{
  'action-click': [action: string, item: any];
  'sort-change': [field: string, direction: 'asc' | 'desc'];
  'page-change': [page: number];
}>();

const getNestedValue = (obj: any, path: string): any => {
  return path.split('.').reduce((current, key) => current?.[key], obj);
};

const formatValue = (value: any, key: string): string => {
  if (value === null || value === undefined) return '';
  
  if (typeof value === 'boolean') {
    return value ? 'Yes' : 'No';
  }
  
  if (typeof value === 'object' && value !== null && value.name) {
    return value.name;
  }
  
  if (key.includes('Date') || key.includes('date')) {
    try {
      return new Date(value).toLocaleDateString();
    } catch {
      return '';
    }
  }
  
  if (key.includes('price') || key.includes('amount')) {
    try {
      const numValue = Number(value);
      if (!Number.isFinite(numValue)) return '—';
      return new Intl.NumberFormat('en-US', {
        style: 'currency',
        currency: 'USD'
      }).format(numValue);
    } catch {
      return '—';
    }
  }
  
  return String(value);
};

const handleAction = (actionKey: string, item: any) => {
  emit('action-click', actionKey, item);
};

const handleSort = (field: string) => {
  // This would need to be implemented based on your sorting logic
  emit('sort-change', field, 'asc');
};
</script>
