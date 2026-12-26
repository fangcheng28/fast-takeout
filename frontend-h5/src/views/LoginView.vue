<template>
  <div class="login-page">
    <div class="hero">
      <h1>极速外卖</h1>
      <p>高并发 Redis 实战外卖 H5</p>
    </div>

    <van-form @submit="handleLogin">
      <van-cell-group inset>
        <van-field
          v-model="phone"
          label="手机号"
          placeholder="请输入11位手机号"
          maxlength="11"
          :rules="[{ pattern: /^1\d{10}$/, message: '请输入正确手机号' }]"
        />
        <van-field
          v-model="code"
          label="验证码"
          placeholder="请输入6位验证码"
          maxlength="6"
          :rules="[{ required: true, message: '请填写验证码' }]"
        >
          <template #button>
            <van-button size="small" type="warning" :disabled="countdown > 0" @click="handleSendCode">
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </van-button>
          </template>
        </van-field>
      </van-cell-group>

      <div class="btn-wrap">
        <van-button round block type="warning" native-type="submit" :loading="loading">
          登录 / 自动注册
        </van-button>
      </div>
    </van-form>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showFailToast } from 'vant'
import { useUserAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useUserAuthStore()

const phone = ref('13800138000')
const code = ref('')
const loading = ref(false)
const countdown = ref(0)

async function handleSendCode() {
  if (!/^1\d{10}$/.test(phone.value)) {
    showFailToast('请先输入正确手机号')
    return
  }
  const res = await authStore.sendCode(phone.value)
  if (res?.devCode) {
    code.value = res.devCode
    showSuccessToast(`开发验证码：${res.devCode}`)
  } else {
    showSuccessToast('验证码已发送')
  }
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value -= 1
    if (countdown.value <= 0) clearInterval(timer)
  }, 1000)
}

async function handleLogin() {
  loading.value = true
  try {
    await authStore.login(phone.value, code.value)
    showSuccessToast('登录成功')
    router.push('/')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  padding-top: 64px;
}
.hero {
  text-align: center;
  margin-bottom: 32px;
}
.hero h1 {
  margin: 0 0 8px;
  color: #ff6b00;
  font-size: 28px;
}
.hero p {
  margin: 0;
  color: #646566;
  font-size: 13px;
}
.btn-wrap {
  margin: 24px 16px;
}
</style>
