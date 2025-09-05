import { createApp } from 'vue';
import { createRouter, createWebHistory } from 'vue-router';
import { createPinia } from 'pinia';
import Toast from 'vue-toastification';
import 'vue-toastification/dist/index.css';
import './assets/styles/main.css';

import App from './App.vue';
import { useAuthStore } from './stores/auth';
import type { UserRole } from './types';

// Import pages
import LoginPage from './pages/LoginPage.vue';
import DashboardPage from './pages/DashboardPage.vue';
import CarsPage from './pages/CarsPage.vue';
import CarModelsPage from './pages/CarModelsPage.vue';
import OrdersPage from './pages/OrdersPage.vue';
import UsersPage from './pages/UsersPage.vue';
import NotFoundPage from './pages/NotFoundPage.vue';

// Import components
import Layout from './components/Layout.vue';

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: LoginPage,
    meta: { requiresAuth: false }
  },
  {
    path: '/',
    component: Layout,
    meta: { requiresAuth: true },
    children: [
      {
        path: '',
        name: 'Dashboard',
        component: DashboardPage,
        meta: { requiresAuth: true }
      },
      {
        path: '/cars',
        name: 'Cars',
        component: CarsPage,
        meta: { requiresAuth: true }
      },
      {
        path: '/car-models',
        name: 'CarModels',
        component: CarModelsPage,
        meta: { requiresAuth: true }
      },
      {
        path: '/orders',
        name: 'Orders',
        component: OrdersPage,
        meta: { requiresAuth: true }
      },
      {
        path: '/users',
        name: 'Users',
        component: UsersPage,
        meta: { requiresAuth: true, requiredRoles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: NotFoundPage
  }
];

const router = createRouter({
  history: createWebHistory(),
  routes
});

const pinia = createPinia();

// Navigation guard
router.beforeEach(async (to, from, next) => {
  const authStore = useAuthStore();
  
  // Initialize auth state if not already done
  if (!authStore.isAuthenticated) {
    authStore.initializeAuth();
  }

  const requiresAuth = to.matched.some(record => record.meta.requiresAuth);
  const requiredRoles = to.meta.requiredRoles as UserRole[];

  if (requiresAuth && !authStore.isAuthenticated) {
    next('/login');
  } else if (requiredRoles && !authStore.hasPermission(requiredRoles)) {
    next('/');
  } else if (to.path === '/login' && authStore.isAuthenticated) {
    next('/');
  } else {
    next();
  }
});

const app = createApp(App);

app.use(pinia);
app.use(router);
app.use(Toast, {
  position: 'top-right',
  timeout: 3000,
  closeOnClick: true,
  pauseOnFocusLoss: true,
  pauseOnHover: true,
  draggable: true,
  draggablePercent: 0.6,
  showCloseButtonOnHover: false,
  hideProgressBar: false,
  closeButton: 'button',
  icon: true,
  rtl: false
});

app.mount('#app');
