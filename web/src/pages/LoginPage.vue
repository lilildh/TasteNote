<script setup lang="ts">
import { LockKeyhole, UserRound } from 'lucide-vue-next'
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const mode = ref<'login' | 'register'>('login')
const loading = ref(false)
const form = reactive({
  username: '',
  password: '',
  nickname: ''
})

async function submit() {
  loading.value = true
  try {
    if (mode.value === 'login') {
      await auth.login(form.username, form.password)
    } else {
      await auth.register(form.username, form.password, form.nickname || form.username)
    }
    ElMessage.success('已登录')
    router.push((route.query.redirect as string) || '/')
  } catch (error) {
    ElMessage.error((error as Error).message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <section class="auth-page">
    <div class="auth-panel">
      <div>
        <h1>TasteNote</h1>
        <p>记录每一次值得再去的味道。</p>
      </div>

      <el-segmented v-model="mode" :options="[{ label: '登录', value: 'login' }, { label: '注册', value: 'register' }]" />

      <el-form label-position="top" @submit.prevent="submit">
        <el-form-item label="用户名">
          <el-input v-model="form.username" :prefix-icon="UserRound" minlength="3" />
        </el-form-item>
        <el-form-item v-if="mode === 'register'" label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" :prefix-icon="LockKeyhole" type="password" minlength="6" show-password />
        </el-form-item>
        <el-button type="primary" native-type="submit" :loading="loading" class="full-button">
          {{ mode === 'login' ? '登录' : '创建账号' }}
        </el-button>
      </el-form>
    </div>
  </section>
</template>
