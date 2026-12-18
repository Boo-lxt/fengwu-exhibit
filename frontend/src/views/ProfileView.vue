<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api, jsonBody } from '../api/client'
import { session } from '../stores/session'
import type { Product, Review, SalesOrder, ShippingAddress } from '../types'

const addresses = ref<ShippingAddress[]>([])
const orders = ref<SalesOrder[]>([])
const products = ref<Product[]>([])
const reviews = ref<Review[]>([])
const error = ref('')
const reviewOrder = ref<SalesOrder | null>(null)
const rating = ref(5)
const content = ref('')
const form = ref({ receiver: '', phone: '', province: '', city: '', district: '', detail: '' })
const completedOrders = computed(() => orders.value.filter(order => order.status === 'COMPLETED'))

async function load() {
  if (!session.account) return
  const [a, o, p, r] = await Promise.all([
    api<ShippingAddress[]>(`/api/addresses?userId=${session.account.id}`),
    api<SalesOrder[]>(`/api/orders/user/${session.account.id}`),
    api<Product[]>('/api/products'),
    api<Review[]>('/api/reviews'),
  ])
  addresses.value = a; orders.value = o; products.value = p; reviews.value = r
}

async function addAddress() {
  if (!session.account) return
  error.value = ''
  try {
    await api('/api/addresses?userId=' + session.account.id, {
      method: 'POST', ...jsonBody({ ...form.value, isDefault: addresses.value.length === 0 }),
    })
    form.value = { receiver: '', phone: '', province: '', city: '', district: '', detail: '' }
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '保存地址失败'
  }
}

async function deleteAddress(id: number) {
  try {
    await api(`/api/addresses/${id}`, { method: 'DELETE' })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '删除地址失败'
  }
}

async function pay(order: SalesOrder) {
  try {
    await api(`/api/orders/${order.id}/pay`, { method: 'PUT' })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '支付失败'
  }
}

async function confirmReceived(order: SalesOrder) {
  try {
    await api(`/api/orders/${order.id}/complete`, { method: 'PUT' })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '确认收货失败'
  }
}

async function requestReturn(order: SalesOrder) {
  const reason = window.prompt('请填写退款/售后原因')
  if (!reason?.trim()) return
  try {
    await api('/api/returns', { method: 'POST', ...jsonBody({ orderId: order.id, reason: reason.trim(), status: 'PENDING' }) })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '申请售后失败'
  }
}

async function submitReview() {
  if (!session.account || !reviewOrder.value) return
  try {
    await api('/api/reviews', {
      method: 'POST',
      ...jsonBody({ userId: session.account.id, productId: reviewOrder.value.productId, rating: rating.value, content: content.value }),
    })
    reviewOrder.value = null
    content.value = ''
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '提交评价失败'
  }
}

onMounted(() => load().catch(cause => { error.value = cause instanceof Error ? cause.message : '个人中心加载失败' }))
</script>

<template>
  <main class="page-container">
    <div class="section-title"><div><p class="eyebrow">MY ACCOUNT</p><h1>个人中心</h1></div><span>{{ session.account?.nickname || session.account?.username }}</span></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <section class="profile-section">
      <div class="section-title"><h2>我的订单</h2><a href="#/reviews">评价互动 →</a></div>
      <div v-if="orders.length" class="profile-list">
        <article v-for="order in orders" :key="order.id" class="profile-order">
          <div><small>{{ order.orderNo }}</small><h3>{{ products.find(p => p.id === order.productId)?.name || '商品' }}</h3><span>数量 {{ order.quantity }} · ¥{{ Number(order.amount).toFixed(2) }}</span></div>
          <span class="order-status">{{ order.status }}</span>
          <div class="order-actions">
            <button v-if="order.status === 'PENDING_PAY'" class="secondary" @click="pay(order)">模拟支付</button>
            <button v-if="order.status === 'SHIPPED'" class="secondary" @click="confirmReceived(order)">确认收货</button>
            <button v-if="completedOrders.some(item => item.id === order.id) && !reviews.some(review => review.productId === order.productId && review.userId === session.account?.id)" class="text-btn" @click="reviewOrder = order">评价商品</button>
            <button v-if="['PAID','SHIPPED','COMPLETED'].includes(order.status)" class="text-btn" @click="requestReturn(order)">申请售后</button>
          </div>
        </article>
      </div>
      <p v-else class="empty-state">还没有订单，<a href="#/products">去逛逛</a></p>
    </section>
    <section class="profile-section">
      <div class="section-title"><h2>收货地址</h2><span>{{ addresses.length }} 个地址</span></div>
      <div class="address-list"><article v-for="address in addresses" :key="address.id" class="address-card"><b>{{ address.receiver }}</b><span>{{ address.phone }}</span><p>{{ address.province }}{{ address.city }}{{ address.district }}{{ address.detail }}</p><em v-if="address.isDefault">默认</em><button class="text-btn" @click="deleteAddress(address.id)">删除</button></article></div>
      <form class="address-form" @submit.prevent="addAddress">
        <h3>添加新地址</h3><div class="address-form-grid"><input v-model="form.receiver" required placeholder="收货人"><input v-model="form.phone" required placeholder="手机号"><input v-model="form.province" placeholder="省份"><input v-model="form.city" placeholder="城市"><input v-model="form.district" placeholder="区县"><input v-model="form.detail" required placeholder="详细地址"></div><button class="primary">保存地址</button>
      </form>
    </section>
    <div v-if="reviewOrder" class="modal-backdrop" @click.self="reviewOrder = null"><form class="modal-card" @submit.prevent="submitReview"><h2>评价商品</h2><label>评分<select v-model.number="rating"><option :value="5">5 星</option><option :value="4">4 星</option><option :value="3">3 星</option><option :value="2">2 星</option><option :value="1">1 星</option></select></label><label>评价内容<textarea v-model="content" required minlength="2"></textarea></label><button class="primary">提交评价</button></form></div>
  </main>
</template>
