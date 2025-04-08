import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '@/views/HomeView.vue'
import RegisterView from '@/views/RegisterView.vue'
import LoginView from '@/views/LoginView.vue'
import NewItemView from '@/views/NewItemView.vue'
import MessageView from '@/views/MessageView.vue'
import UserProfileView from '@/views/UserProfileView.vue'
import CategoryItemView from '@/views/CategoryItemView.vue'
import ItemView from '@/views/ItemView.vue'
import MapView from '@/views/MapView.vue'
import AdminView from "@/views/AdminView.vue";
import { useAuthStore } from "@/stores/auth.ts";
import PaymentView from '@/views/PaymentView.vue'


const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/home',
      name: 'home',
      component: HomeView,
      meta: { requiresAuth: false },
    },
    {
      path: '/user/posts',
      name: 'AllUserPosts',
      component: () => import('@/views/AllUserPostsView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/new-item',
      name: 'new-item',
      component: NewItemView,
      meta: { requiresAuth: true },
    },
    {
      path: '/message',
      name: 'message',
      component: MessageView,
      meta: { requiresAuth: true },
    },
    {
      path: '/user-profile',
      name: 'user-profile',
      component: UserProfileView,
      meta: { requiresAuth: true },
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView,
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView,
    },
    {
      path: '/category/:slug',
      name: 'CategoryItemView',
      component: CategoryItemView
    },
    {
      path: '/item/:id',
      name: 'ItemView',
      component: ItemView,
      meta: { requiresAuth: true }
    },
    {
      path: '/map',
      name : 'map',
      component: MapView,
    },
    {
    path: '/admin',
    name: 'admin',
    component: AdminView
    },
    {
      path: '/payment/:itemId',
      name: 'payment',
      component: PaymentView,
    }
  ]
})

router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  if (to.meta.requiresAuth && !authStore.token) {
    alert('You must be logged in to access this page');

    next("/login");
  } else {
    next();
  }
});

export default router
