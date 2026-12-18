<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { api, jsonBody } from '../api/client'
import type { Product, Review, SalesOrder } from '../types'

type Row = Record<string, unknown> & { id: number }
const currentHash = ref(location.hash)
const key = computed(() => currentHash.value.split('/')[2] || '')
const titles: Record<string, string> = { products: '商品管理', orders: '订单交易', reviews: '评价互动', returns: '售后退款', merchants: '商家管理', users: '用户管理', banners: '轮播管理' }
const title = computed(() => titles[key.value] || '平台数据概览')
const rows = ref<Row[]>([])
const counts = ref({ products: 0, orders: 0, users: 0, reviews: 0 })
const error = ref('')
const bannerForm = ref({ title: '', imageUrl: '', linkUrl: '', sortOrder: 0, status: 'ACTIVE' })

function updateHash() {
  currentHash.value = location.hash
  void load()
}

async function load() {
  error.value = ''
  try {
    if (!key.value) {
      const [products, orders, users, reviews] = await Promise.all([
        api<Product[]>('/api/products'), api<SalesOrder[]>('/api/orders'), api<Row[]>('/api/users'), api<Review[]>('/api/reviews'),
      ])
      counts.value = { products: products.length, orders: orders.length, users: users.length, reviews: reviews.length }
      rows.value = []
      return
    }
    const endpoint: Record<string, string> = {
      products: '/api/products', orders: '/api/orders', reviews: '/api/reviews', returns: '/api/returns',
      merchants: '/api/users', users: '/api/users', banners: '/api/banners',
    }
    const data = await api<Row[]>(endpoint[key.value])
    rows.value = key.value === 'merchants'
      ? data.filter(row => row.role === 'MERCHANT')
      : key.value === 'users' ? data.filter(row => row.role !== 'MERCHANT') : data
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '管理数据加载失败'
  }
}

async function act(row: Row, action: string) {
  try {
    const id = row.id
    if (key.value === 'orders' && action === '发货') await api(`/api/orders/${id}/ship`, { method: 'PUT' })
    else if (key.value === 'orders' && action === '删除') await api(`/api/orders/${id}`, { method: 'DELETE' })
    else if (key.value === 'returns') await api(`/api/returns/${id}`, { method: 'PUT', ...jsonBody({ ...row, status: action === '同意售后' ? 'APPROVED' : 'REJECTED' }) })
    else if (key.value === 'products' && action === '删除') await api(`/api/products/${id}`, { method: 'DELETE' })
    else if (key.value === 'products') await api(`/api/products/${id}`, { method: 'PUT', ...jsonBody({ ...row, status: row.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE' }) })
    else if (key.value === 'reviews') await api(`/api/reviews/${id}`, { method: 'DELETE' })
    else if (key.value === 'banners') await api(`/api/banners/${id}`, { method: 'DELETE' })
    else if (['users', 'merchants'].includes(key.value)) await api(`/api/users/${id}`, { method: 'PUT', ...jsonBody({ ...row, status: row.status === 'ACTIVE' ? 'DISABLED' : 'ACTIVE' }) })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '操作失败'
  }
}

function actions(row: Row) {
  if (key.value === 'orders') return row.status === 'PAID' ? ['发货', '删除'] : ['删除']
  if (key.value === 'returns') return ['同意售后', '拒绝售后']
  if (key.value === 'products') return [row.status === 'ON_SALE' ? '下架' : '上架', '删除']
  if (key.value === 'reviews' || key.value === 'banners') return ['删除']
  if (['users', 'merchants'].includes(key.value)) return [row.status === 'ACTIVE' ? '停用' : '启用']
  return []
}

function perform(row: Row, label: string) {
  const action = label === '下架' || label === '上架' ? '切换状态' : label
  void act(row, action)
}

async function createBanner() {
  try {
    await api('/api/banners', { method: 'POST', ...jsonBody(bannerForm.value) })
    bannerForm.value = { title: '', imageUrl: '', linkUrl: '', sortOrder: 0, status: 'ACTIVE' }
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '创建轮播失败'
  }
}

onMounted(() => {
  window.addEventListener('hashchange', updateHash)
  void load()
})
onUnmounted(() => window.removeEventListener('hashchange', updateHash))
</script>

<template>
  <div class="admin-page">
    <div class="section-title"><div><p class="eyebrow">FENGWU · ADMIN</p><h1>{{ title }}</h1></div></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <form v-if="key === 'banners'" class="banner-form" @submit.prevent="createBanner">
      <h2>添加首页轮播</h2><div class="editor-grid"><label>标题<input v-model="bannerForm.title" required></label><label>排序<input v-model.number="bannerForm.sortOrder" type="number"></label><label class="editor-wide">图片地址<input v-model="bannerForm.imageUrl" required placeholder="图片 URL"></label><label class="editor-wide">跳转地址<input v-model="bannerForm.linkUrl" placeholder="#/products"></label></div><button class="primary">添加轮播</button>
    </form>
    <section v-if="!key" class="metrics-grid">
      <a href="#/admin/products" class="metric-card"><span>在售商品</span><strong>{{ counts.products }}</strong><small>查看商品管理 →</small></a>
      <a href="#/admin/orders" class="metric-card"><span>平台订单</span><strong>{{ counts.orders }}</strong><small>查看订单交易 →</small></a>
      <a href="#/admin/users" class="metric-card"><span>注册用户</span><strong>{{ counts.users }}</strong><small>查看用户管理 →</small></a>
      <a href="#/admin/reviews" class="metric-card"><span>用户评价</span><strong>{{ counts.reviews }}</strong><small>查看评价互动 →</small></a>
      <div class="admin-shortcuts"><h2>平台运营</h2><a href="#/admin/merchants">审核/管理商家 →</a><a href="#/admin/returns">处理售后申请 →</a><a href="#/admin/banners">管理首页轮播 →</a></div>
    </section>
    <section v-else class="admin-table-wrap">
      <table v-if="rows.length"><thead><tr><th v-for="field in Object.keys(rows[0]).filter(k => !['password','passwordHash'].includes(k)).slice(0, 6)" :key="field">{{ field }}</th><th>操作</th></tr></thead>
        <tbody><tr v-for="row in rows" :key="row.id"><td v-for="field in Object.keys(rows[0]).filter(k => !['password','passwordHash'].includes(k)).slice(0, 6)" :key="field">{{ String(row[field] ?? '—') }}</td><td><button v-for="label in actions(row)" :key="label" class="text-btn" @click="perform(row,label)">{{ label }}</button></td></tr></tbody>
      </table>
      <p v-else class="empty-state">暂无{{ title }}数据</p>
    </section>
  </div>
</template>
