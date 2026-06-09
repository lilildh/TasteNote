<script setup lang="ts">
import { CirclePlus, CloudUpload, Save, Send, Store } from 'lucide-vue-next'
import { computed, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { createNote, uploadImage, type CreateNotePayload } from '@/api/tastenote'
import type { StoredObject } from '@/api/types'

const router = useRouter()
const loading = ref(false)
const uploading = ref(false)
const images = ref<StoredObject[]>([])
const selectedTags = ref(['意大利菜'])
const suggestedTags = ['晚餐', '约会圣地', '意面']
const customTagInput = ref('')
const customTagOpen = ref(false)
const visibleTags = computed(() => [...new Set(['意大利菜', ...suggestedTags, ...selectedTags.value])])
const form = reactive({
  title: '',
  content: '',
  city: '旧金山',
  district: '米申区',
  shopName: '',
  shopAddress: '',
  averagePrice: 300,
  rating: 4
})

async function handleFile(event: Event) {
  const input = event.target as HTMLInputElement
  const files = Array.from(input.files ?? [])
  uploading.value = true
  try {
    for (const file of files.slice(0, 9 - images.value.length)) {
      images.value.push(await uploadImage(file, 'note'))
    }
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    uploading.value = false
    input.value = ''
  }
}

function toggleTag(tag: string) {
  selectedTags.value = selectedTags.value.includes(tag)
    ? selectedTags.value.filter((item) => item !== tag)
    : [...selectedTags.value, tag]
}

function addCustomTag() {
  const tag = normalizeTag(customTagInput.value)
  if (!tag) {
    ElMessage.warning('请输入标签名称')
    return
  }
  if (!selectedTags.value.includes(tag)) {
    selectedTags.value = [...selectedTags.value, tag]
  }
  customTagInput.value = ''
  customTagOpen.value = false
}

function normalizeTag(value: string) {
  return value.replace(/^#+/, '').trim().slice(0, 20)
}

async function submit() {
  if (!images.value.length) {
    ElMessage.warning('请至少上传一张图片')
    return
  }
  loading.value = true
  try {
    const payload: CreateNotePayload = {
      title: form.title,
      content: form.content,
      city: form.city,
      district: form.district,
      shop: form.shopName
        ? {
            name: form.shopName,
            city: form.city,
            district: form.district,
            address: form.shopAddress,
            averagePrice: form.averagePrice,
            rating: form.rating
          }
        : undefined,
      images: images.value.map((image) => ({ imageUrl: image.url, objectKey: image.objectKey })),
      tags: selectedTags.value
    }
    const note = await createNote(payload)
    ElMessage.success('已发布')
    router.push(`/notes/${note.id}`)
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="publish-page">
    <aside class="upload-studio">
      <h1>上传图片</h1>
      <label class="upload-dropzone">
        <CloudUpload :size="38" />
        <strong>{{ uploading ? '上传中...' : '拖拽或点击上传' }}</strong>
        <span>最多支持9张图片 (JPG, PNG)</span>
        <input type="file" multiple accept="image/*" @change="handleFile" />
      </label>

      <div class="upload-slots">
        <div v-for="index in 4" :key="index" class="upload-slot" :class="{ active: index === 1 && images.length }">
          <img v-if="images[index - 1]" :src="images[index - 1].url" alt="预览图" />
          <CirclePlus v-else :size="28" />
        </div>
      </div>
    </aside>

    <form class="note-editor-panel" @submit.prevent="submit">
      <label class="field-block">
        <span>笔记标题</span>
        <input v-model="form.title" maxlength="120" placeholder="分享你的用餐体验..." />
      </label>

      <label class="field-block">
        <span>正文内容</span>
        <textarea v-model="form.content" maxlength="5000" placeholder="告诉社区这顿饭有什么特别之处..." />
      </label>

      <section class="shop-editor">
        <div class="shop-editor-head">
          <h2>店铺信息</h2>
          <button type="button">
            <CirclePlus :size="17" />
            创建新店铺
          </button>
        </div>
        <label class="store-search">
          <Store :size="24" />
          <input v-model="form.shopName" placeholder="搜索店铺名称..." />
        </label>
        <div class="form-grid">
          <label class="field-block compact">
            <span>城市/区域</span>
            <input v-model="form.city" />
          </label>
          <label class="field-block compact">
            <span>详细地址</span>
            <input v-model="form.shopAddress" placeholder="街道门牌号" />
          </label>
          <label class="field-block compact">
            <span>人均价格</span>
            <input v-model.number="form.averagePrice" type="number" min="0" />
          </label>
          <label class="field-block compact">
            <span>评分</span>
            <el-rate v-model="form.rating" :max="5" />
          </label>
        </div>
      </section>

      <section class="tag-editor">
        <h2>标签</h2>
        <div class="tag-picks">
          <button
            v-for="tag in visibleTags"
            :key="tag"
            type="button"
            :class="{ active: selectedTags.includes(tag) }"
            @click="toggleTag(tag)"
          >
            #{{ tag }}
          </button>
          <button class="dashed" type="button" @click="customTagOpen = !customTagOpen">
            <CirclePlus :size="17" />
            自定义标签
          </button>
        </div>
        <div v-if="customTagOpen" class="custom-tag-entry">
          <input v-model="customTagInput" maxlength="20" placeholder="输入标签名称" @keyup.enter="addCustomTag" />
          <button type="button" @click="addCustomTag">添加</button>
        </div>
      </section>

      <div class="editor-actions">
        <label class="sync-check">
          <input type="checkbox" />
          同步至个人收藏
        </label>
        <button class="draft-button" type="button">
          <Save :size="18" />
          保存草稿
        </button>
        <button class="publish-button" type="submit" :disabled="loading">
          <Send :size="18" />
          {{ loading ? '发布中...' : '发布笔记' }}
        </button>
      </div>
    </form>
  </section>
</template>
