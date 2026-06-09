<script setup lang="ts">
import { SlidersHorizontal, X } from 'lucide-vue-next'
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { listNotes } from '@/api/tastenote'
import type { NoteSummary } from '@/api/types'
import NoteCard from '@/components/NoteCard.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const loading = ref(false)
const notes = ref<NoteSummary[]>([])
const total = ref(0)
const filters = reactive({
  keyword: '',
  tag: '拉面',
  city: '东京',
  district: '',
  sort: 'hot'
})

const resultText = computed(() => filters.keyword || 'Best Ramen')

async function search() {
  loading.value = true
  try {
    const result = await listNotes({
      keyword: filters.keyword || undefined,
      tag: filters.tag || undefined,
      city: filters.city || undefined,
      district: filters.district || undefined,
      sort: filters.sort,
      page: 1,
      size: 24
    })
    notes.value = result.items
    total.value = result.total
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    loading.value = false
  }
}

function clearFilter(key: 'tag' | 'city') {
  filters[key] = ''
  search()
}

watch(
  () => route.query.keyword,
  (keyword) => {
    filters.keyword = typeof keyword === 'string' ? keyword : ''
    search()
  }
)

onMounted(() => {
  filters.keyword = typeof route.query.keyword === 'string' ? route.query.keyword : '最佳拉面'
  search()
})
</script>

<template>
  <section class="search-page" v-loading="loading">
    <div class="filter-strip">
      <button class="pill pill-primary" type="button" @click="search">
        <SlidersHorizontal :size="18" />
        筛选
      </button>
      <span class="divider"></span>
      <button v-if="filters.tag" class="pill pill-selected" type="button" @click="clearFilter('tag')">
        标签: {{ filters.tag }}
        <X :size="15" />
      </button>
      <button v-if="filters.city" class="pill pill-selected" type="button" @click="clearFilter('city')">
        城市: {{ filters.city }}
        <X :size="15" />
      </button>
      <button class="pill" type="button">商圈</button>
      <button class="pill" type="button">店铺</button>
      <button class="pill" type="button">评分 4.5+</button>
      <button class="pill" type="button">价格: $$</button>
    </div>

    <h1 class="result-title">
      正在为您展示 <em>"{{ resultText }}"</em> 的 {{ total }} 条结果
    </h1>

    <div class="masonry-grid">
      <NoteCard v-for="note in notes" :key="note.id" :note="note" variant="large" />
    </div>
    <EmptyState v-if="!loading && !notes.length" title="没有匹配的数据库笔记" description="换一个关键词，或先发布真实笔记。" />
  </section>
</template>
