<template>
  <div class="login-page">
    <el-card class="login-card" shadow="hover">
      <div class="brand">
        <h2>极速外卖 · 商家管理端</h2>
        <p>Fast Takeout Admin Console</p>
      </div>
      <el-form :model="form" :rules="rules" ref="formRef" label-position="top" @keyup.enter="handleLogin">
        <el-form-item label="管理员账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入用户名（默认 admin）" />
        </el-form-item>
        <el-form-item label="登录密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="请输入密码（默认 123456）" />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="submit-btn" @click="handleLogin">
          登录管理后台
        </el-button>
      </el-form>
      <div class="hint">默认测试账号：admin / 123456</div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()
const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  await formRef.value.validate()
  loading.value = true
  try {
    await authStore.login(form)
    ElMessage.success('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2937 0%, #0f172a 100%);
}
.login-card {
  width: 380px;
  border-radius: 12px;
}
.brand {
  text-align: center;
  margin-bottom: 24px;
}
.brand h2 {
  margin: 0 0 6px;
  color: #111827;
}
.brand p {
  margin: 0;
  font-size: 13px;
  color: #6b7280;
}
.submit-btn {
  width: 100%;
  margin-top: 8px;
}
.hint {
  margin-top: 16px;
  text-align: center;
  font-size: 12px;
  color: #9ca3af;
}
</style>
