<script setup lang="ts">
import { Bookmark, ChevronLeft, ChevronRight, Heart, MapPin, MessageSquare, Send } from 'lucide-vue-next'
import { computed, onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  createComment,
  favoriteNote,
  followUser,
  likeNote,
  listComments,
  noteDetail,
  unfavoriteNote,
  unfollowUser,
  unlikeNote
} from '@/api/tastenote'
import type { CommentItem, NoteDetail } from '@/api/types'
import { useAuthStore } from '@/stores/auth'
import EmptyState from '@/components/EmptyState.vue'

const props = defineProps<{ id: string }>()
const router = useRouter()
const auth = useAuthStore()
const note = ref<NoteDetail | null>(null)
const comments = ref<CommentItem[]>([])
const commentText = ref('')
const loading = ref(false)
const activeImageIndex = ref(0)

const activeImage = computed(() => note.value?.images[activeImageIndex.value]?.imageUrl || note.value?.coverUrl || '')

async function load() {
  loading.value = true
  try {
    const noteId = Number(props.id)
    note.value = await noteDetail(noteId)
    comments.value = (await listComments(noteId)).items
  } catch (error) {
    note.value = null
    comments.value = []
    ElMessage.error((error as Error).message)
  } finally {
    loading.value = false
  }
}

function requireLogin() {
  if (!auth.isLoggedIn) {
    router.push({ name: 'login', query: { redirect: router.currentRoute.value.fullPath } })
    return false
  }
  return true
}

function shiftImage(direction: 1 | -1) {
  if (!note.value?.images.length) return
  activeImageIndex.value = (activeImageIndex.value + direction + note.value.images.length) % note.value.images.length
}

async function toggleLike() {
  if (!note.value) return
  if (!requireLogin()) return
  note.value.liked ? await unlikeNote(note.value.id) : await likeNote(note.value.id)
  await load()
}

async function toggleFavorite() {
  if (!note.value) return
  if (!requireLogin()) return
  note.value.favorited ? await unfavoriteNote(note.value.id) : await favoriteNote(note.value.id)
  await load()
}

async function toggleFollow() {
  if (!note.value) return
  if (!requireLogin()) return
  note.value.followedAuthor ? await unfollowUser(note.value.author.id) : await followUser(note.value.author.id)
  await load()
}

async function submitComment(parentId?: number) {
  if (!note.value || !commentText.value.trim()) return
  if (!requireLogin()) return
  await createComment(note.value.id, commentText.value.trim(), parentId)
  commentText.value = ''
  await load()
}

onMounted(load)
watch(() => props.id, () => {
  activeImageIndex.value = 0
  load()
})
</script>

<template>
  <section v-if="note" class="detail-page" v-loading="loading">
    <div class="detail-gallery">
      <div class="hero-photo">
        <img :src="activeImage" :alt="note.title" />
        <button class="gallery-arrow left" type="button" aria-label="上一张" @click="shiftImage(-1)">
          <ChevronLeft :size="25" />
        </button>
        <button class="gallery-arrow right" type="button" aria-label="下一张" @click="shiftImage(1)">
          <ChevronRight :size="25" />
        </button>
      </div>
      <div class="thumb-row">
        <button
          v-for="(image, index) in note.images"
          :key="image.id"
          type="button"
          :class="{ active: index === activeImageIndex }"
          @click="activeImageIndex = index"
        >
          <img :src="image.imageUrl" :alt="`${note.title} ${index + 1}`" />
        </button>
      </div>
    </div>

    <aside class="detail-panel">
      <div class="author-card">
        <RouterLink class="author-line" :to="`/users/${note.author.id}`">
          <img v-if="note.author.avatarUrl" :src="note.author.avatarUrl" :alt="note.author.nickname" />
          <span v-else>{{ note.author.nickname.slice(0, 1) }}</span>
          <span>
            <strong>{{ note.author.nickname }}</strong>
            <small>美食发现 · 2.4k 粉丝</small>
          </span>
        </RouterLink>
        <button class="follow-button" type="button" @click="toggleFollow">
          {{ note.followedAuthor ? '已关注' : '关注' }}
        </button>
      </div>

      <h1>{{ note.title }}</h1>
      <div class="tag-pills">
        <span v-for="tag in note.tags" :key="tag">#{{ tag }}</span>
      </div>
      <p class="detail-copy">{{ note.content }}</p>

      <div v-if="note.shop" class="shop-callout">
        <MapPin :size="25" />
        <span>
          <strong>{{ note.shop.name }}</strong>
          <small>{{ note.shop.address || `${note.shop.city}${note.shop.district || ''}` }}</small>
        </span>
      </div>

      <div class="engagement-bar">
        <button :class="{ active: note.liked }" type="button" @click="toggleLike">
          <Heart :size="25" />
          {{ note.likeCount.toLocaleString() }}
        </button>
        <button :class="{ active: note.favorited }" type="button" @click="toggleFavorite">
          <Bookmark :size="25" />
          {{ note.favoriteCount.toLocaleString() }}
        </button>
        <button type="button">
          <MessageSquare :size="25" />
          {{ Math.max(note.commentCount, comments.length) }}
        </button>
      </div>

      <section class="comments-panel">
        <h2>评论 ({{ Math.max(note.commentCount, comments.length) }})</h2>
        <div class="comment-list">
          <article v-for="comment in comments" :key="comment.id" class="comment-item">
            <img v-if="comment.author.avatarUrl" :src="comment.author.avatarUrl" :alt="comment.author.nickname" />
            <span v-else class="comment-avatar">{{ comment.author.nickname.slice(0, 1) }}</span>
            <div>
              <div class="comment-head">
                <strong>{{ comment.author.nickname }}</strong>
                <small>2小时前</small>
              </div>
              <p>{{ comment.content }}</p>
              <button type="button">回复</button>
              <div v-for="reply in comment.replies" :key="reply.id" class="reply-item">
                <strong>{{ reply.author.nickname }}</strong>
                <span>{{ reply.content }}</span>
              </div>
            </div>
          </article>
        </div>
      </section>

      <form class="comment-composer" @submit.prevent="submitComment()">
        <input v-model="commentText" placeholder="分享你的想法..." />
        <button type="submit">
          <Send :size="18" />
          发布
        </button>
      </form>
    </aside>
  </section>
  <EmptyState v-else-if="!loading" title="数据库里没有这篇笔记" description="请从首页或搜索结果打开真实笔记。" />
</template>
