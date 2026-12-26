<template>
  <div class="home-page">
    <van-nav-bar title="极速外卖" />

    <div class="banner">
      <h3>你好，{{ authStore.userInfo?.name }}</h3>
      <p>Day 1 登录鉴权已打通！Day 2 将接入附近商家与多级缓存菜单。</p>
    </div>

    <van-cell-group inset title="7 天功能路线">
      <van-cell title="Day 2：商家列表 & 缓存防穿透/击穿" value="待解锁" />
      <van-cell title="Day 3：Redis 购物车 & 下单闭环" value="待解锁" />
      <van-cell title="Day 4：限量神券秒杀 & 分布式锁" value="待解锁" />
      <van-cell title="Day 5：Redis Stream 异步下单 & 延迟关单" value="待解锁" />
      <van-cell title="Day 6：GEO 附近商家 & 热销榜" value="待解锁" />
    </van-cell-group>

    <div class="logout-wrap">
      <van-button plain type="danger" block round @click="handleLogout">退出登录</van-button>
    </div>

    <van-tabbar v-model="active" active-color="#ff6b00">
      <van-tabbar-item icon="shop-o">点餐</van-tabbar-item>
      <van-tabbar-item icon="coupon-o">抢券</van-tabbar-item>
      <van-tabbar-item icon="orders-o">订单</van-tabbar-item>
      <van-tabbar-item icon="user-o">我的</van-tabbar-item>
    </van-tabbar>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast } from 'vant'
import { useUserAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useUserAuthStore()
const active = ref(0)

async function handleLogout() {
  await authStore.logout()
  showSuccessToast('已退出登录')
  router.push('/login')
}
</script>

<style scoped>
.home-page {
  padding-bottom: 70px;
}
.banner {
  margin: 12px 16px;
  padding: 16px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ff8800, #ff5500);
  color: #fff;
}
.banner h3 {
  margin: 0 0 6px;
}
.banner p {
  margin: 0;
  font-size: 13px;
  opacity: 0.92;
}
.logout-wrap {
  margin: 24px 16px;
}
</style>
