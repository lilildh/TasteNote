<script setup lang="ts">
import { CheckCheck, Heart, Megaphone, MessageSquare, Star, UserPlus } from 'lucide-vue-next'
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { markAllRead, notifications, unreadCount } from '@/api/tastenote'
import type { NotificationItem } from '@/api/types'
import EmptyState from '@/components/EmptyState.vue'

type NotificationTab = '全部' | '点赞' | '评论' | '收藏' | '关注' | '回复'

const items = ref<NotificationItem[]>([])
const unread = ref(0)
const activeTab = ref<NotificationTab>('全部')
const tabs: NotificationTab[] = ['全部', '点赞', '评论', '收藏', '关注', '回复']
const notificationTypeByTab: Record<NotificationTab, string[]> = {
  全部: [],
  点赞: ['LIKE'],
  评论: ['COMMENT'],
  收藏: ['FAVORITE'],
  关注: ['FOLLOW'],
  回复: ['REPLY']
}

const filteredItems = computed(() => {
  if (activeTab.value === '全部') {
    return items.value
  }
  return items.value.filter((item) => notificationTypeByTab[activeTab.value].includes(item.type))
})

function notificationCount(tab: NotificationTab) {
  const source = tab === '全部'
    ? items.value
    : items.value.filter((item) => notificationTypeByTab[tab].includes(item.type))
  return source.filter((item) => !item.read).length
}

function iconFor(type: string) {
  if (type.includes('LIKE')) return Heart
  if (type.includes('COMMENT') || type.includes('REPLY')) return MessageSquare
  if (type.includes('FAVORITE')) return Star
  if (type.includes('FOLLOW')) return UserPlus
  return Megaphone
}

function formatNotificationTime(item: NotificationItem) {
  const createdAt = new Date(item.createdAt)
  if (Number.isNaN(createdAt.getTime())) {
    return '时间未知'
  }
  const diff = Date.now() - createdAt.getTime()
  if (diff < 60 * 1000) {
    return '刚刚'
  }
  if (diff < 60 * 60 * 1000) {
    return `${Math.floor(diff / (60 * 1000))} 分钟前`
  }
  if (diff < 24 * 60 * 60 * 1000) {
    return `${Math.floor(diff / (60 * 60 * 1000))} 小时前`
  }
  const now = new Date()
  const yesterday = new Date(now)
  yesterday.setDate(now.getDate() - 1)
  if (createdAt.toDateString() === yesterday.toDateString()) {
    return `昨天 ${timeLabel(createdAt)}`
  }
  return `${createdAt.getFullYear()}-${pad(createdAt.getMonth() + 1)}-${pad(createdAt.getDate())} ${timeLabel(createdAt)}`
}

function timeLabel(date: Date) {
  return `${pad(date.getHours())}:${pad(date.getMinutes())}`
}

function pad(value: number) {
  return String(value).padStart(2, '0')
}

async function load() {
  try {
    items.value = (await notifications()).items
    unread.value = (await unreadCount()).unreadCount
  } catch (error) {
    items.value = []
    unread.value = 0
    ElMessage.error((error as Error).message)
  }
}

async function readAll() {
  try {
    const result = await markAllRead()
    unread.value = result.unreadCount
    items.value = items.value.map((item) => ({ ...item, read: true }))
  } catch (error) {
    ElMessage.error((error as Error).message)
  }
}

onMounted(load)
</script>

<template>
  <section class="notification-page">
    <header class="notification-head">
      <div>
        <h1>消息</h1>
        <p>{{ unread }} 条未读互动</p>
      </div>
      <button class="text-action" type="button" :disabled="unread === 0" @click="readAll">
        <CheckCheck :size="18" />
        全部标记为已读
      </button>
    </header>

    <div class="notification-tabs">
      <button v-for="tab in tabs" :key="tab" :class="{ active: activeTab === tab }" type="button" @click="activeTab = tab">
        {{ tab }}
        <span v-if="tab !== '全部' && notificationCount(tab) > 0">{{ notificationCount(tab) }}</span>
      </button>
    </div>

    <div class="timeline">
      <p v-if="filteredItems.length" class="day-label">全部通知</p>
      <article v-for="item in filteredItems" :key="item.id" class="notification-card" :class="{ unread: !item.read }">
        <div class="notify-avatar">
          <img v-if="item.actor.avatarUrl" :src="item.actor.avatarUrl" :alt="item.actor.nickname" />
          <component :is="iconFor(item.type)" class="notify-type" :size="18" />
        </div>
        <div class="notify-copy">
          <p>
            <strong>{{ item.actor.nickname }}</strong>
            {{ item.content }}
          </p>
          <span>{{ formatNotificationTime(item) }}</span>
        </div>
      </article>
      <EmptyState v-if="!filteredItems.length" title="当前分类没有通知" description="有真实互动产生后，这里会按类型显示对应通知。" />
    </div>
  </section>
</template>
