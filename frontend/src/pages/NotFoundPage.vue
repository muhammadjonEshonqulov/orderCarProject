<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50">
    <div class="text-center">
      <div class="mx-auto h-24 w-24 bg-gray-200 rounded-full flex items-center justify-center mb-6">
        <AlertTriangle class="h-12 w-12 text-gray-400" />
      </div>
      <h1 class="text-6xl font-bold text-gray-900 mb-4">404</h1>
      <h2 class="text-2xl font-semibold text-gray-700 mb-4">Page Not Found</h2>
      <p class="text-gray-500 mb-8 max-w-md mx-auto">
        The page you're looking for doesn't exist or has been moved.
      </p>
      <Button @click="$router.push('/')" icon="Home">
        Go Back Home
      </Button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { AlertTriangle, Home } from 'lucide-vue-next';
import Button from '@/components/ui/Button.vue';
</script>
