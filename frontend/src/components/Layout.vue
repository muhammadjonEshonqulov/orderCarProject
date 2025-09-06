<template>
  <div class="min-h-screen bg-gray-50">
    <!-- Mobile overlay -->
    <div
        v-if="sidebarOpen"
        class="fixed inset-0 z-40 bg-gray-600 bg-opacity-75 lg:hidden"
        @click="toggleSidebar"
    ></div>
    
    <!-- Sidebar -->
    <div
        class="fixed inset-y-0 z-50 bg-white shadow-lg transition-all duration-300 ease-in-out"
        :class="sidebarOpen ? 'left-0 w-64' : '-left-64 lg:left-4 lg:w-16'"
    >
      <div class="flex items-center h-16 border-b border-gray-200" :class="sidebarOpen ? 'justify-between px-6' : 'justify-center px-3'">
        <h1 v-if="sidebarOpen" class="text-xl font-bold text-gray-900">OrderCar</h1>
        <button
            @click="toggleSidebar"
            class="p-2 rounded-md hover:bg-gray-100 transition-colors"
        >
          <X v-if="sidebarOpen" class="w-5 h-5 text-gray-600"/>
          <Menu v-else class="w-5 h-5 text-gray-600"/>
        </button>
      </div>

      <nav class="mt-6 px-3">
        <div class="space-y-1">
          <router-link
              v-for="item in navigationItems"
              :key="item.name"
              :to="item.href"
              class="group flex items-center px-3 py-2 text-sm font-medium rounded-md transition-colors duration-200"
              :class="[
              $route.path === item.href
                ? 'bg-blue-50 text-blue-700 border-r-2 border-blue-700'
                : 'text-gray-600 hover:bg-gray-50 hover:text-gray-900'
            ]"
          >
            <component :is="item.icon" class="h-5 w-5 flex-shrink-0" :class="sidebarOpen ? 'mr-3' : 'mx-auto'"/>
            <span v-if="sidebarOpen" class="truncate">{{ item.name }}</span>
            <span v-else class="sr-only">{{ item.name }}</span>
          </router-link>
        </div>
      </nav>
    </div>

    <!-- Main content -->
    <div class="transition-all duration-300 ease-in-out" :class="sidebarOpen ? 'lg:pl-64' : 'lg:pl-20'">
      <!-- Top navigation -->
      <div class="sticky top-0 z-40 bg-white shadow-sm border-b border-gray-200">
        <div class="flex items-center justify-between h-16 px-4 sm:px-6 lg:px-8">
          <div class="flex items-center">
            <!-- Mobile menu button -->
            <button
                @click="toggleSidebar"
                class="lg:hidden p-2 rounded-md hover:bg-gray-100 transition-colors mr-3"
            >
              <Menu class="w-5 h-5 text-gray-600"/>
            </button>
            <h2 class="text-lg font-semibold text-gray-900">{{ currentPageTitle }}</h2>
          </div>

          <div class="flex items-center space-x-4">
            <!-- User menu -->
            <div class="relative">
              <button
                  @click="toggleUserMenu"
                  class="flex items-center space-x-3 text-sm rounded-full focus:outline-none focus:ring-2 focus:ring-blue-500"
              >
                <div class="h-8 w-8 bg-blue-500 rounded-full flex items-center justify-center">
                  <span class="text-white font-medium text-sm">
                    {{ userInitials }}
                  </span>
                </div>
                <span class="hidden sm:block text-gray-700">{{ authStore.user?.fullName }}</span>
                <ChevronDown class="h-4 w-4 text-gray-500"/>
              </button>

              <!-- User dropdown -->
              <div
                  v-if="userMenuOpen"
                  class="absolute right-0 mt-2 w-48 bg-white rounded-md shadow-lg py-1 z-50"
              >
                <div class="px-4 py-2 text-sm text-gray-500 border-b">
                  {{ authStore.user?.email }}
                </div>
                <button
                    @click="logout"
                    class="block w-full text-left px-4 py-2 text-sm text-gray-700 hover:bg-gray-100"
                >
                  Logout
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Page content -->
      <main class="p-4 sm:p-6 lg:p-8">
        <router-view/>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import {ref, computed, onMounted, onUnmounted} from 'vue';
import {useRouter, useRoute} from 'vue-router';
import {useAuthStore} from '@/stores/auth';
import {
  Home,
  Car,
  Package,
  ShoppingCart,
  Users,
  ChevronDown,
  Menu,
  X
} from 'lucide-vue-next';

const router = useRouter();
const route = useRoute();
const authStore = useAuthStore();

// Sidebar state - closed by default on mobile, open on desktop
const sidebarOpen = ref(false);

const toggleSidebar = () => {
  sidebarOpen.value = !sidebarOpen.value;
};

// Handle responsive behavior
const handleResize = () => {
  if (typeof window !== 'undefined' && window.innerWidth >= 1024) { // lg breakpoint
    sidebarOpen.value = true;
  } else {
    sidebarOpen.value = false;
  }
};

const userMenuOpen = ref(false);

const navigationItems = computed(() => {
  const items = [
    {name: 'Dashboard', href: '/', icon: Home},
    {name: 'Cars', href: '/cars', icon: Car},
    {name: 'Car Models', href: '/car-models', icon: Package},
    {name: 'Orders', href: '/orders', icon: ShoppingCart},
  ];

  if (authStore.isAdmin) {
    items.push({name: 'Users', href: '/users', icon: Users});
  }

  return items;
});

const currentPageTitle = computed(() => {
  const currentItem = navigationItems.value.find(item => item.href === route.path);
  return currentItem?.name || 'Dashboard';
});

const userInitials = computed(() => {
  if (!authStore.user?.fullName) return 'U';
  return authStore.user.fullName
      .split(' ')
      .map(name => name.charAt(0))
      .join('')
      .toUpperCase()
      .slice(0, 2);
});

const toggleUserMenu = () => {
  userMenuOpen.value = !userMenuOpen.value;
};

const logout = () => {
  authStore.logout();
  router.push('/login');
};

// Close menus when clicking outside
const handleClickOutside = (event: Event) => {
  const target = event.target as HTMLElement;
  if (target && !target.closest('.relative')) {
    userMenuOpen.value = false;
  }
};

onMounted(() => {
  if (typeof document !== 'undefined') {
    document.addEventListener('click', handleClickOutside);
  }
  if (typeof window !== 'undefined') {
    window.addEventListener('resize', handleResize);
    handleResize(); // Set initial state based on screen size
  }
});

onUnmounted(() => {
  if (typeof document !== 'undefined') {
    document.removeEventListener('click', handleClickOutside);
  }
  if (typeof window !== 'undefined') {
    window.removeEventListener('resize', handleResize);
  }
});
</script>
