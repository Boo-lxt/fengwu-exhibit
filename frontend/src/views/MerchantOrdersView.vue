<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api/client'
import { session } from '../stores/session'
import type { Product, SalesOrder } from '../types'

const rows = ref<Array<{ order: SalesOrder; product?: Product }>>([])
const error = ref('')

async function load() {
  if (!session.account) return
  const [products, orders] = await Promise.all([api<Product[]>(`/api/products/merchant/${session.account.id}`), api<SalesOrder[]>('/api/orders')])
  const owned = new Set(products.map(product => product.id))
  rows.value = orders.filter(order => owned.has(order.productId)).map(order => ({ order, product: products.find(product => product.id === order.productId) }))
}

async function ship(order: SalesOrder) {
  try {
    await api(`/api/orders/${order.id}/ship`, { method: 'PUT' })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '发货失败'
  }
}
onMounted(() => load().catch(cause => { error.value = cause instanceof Error ? cause.message : '订单加载失败' }))
</script>

<template>
  <main class="portal-page">
    <div class="section-title"><div><p class="eyebrow">FULFILLMENT</p><h1>订单管理</h1></div><span>{{ rows.length }} 笔订单</span></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <div v-if="rows.length" class="profile-list">
      <article v-for="{ order, product } in rows" :key="order.id" class="profile-order">
        <div><small>{{ order.orderNo }}</small><h3>{{ product?.name || '商品' }}</h3><span>用户 #{{ order.userId }} · {{ order.quantity }} 件 · ¥{{ Number(order.amount).toFixed(2) }}</span></div>
        <span class="order-status">{{ order.status }}</span><button v-if="order.status === 'PAID'" class="primary" @click="ship(order)">确认发货</button>
      </article>
    </div>
    <div v-else class="empty-panel"><h2>暂无订单</h2><p>商品产生订单后，会显示在这里。</p><a class="secondary-link" href="#/merchant/products">管理商品 →</a></div>
  </main>
</template>
