<script setup lang="ts">
import { session, setAccount } from '../stores/session'
function logout() {
  setAccount(null)
  location.hash = '#/login'
}
</script>

<template>
  <div class="merchant-layout">
    <header class="portal-header">
      <a class="store-logo" href="#/merchant"><span>匠</span><strong>风物匠集</strong><small>商家中心</small></a>
      <nav class="merchant-nav"><a href="#/merchant">工作台</a><a href="#/merchant/products">商品管理</a><a href="#/merchant/orders">订单管理</a><a href="#/reviews">评价互动</a></nav>
      <div class="store-account"><span>欢迎，{{ session.account?.nickname || session.account?.username }}</span><button class="text-btn" @click="logout">退出</button></div>
    </header>
    <slot />
  </div>
</template>
