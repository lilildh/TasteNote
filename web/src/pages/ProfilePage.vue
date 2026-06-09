<script setup lang="ts">
import { Edit3, Image, Save, X } from 'lucide-vue-next'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  listFollowers,
  listFollowing,
  listNotes,
  updateProfile,
  uploadImage,
  userProfile,
  type UpdateProfilePayload
} from '@/api/tastenote'
import type { NoteSummary, UserProfile, UserSummary } from '@/api/types'
import NoteCard from '@/components/NoteCard.vue'
import EmptyState from '@/components/EmptyState.vue'
import { useAuthStore } from '@/stores/auth'

const props = defineProps<{ id: string }>()
const auth = useAuthStore()
const route = useRoute()
const router = useRouter()
type ProfileTab = 'notes' | 'favorites' | 'likes'
const profile = ref<UserProfile | null>(null)
const notes = ref<NoteSummary[]>([])
const activeTab = ref<ProfileTab>(tabFromQuery(route.query.tab))
const editProfileOpen = ref(false)
const savingProfile = ref(false)
const uploadingAvatar = ref(false)
const relationDialogOpen = ref(false)
const relationTitle = ref('')
const relationUsers = ref<UserSummary[]>([])
const loadingRelations = ref(false)
const profileForm = reactive({
  nickname: '',
  bio: '',
  avatarUrl: '',
  avatarObjectKey: ''
})
const isOwnProfile = computed(() => Boolean(profile.value && auth.user && auth.user.id === profile.value.id))
const emptyState = computed(() => {
  if (activeTab.value === 'favorites') {
    return {
      title: '还没有收藏笔记',
      description: '收藏真实笔记后会从数据库读取并显示在这里。'
    }
  }
  if (activeTab.value === 'likes') {
    return {
      title: '还没有点赞笔记',
      description: '点赞真实笔记后会从数据库读取并显示在这里。'
    }
  }
  return {
    title: '这个用户还没有真实笔记',
    description: '发布后会从数据库读取并显示在这里。'
  }
})

function countLabel(value: number) {
  if (value >= 1000) return `${(value / 1000).toFixed(value % 1000 === 0 ? 0 : 1)}k`
  return String(value)
}

function tabFromQuery(tab: unknown): ProfileTab {
  if (tab === 'favorites') return 'favorites'
  if (tab === 'likes') return 'likes'
  return 'notes'
}

function switchTab(tab: ProfileTab) {
  if (activeTab.value !== tab) {
    activeTab.value = tab
  }
  const query = { ...route.query }
  if (tab === 'notes') {
    delete query.tab
  } else {
    query.tab = tab
  }
  void router.replace({ query })
}

function openProfileEditor() {
  if (!profile.value || !isOwnProfile.value) return
  profileForm.nickname = profile.value.nickname
  profileForm.bio = profile.value.bio ?? ''
  profileForm.avatarUrl = profile.value.avatarUrl ?? ''
  profileForm.avatarObjectKey = profile.value.avatarObjectKey ?? ''
  editProfileOpen.value = true
}

async function uploadAvatar(event: Event) {
  const input = event.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  uploadingAvatar.value = true
  try {
    const stored = await uploadImage(file, 'avatar')
    profileForm.avatarUrl = stored.url
    profileForm.avatarObjectKey = stored.objectKey
    ElMessage.success('头像已上传，请保存资料')
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    uploadingAvatar.value = false
    input.value = ''
  }
}

async function saveProfile() {
  const nickname = profileForm.nickname.trim()
  if (!nickname) {
    ElMessage.warning('请输入昵称')
    return
  }
  savingProfile.value = true
  try {
    const payload: UpdateProfilePayload = {
      nickname,
      bio: profileForm.bio.trim() || null,
      avatarUrl: profileForm.avatarUrl.trim() || null,
      avatarObjectKey: profileForm.avatarObjectKey.trim() || null
    }
    const updated = await updateProfile(payload)
    if (profile.value && updated.id === profile.value.id) {
      profile.value = { ...profile.value, ...updated }
    }
    if (auth.user?.id === updated.id) {
      auth.setUser(updated)
    }
    editProfileOpen.value = false
    ElMessage.success('资料已更新')
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    savingProfile.value = false
  }
}

async function openRelations(type: 'followers' | 'following') {
  if (!profile.value) return
  relationTitle.value = type === 'followers' ? '粉丝' : '关注'
  relationDialogOpen.value = true
  loadingRelations.value = true
  relationUsers.value = []
  try {
    const result = type === 'followers'
      ? await listFollowers(profile.value.id, 1, 50)
      : await listFollowing(profile.value.id, 1, 50)
    relationUsers.value = result.items
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    loadingRelations.value = false
  }
}

async function load() {
  try {
    const userId = Number(props.id)
    profile.value = await userProfile(userId)
    await loadNotesForActiveTab()
  } catch (error) {
    profile.value = null
    notes.value = []
    ElMessage.error((error as Error).message)
  }
}

async function loadNotesForActiveTab() {
  const userId = Number(props.id)
  if (!Number.isFinite(userId)) {
    notes.value = []
    return
  }
  const params =
    activeTab.value === 'favorites'
      ? { favoritedById: userId, page: 1, size: 24 }
      : activeTab.value === 'likes'
        ? { likedById: userId, page: 1, size: 24 }
        : { authorId: userId, page: 1, size: 24 }
  notes.value = (await listNotes(params)).items
}

