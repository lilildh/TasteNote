import { createRouter, createWebHistory, type RouteRecordRaw } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import HomePage from '@/pages/HomePage.vue'
import SearchPage from '@/pages/SearchPage.vue'
import LoginPage from '@/pages/LoginPage.vue'
import PublishPage from '@/pages/PublishPage.vue'
import NoteDetailPage from '@/pages/NoteDetailPage.vue'
import ProfilePage from '@/pages/ProfilePage.vue'
import NotificationsPage from '@/pages/NotificationsPage.vue'

export const routes: RouteRecordRaw[] = [
  { path: '/', name: 'home', component: HomePage },
  { path: '/search', name: 'search', component: SearchPage },
  { path: '/login', name: 'login', component: LoginPage },
  { path: '/publish', name: 'publish', component: PublishPage, meta: { requiresAuth: true } },
  { path: '/notes/:id', name: 'note-detail', component: NoteDetailPage, props: true },
  { path: '/users/:id', name: 'profile', component: ProfilePage, props: true },
  { path: '/notifications', name: 'notifications', component: NotificationsPage, meta: { requiresAuth: true } }
]

export const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  return true
})
