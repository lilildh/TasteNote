<script setup lang="ts">
import { ChevronDown, MapPin, RefreshCw } from 'lucide-vue-next'
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { homeFeed, listNotes } from '@/api/tastenote'
import type { NoteSummary } from '@/api/types'
import NoteCard from '@/components/NoteCard.vue'
import EmptyState from '@/components/EmptyState.vue'

type HomeTab = 'explore' | 'hot'

const notes = ref<NoteSummary[]>([])
const loading = ref(false)
const activeTab = ref<HomeTab>('explore')
const selectedCity = ref('')
const cityOptions = ref<string[]>([])
const cityMenuOpen = ref(false)
const locationLabel = computed(() => selectedCity.value || '全部城市')

async function loadHome(tab: HomeTab = activeTab.value) {
  loading.value = true
  try {
    const result = tab === 'hot' && !selectedCity.value
      ? await homeFeed(1, 24)
      : await listNotes({
          sort: tab === 'hot' ? 'hot' : 'newest',
          city: selectedCity.value || undefined,
          page: 1,
          size: 24
        })
    notes.value = result.items
    rememberCities(result.items)
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    loading.value = false
  }
}

function switchTab(tab: HomeTab) {
  activeTab.value = tab
  void loadHome(tab)
}

function selectCity(city: string) {
  selectedCity.value = city
  cityMenuOpen.value = false
  void loadHome()
}

function rememberCities(items: NoteSummary[]) {
  const cities = new Set(cityOptions.value)
  for (const item of items) {
    if (item.city) {
      cities.add(item.city)
    }
  }
  cityOptions.value = [...cities].sort((a, b) => a.localeCompare(b, 'zh-Hans-CN'))
}

onMounted(loadHome)
</script>

<template>
  <section class="home-page" v-loading="loading">
    <div class="page-heading">
      <div>
        <h1>在你附近的新体验</h1>
        <p>从社区美食家的照片里，发现值得立刻收藏的餐桌。</p>
      </div>
      <button class="text-action" type="button" @click="loadHome()">
        <RefreshCw :size="18" />
        刷新
      </button>
    </div>

    <div class="feed-toolbar">
      <div class="text-tabs">
        <button :class="{ active: activeTab === 'explore' }" type="button" @click="switchTab('explore')">探索</button>
        <button :class="{ active: activeTab === 'hot' }" type="button" @click="switchTab('hot')">趋势</button>
      </div>
      <div class="location-menu">
        <button class="location-filter" type="button" :aria-expanded="cityMenuOpen" @click="cityMenuOpen = !cityMenuOpen">
          <MapPin :size="18" />
          {{ locationLabel }}
          <ChevronDown :size="17" />
        </button>
        <div v-if="cityMenuOpen" class="location-options">
          <button type="button" :class="{ active: selectedCity === '' }" @click="selectCity('')">全部城市</button>
          <button v-for="city in cityOptions" :key="city" type="button" :class="{ active: selectedCity === city }" @click="selectCity(city)">
            {{ city }}
          </button>
        </div>
      </div>
    </div>

    <div class="discovery-grid">
      <NoteCard v-for="note in notes" :key="note.id" :note="note" />
    </div>
    <EmptyState v-if="!loading && !notes.length" title="数据库里还没有笔记" description="发布第一篇笔记后，首页会显示真实数据。" />
  </section>
</template>