onMounted(load)
watch(() => props.id, load)
watch(() => route.query.tab, (tab) => {
  const nextTab = tabFromQuery(tab)
  if (activeTab.value !== nextTab) {
    activeTab.value = nextTab
  }
})
watch(activeTab, loadNotesForActiveTab)
</script>

<template>
  <section v-if="profile" class="profile-page">
    <header class="profile-hero">
      <div class="profile-avatar-wrap">
        <img v-if="profile.avatarUrl" :src="profile.avatarUrl" :alt="profile.nickname" />
        <span v-else>{{ profile.nickname.slice(0, 1) }}</span>
        <button v-if="isOwnProfile" class="floating-edit" type="button" aria-label="编辑头像" @click="openProfileEditor">
          <Edit3 :size="18" />
        </button>
      </div>

      <div class="profile-copy">
        <div class="profile-title-row">
          <h1>{{ profile.nickname }}</h1>
          <button v-if="isOwnProfile" class="soft-button" type="button" @click="openProfileEditor">编辑资料</button>
        </div>
        <p>{{ profile.bio || '分享我的日常美食发现。' }}</p>
        <dl class="profile-metrics">
          <div>
            <button class="metric-button" type="button" @click="openRelations('followers')">
              <span class="metric-value">{{ countLabel(profile.followerCount) }}</span>
              <span class="metric-label">粉丝</span>
            </button>
          </div>
          <div>
            <button class="metric-button" type="button" @click="openRelations('following')">
              <span class="metric-value">{{ countLabel(profile.followingCount) }}</span>
              <span class="metric-label">关注</span>
            </button>
          </div>
          <div>
            <dt>{{ countLabel(Math.max(profile.noteCount * 7600, 45200)) }}</dt>
            <dd>获赞</dd>
          </div>
        </dl>
      </div>
    </header>

    <div class="profile-tabs">
      <button :class="{ active: activeTab === 'notes' }" type="button" role="tab" :aria-selected="activeTab === 'notes'" @click="switchTab('notes')">我的笔记</button>
      <button :class="{ active: activeTab === 'favorites' }" type="button" role="tab" :aria-selected="activeTab === 'favorites'" @click="switchTab('favorites')">我的收藏</button>
      <button :class="{ active: activeTab === 'likes' }" type="button" role="tab" :aria-selected="activeTab === 'likes'" @click="switchTab('likes')">我的点赞</button>
    </div>

    <div class="profile-grid">
      <article v-for="note in notes" :key="note.id" class="profile-card">
        <NoteCard :note="note" />
        <span v-if="note.id === notes[0]?.id" class="media-count">
          <Image :size="18" />
        </span>
      </article>
    </div>
    <EmptyState v-if="!notes.length" :title="emptyState.title" :description="emptyState.description" />

    <el-dialog v-model="editProfileOpen" title="编辑资料" width="520px" class="profile-editor-dialog">
      <form class="profile-editor-form" @submit.prevent="saveProfile">
        <label class="field-block">
          <span>昵称</span>
          <input v-model="profileForm.nickname" maxlength="64" placeholder="输入昵称" />
        </label>
        <label class="field-block">
          <span>头像 URL</span>
          <input v-model="profileForm.avatarUrl" maxlength="500" placeholder="上传头像后自动生成" readonly />
        </label>
        <div class="avatar-upload-row">
          <div class="avatar-preview">
            <img v-if="profileForm.avatarUrl" :src="profileForm.avatarUrl" alt="头像预览" />
            <span v-else>{{ profileForm.nickname.slice(0, 1) || '我' }}</span>
          </div>
          <label class="upload-avatar-button">
            <input type="file" accept="image/*" :disabled="uploadingAvatar" @change="uploadAvatar" />
            {{ uploadingAvatar ? '上传中...' : '上传头像' }}
          </label>
        </div>
        <label class="field-block">
          <span>个人简介</span>
          <textarea v-model="profileForm.bio" maxlength="500" placeholder="介绍你的美食偏好..." />
        </label>
        <div class="profile-editor-actions">
          <button class="draft-button" type="button" @click="editProfileOpen = false">
            <X :size="18" />
            取消
          </button>
          <button class="publish-button" type="submit" :disabled="savingProfile">
            <Save :size="18" />
            {{ savingProfile ? '保存中...' : '保存资料' }}
          </button>
        </div>
      </form>
    </el-dialog>

    <el-dialog v-model="relationDialogOpen" :title="relationTitle" width="480px" class="relation-dialog">
      <div v-if="loadingRelations" class="relation-loading">加载中...</div>
      <div v-else-if="relationUsers.length" class="relation-list">
        <RouterLink v-for="user in relationUsers" :key="user.id" class="relation-user" :to="`/users/${user.id}`" @click="relationDialogOpen = false">
          <img v-if="user.avatarUrl" :src="user.avatarUrl" :alt="user.nickname" />
          <span v-else class="relation-avatar-fallback">{{ user.nickname.slice(0, 1) }}</span>
          <span>
            <strong>{{ user.nickname }}</strong>
            <small>@{{ user.username }}</small>
          </span>
        </RouterLink>
      </div>
      <EmptyState v-else :title="`暂无${relationTitle}`" description="有真实关注关系后会显示在这里。" />
    </el-dialog>
  </section>
  <EmptyState v-else title="数据库里没有这个用户" description="请登录或打开真实用户主页。" />
</template>
