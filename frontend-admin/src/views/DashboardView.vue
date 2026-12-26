<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">极速外卖 Admin</div>
      <el-menu default-active="1" background-color="#111827" text-color="#d1d5db" active-text-color="#38bdf8">
        <el-menu-item index="1">工作台（Day 1）</el-menu-item>
        <el-menu-item index="2" disabled>店铺与菜品管理（Day 2）</el-menu-item>
        <el-menu-item index="3" disabled>订单与实时接单（Day 3）</el-menu-item>
        <el-menu-item index="4" disabled>限量神券秒杀（Day 4）</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <span class="title">Day 1 架构初始化与鉴权联调</span>
        <div class="user-bar">
          <span>{{ authStore.userInfo?.name }}（{{ authStore.userInfo?.role }}）</span>
          <el-button size="small" type="danger" plain @click="handleLogout">退出登录</el-button>
        </div>
      </el-header>

      <el-main>
        <el-card shadow="never">
          <template #header>
            <div class="card-header">
              <span>系统连通性检测（MySQL + Linux 虚拟机 Redis）</span>
              <el-button type="primary" size="small" :loading="checking" @click="checkHealth">
                重新检测
              </el-button>
            </div>
          </template>
          <el-descriptions :column="3" border v-if="health">
            <el-descriptions-item label="后端服务">
              <el-tag type="success">{{ health.service }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="本地 MySQL">
              <el-tag :type="health.mysql === 'UP' ? 'success' : 'danger'">{{ health.mysql }}</el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="虚拟机 Redis">
              <el-tag :type="health.redis === 'UP' ? 'success' : 'danger'">{{ health.redis }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'
import request from '../utils/request'

const router = useRouter()
const authStore = useAuthStore()
const health = ref(null)
const checking = ref(false)

async function checkHealth() {
  checking.value = true
  try {
    health.value = await request.get('/health')
  } finally {
    checking.value = false
  }
}

async function handleLogout() {
  await authStore.logout()
  ElMessage.success('已退出登录')
  router.push('/login')
}

onMounted(checkHealth)
</script>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background-color: #111827;
  color: #fff;
}
.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
  border-bottom: 1px solid #1f2937;
}
.header {
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e5e7eb;
}
.title {
  font-weight: 600;
  color: #1f2937;
}
.user-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
