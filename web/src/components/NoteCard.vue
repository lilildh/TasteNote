<script setup lang="ts">
import { Heart, MapPin, Store } from 'lucide-vue-next'
import type { NoteSummary } from '@/api/types'

withDefaults(defineProps<{ note: NoteSummary; variant?: 'compact' | 'large' }>(), {
  variant: 'compact'
})

function countLabel(value: number) {
  if (value >= 10000) return `${(value / 10000).toFixed(1)}w`
  if (value >= 1000) return `${(value / 1000).toFixed(value % 1000 === 0 ? 0 : 1)}k`
  return String(value)
}
</script>

<template>
  <RouterLink class="note-card" :class="`note-card-${variant}`" :to="`/notes/${note.id}`">
    <div class="cover-wrap">
      <img :src="note.coverUrl" :alt="note.title" />
      <span class="heart-float" aria-hidden="true">
        <Heart :size="22" />
      </span>
      <span v-if="note.heatScore >= 90 && variant === 'compact'" class="rating-badge">★ 4.9</span>
    </div>
    <div class="note-card-body">
      <h3>{{ note.title }}</h3>
      <div class="location-line">
        <Store :size="15" />
        <span>{{ note.shop?.name || note.tags[0] }}</span>
        <span>·</span>
        <span>{{ note.district || note.city }}</span>
      </div>
      <div class="card-meta">
        <span class="author-mini">
          <img v-if="note.author.avatarUrl" :src="note.author.avatarUrl" :alt="note.author.nickname" />
          <span v-else>{{ note.author.nickname.slice(0, 1) }}</span>
          {{ note.author.nickname }}
        </span>
        <span class="like-count"><Heart :size="18" />{{ countLabel(note.likeCount) }} 赞</span>
      </div>
      <div v-if="variant === 'large'" class="place-line">
        <MapPin :size="15" />
        {{ note.district || note.city }}, {{ note.city }}
      </div>
    </div>
  </RouterLink>
</template>
