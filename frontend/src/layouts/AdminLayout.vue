<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { session, setAccount } from '../stores/session'
function logout() {
  setAccount(null)
  location.hash = '#/login'
}
const links = [
  ['数据概览', '#/admin'],
  ['商品管理', '#/admin/products'],
  ['订单交易', '#/admin/orders'],
  ['评价互动', '#/admin/reviews'],
  ['售后退款', '#/admin/returns'],
  ['商家管理', '#/admin/merchants'],
  ['用户管理', '#/admin/users'],
  ['轮播管理', '#/admin/banners'],
]
const currentHash = ref(location.hash)
function isActive(href: string) { return currentHash.value === href }
function updateHash() { currentHash.value = location.hash }
onMounted(() => window.addEventListener('hashchange', updateHash))
onUnmounted(() => window.removeEventListener('hashchange', updateHash))
</script>

<template>
  <div class="shell">
    <aside class="sidebar">
      <a class="brand" href="#/admin"><div class="brand-mark">匠</div><div><strong>风物匠集</strong><span>平台管理</span></div></a>
      <nav><a v-for="[label, href] in links" :key="href" :href="href" :class="{ active: isActive(href) }">{{ label }}</a></nav>
      <div class="side-footer"><div class="avatar">管</div><div><strong>{{ session.account?.nickname }}</strong><span>{{ session.account?.username }}</span></div><button @click="logout">退出</button></div>
    </aside>
    <main class="admin-main"><slot /></main>
  </div>
</template>
