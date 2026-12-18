<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api/client'
import { session } from '../stores/session'
import type { Product, SalesOrder } from '../types'

const products = ref<Product[]>([])
const orders = ref<SalesOrder[]>([])
const error = ref('')
onMounted(async () => {
  if (!session.account) return
  try {
    const mine = await api<Product[]>(`/api/products/merchant/${session.account.id}`)
    products.value = mine
    const productIds = new Set(mine.map(product => product.id))
    orders.value = (await api<SalesOrder[]>('/api/orders')).filter(order => productIds.has(order.productId))
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '工作台加载失败'
  }
})
</script>

<template>
  <main class="portal-page">
    <div class="section-title"><div><p class="eyebrow">MERCHANT STUDIO</p><h1>商家工作台</h1><p>欢迎回来，{{ session.account?.nickname || session.account?.username }}</p></div></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <div class="merchant-metrics"><article><span>我的商品</span><strong>{{ products.length }}</strong></article><article><span>我的订单</span><strong>{{ orders.length }}</strong></article><article><span>待发货</span><strong>{{ orders.filter(order => order.status === 'PAID').length }}</strong></article></div>
    <div class="merchant-shortcuts"><a href="#/merchant/products"><b>商品管理</b><span>发布商品、上传图片、调整库存与上下架 →</span></a><a href="#/merchant/orders"><b>订单管理</b><span>查看买家订单并处理发货 →</span></a><a href="#/reviews"><b>评价互动</b><span>浏览顾客对风物好物的真实分享 →</span></a></div>
  </main>
</template>
