import { describe, expect, it, beforeEach } from 'vitest'
import { routes } from '../src/router'
import { authHeaderValue } from '../src/api/client'
import apiSource from '../src/api/tastenote.ts?raw'
import appSource from '../src/App.vue?raw'
import homeSource from '../src/pages/HomePage.vue?raw'
import searchSource from '../src/pages/SearchPage.vue?raw'
import detailSource from '../src/pages/NoteDetailPage.vue?raw'
import profileSource from '../src/pages/ProfilePage.vue?raw'
import publishSource from '../src/pages/PublishPage.vue?raw'
import notificationsSource from '../src/pages/NotificationsPage.vue?raw'

describe('TasteNote frontend smoke checks', () => {
  beforeEach(() => {
    window.localStorage.clear()
  })

  it('declares all product-loop routes', () => {
    expect(routes.map((route) => route.path)).toEqual([
      '/',
      '/search',
      '/login',
      '/publish',
      '/notes/:id',
      '/users/:id',
      '/notifications'
    ])
  })

  it('protects write and notification workflows', () => {
    const protectedRoutes = routes.filter((route) => route.meta?.requiresAuth).map((route) => route.path)
    expect(protectedRoutes).toEqual(['/publish', '/notifications'])
  })

  it('exposes prototype navigation actions in the app shell', async () => {
    expect(appSource).toContain('aria-label="搜索"')
    expect(appSource).toContain('aria-label="发布笔记"')
    expect(appSource).toContain('aria-label="消息通知"')
    expect(appSource).toContain('aria-label="个人主页"')
  })

  it('uses personal food-sharing language instead of chef or recipe labels', () => {
    expect(appSource).toContain('搜索探店、餐厅...')
    expect(appSource).not.toContain('厨师')
    expect(appSource).not.toContain('食谱')
  })

  it('does not show a prototype avatar when signed out', () => {
    expect(appSource).toContain("auth.user ? `/users/${auth.user.id}` : '/login'")
    expect(appSource).toContain('v-if="auth.isLoggedIn" class="avatar-link"')
    expect(appSource).toContain('aria-label="登录"')
    expect(appSource).not.toContain('users.chef.avatarUrl')
  })

  it('does not render local prototype data as product content', () => {
    const productSources = [homeSource, searchSource, detailSource, profileSource, publishSource, notificationsSource]

    for (const source of productSources) {
      expect(source).not.toContain('@/data/prototype')
      expect(source).not.toMatch(/\b9[0-9]{3}\b/)
    }
  })

  it('loads distinct feeds when switching home tabs', () => {
    expect(homeSource).toContain("import { homeFeed, listNotes } from '@/api/tastenote'")
    expect(homeSource).toContain('homeFeed(1, 24)')
    expect(homeSource).toContain("sort: tab === 'hot' ? 'hot' : 'newest'")
    expect(homeSource).toContain("switchTab('explore')")
    expect(homeSource).toContain("switchTab('hot')")
  })

  it('filters the home feed by selected city', () => {
    expect(homeSource).toContain('selectedCity')
    expect(homeSource).toContain('cityOptions')
    expect(homeSource).toContain('selectCity(city)')
    expect(homeSource).toContain('city: selectedCity.value || undefined')
  })

  it('allows custom publish tags to be added to the payload', () => {
    expect(publishSource).toContain('customTagInput')
    expect(publishSource).toContain('addCustomTag')
    expect(publishSource).toContain('@keyup.enter="addCustomTag"')
    expect(publishSource).toContain('tags: selectedTags.value')
  })

  it('saves profile edits through the authenticated user API', () => {
    expect(apiSource).toContain('updateProfile')
    expect(apiSource).toContain("apiClient.patch('/api/users/me'")
    expect(profileSource).toContain('editProfileOpen')
    expect(profileSource).toContain('saveProfile')
    expect(profileSource).toContain('updateProfile')
    expect(profileSource).toContain('auth.user.id === profile.value.id')
  })

  it('lets users inspect followers and following from profile metrics', () => {
    expect(apiSource).toContain('listFollowers')
    expect(apiSource).toContain('listFollowing')
    expect(apiSource).toContain('/api/follows/users/${userId}/followers')
    expect(apiSource).toContain('/api/follows/users/${userId}/following')
    expect(profileSource).toContain('openRelations')
    expect(profileSource).toContain('relationUsers')
    expect(profileSource).toContain('@click="openRelations(\'followers\')"')
    expect(profileSource).toContain('@click="openRelations(\'following\')"')
  })

  it('uploads profile avatars instead of requiring manual URLs only', () => {
    expect(profileSource).toContain('uploadImage')
    expect(profileSource).toContain('uploadAvatar')
    expect(profileSource).toContain('type="file"')
    expect(profileSource).toContain('accept="image/*"')
    expect(profileSource).toContain("uploadImage(file, 'avatar')")
    expect(profileSource).toContain('profileForm.avatarUrl = stored.url')
    expect(profileSource).toContain('profileForm.avatarObjectKey = stored.objectKey')
    expect(profileSource).toContain('avatarObjectKey: profileForm.avatarObjectKey')
  })

  it('sends explicit upload usage for notes and avatars', () => {
    expect(apiSource).toContain("usage: 'avatar' | 'note'")
    expect(apiSource).toContain("form.append('usage', usage)")
    expect(publishSource).toContain("uploadImage(file, 'note')")
    expect(profileSource).toContain("uploadImage(file, 'avatar')")
  })

  it('shows profile names without a hard-coded role suffix', () => {
    expect(profileSource).toContain('<h1>{{ profile.nickname }}</h1>')
    expect(profileSource).not.toContain('{{ profile.nickname }} 厨师')
  })

  it('loads separate profile tab datasets from the API', () => {
    expect(profileSource).toContain('loadNotesForActiveTab')
    expect(profileSource).toContain('authorId: userId')
    expect(profileSource).toContain('favoritedById: userId')
    expect(profileSource).toContain('likedById: userId')
    expect(profileSource).toContain("watch(activeTab, loadNotesForActiveTab)")
  })

  it('supports direct profile tab URLs', () => {
    expect(profileSource).toContain('useRoute')
    expect(profileSource).toContain('useRouter')
    expect(profileSource).toContain('tabFromQuery')
    expect(profileSource).toContain("switchTab('favorites')")
    expect(profileSource).toContain("switchTab('likes')")
    expect(profileSource).toContain('route.query.tab')
  })

  it('derives notification tab badges and content from API data', () => {
    expect(notificationsSource).not.toContain("<span v-if=\"tab === '点赞'\">12</span>")
    expect(notificationsSource).toContain('notificationCount(tab)')
    expect(notificationsSource).toContain('filteredItems')
  })

  it('uses real notification timestamps and read state', () => {
    expect(notificationsSource).toContain('formatNotificationTime')
    expect(notificationsSource).toContain('new Date(item.createdAt)')
    expect(notificationsSource).not.toContain("'2 小时前'")
    expect(notificationsSource).not.toContain("'5 小时前'")
    expect(notificationsSource).not.toContain('昨天, 4:12 PM')
    expect(notificationsSource).toContain('items.value = items.value.map')
    expect(notificationsSource).toContain('!item.read')
  })

  it('drives the top notification badge from unread API state', () => {
    expect(appSource).toContain('unreadCount')
    expect(appSource).toContain('notificationUnread')
    expect(appSource).toContain('notificationBadgeLabel')
    expect(appSource).toContain('has-dot')
    expect(appSource).not.toContain('class="icon-action has-dot" to="/notifications"')
  })

  it('attaches bearer token to API requests', async () => {
    window.localStorage.setItem('tastenote_token', 'sample-token')
    expect(authHeaderValue()).toBe('Bearer sample-token')
  })
})
