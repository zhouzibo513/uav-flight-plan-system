<template>
  <div class="home-container">
    <div class="home-inner">
      <h1>首页</h1>
      <el-button type="danger" @click="handleLogout">登出</el-button>
      <notification-test />
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { logout } from '@/api/auth'
import NotificationTest from './NotificationTest.vue'

// register as component in script setup
const components = { NotificationTest }

const router = useRouter()

async function handleLogout() {
  try {
    await logout()
  } catch (e) {
    // 忽略后端错误，确保客户端清理本地状态
    console.warn('logout request failed:', e)
  }

  try {
    localStorage.removeItem('token')
  } catch (e) {
    console.warn('localStorage removeItem failed:', e)
  }

  ElMessage.success('已登出')
  router.push('/login')
}
</script>

<style scoped>
.home-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  color: #333;
}

.home-inner {
  display: flex;
  align-items: center;
  gap: 24px;
}

h1 {
  font-size: 48px;
  margin: 0;
}
</style>
