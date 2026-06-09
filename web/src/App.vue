<script setup lang="ts">
import { Bell, Compass, Home, LogOut, MapPin, MessageSquare, Plus, Search, UserRound } from 'lucide-vue-next'
import { computed, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { unreadCount } from '@/api/tastenote'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const searchText = ref(typeof route.query.keyword === 'string' ? route.query.keyword : '')
const notificationUnread = ref(0)

const profilePath = computed(() => (auth.user ? `/users/${auth.user.id}` : '/login'))
const avatarUrl = computed(() => auth.user?.avatarUrl || '')
const avatarName = computed(() => auth.user?.nickname || '我的主页')
const notificationBadgeLabel = computed(() => (notificationUnread.value > 99 ? '99+' : String(notificationUnread.value)))

function submitSearch() {
  const keyword = searchText.value.trim()
  router.push({ name: 'search', query: keyword ? { keyword } : undefined })
}

async function loadNotificationUnread() {
  if (!auth.isLoggedIn) {
    notificationUnread.value = 0
    return
  }
  try {
    notificationUnread.value = (await unreadCount()).unreadCount
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

function logout() {
  auth.logout()
  notificationUnread.value = 0
  router.push('/')
}

onMounted(loadNotificationUnread)
watch(() => [auth.isLoggedIn, route.fullPath], loadNotificationUnread)
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <RouterLink class="brand" to="/">
        TasteNote
      </RouterLink>

      <nav class="nav-links" aria-label="主导航">
        <RouterLink to="/">探索</RouterLink>
        <RouterLink to="/search?keyword=热门">热门</RouterLink>
      </nav>

      <form class="top-search" role="search" @submit.prevent="submitSearch">
        <Search :size="22" />
        <input v-model="searchText" aria-label="搜索" placeholder="搜索探店、餐厅..." />
      </form>

      <button class="location-button" type="button">
        <MapPin :size="18" />
        伦敦
      </button>

      <div class="topbar-actions">
        <RouterLink class="primary-action" to="/publish" aria-label="发布笔记">
          <Plus :size="20" />
          发布
        </RouterLink>
        <RouterLink class="icon-action" to="/notifications" aria-label="消息通知">
          <MessageSquare :size="23" />
        </RouterLink>
        <RouterLink :class="['icon-action', { 'has-dot': notificationUnread > 0 }]" to="/notifications" aria-label="通知">
          <Bell :size="23" />
          <span v-if="notificationUnread > 0" class="notification-badge">{{ notificationBadgeLabel }}</span>
        </RouterLink>
        <RouterLink v-if="auth.isLoggedIn" class="avatar-link" :to="profilePath" aria-label="个人主页">
          <img v-if="avatarUrl" :src="avatarUrl" :alt="avatarName" />
          <UserRound v-else :size="22" />
        </RouterLink>
        <RouterLink v-else class="login-action" to="/login" aria-label="登录">
          <UserRound :size="20" />
          登录
        </RouterLink>
        <button v-if="auth.isLoggedIn" class="icon-action desktop-only" type="button" aria-label="退出登录" @click="logout">
          <LogOut :size="21" />
        </button>
      </div>
    </header>

    <main class="app-main">
      <RouterView />
    </main>

    <footer class="site-footer">
      <div>
        <strong>TasteNote</strong>
        <span>© 2024 TasteNote. 保留所有权利。</span>
      </div>
      <nav aria-label="页脚导航">
        <a href="#">关于我们</a>
        <a href="#">隐私政策</a>
        <a href="#">服务条款</a>
        <a href="#">帮助支持</a>
      </nav>
    </footer>

    <nav class="mobile-tabbar" aria-label="移动端导航">
      <RouterLink to="/">
        <Home :size="21" />
        探索
      </RouterLink>
      <RouterLink to="/search">
        <Search :size="21" />
        搜索
      </RouterLink>
      <RouterLink to="/publish">
        <Plus :size="21" />
        发布
      </RouterLink>
      <RouterLink to="/notifications">
        <Bell :size="21" />
        消息
      </RouterLink>
      <RouterLink :to="profilePath">
        <Compass :size="21" />
        我的
      </RouterLink>
    </nav>
  </div>
</template>
