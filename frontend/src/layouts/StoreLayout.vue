<script setup lang="ts">
import { cartState } from '../stores/cart'
import { session, setAccount } from '../stores/session'
function logout() {
  setAccount(null)
  location.hash = '#/login'
}
</script>

<template>
  <div class="store-layout">
    <header class="store-header">
      <a class="store-logo" href="#/products"><span>匠</span><strong>风物匠集</strong></a>
      <nav class="store-nav">
        <a href="#/products">首页</a>
        <a href="#/products">匠心好物</a>
        <a href="#/reviews">评价互动</a>
      </nav>
      <div class="store-account">
        <a class="cart-button" href="#/cart">购物车 <b>{{ cartState.count }}</b></a>
        <a href="#/profile">{{ session.account?.nickname || session.account?.username }}</a>
        <button class="text-btn" @click="logout">退出</button>
      </div>
    </header>
    <slot />
    <footer class="store-footer">风物匠集 · 让手艺被看见，让好物被珍藏</footer>
  </div>
</template>
