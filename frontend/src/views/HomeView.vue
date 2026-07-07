<template>
  <div class="home-container">
    <el-card class="home-card">
      <h2>欢迎，{{ username }}</h2>
      <p style="margin-top:12px; color:#666;">你已成功登录系统</p>
      <el-button type="danger" style="margin-top:24px" @click="handleLogout">
        退出登录
      </el-button>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const username = authStore.username || '用户'

function handleLogout() {
  authStore.logout()
}
</script>

<style scoped>
.home-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 100vh;
  background: #f0f2f5;
}
.home-card { width: 400px; text-align: center; padding: 20px; }
</style>
