<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { api, jsonBody } from '../api/client'
import { session } from '../stores/session'
import type { Product } from '../types'

const products = ref<Product[]>([])
const error = ref('')
const saving = ref(false)
const imageFile = ref<File | null>(null)
const previewUrl = ref('')
const editingId = ref<number | null>(null)
const form = ref({ name: '', category: '', description: '', price: 0, stock: 0, image: '' })

async function load() {
  if (!session.account) return
  products.value = await api<Product[]>(`/api/products/merchant/${session.account.id}`)
}

function resetForm() {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  previewUrl.value = ''
  editingId.value = null
  imageFile.value = null
  form.value = { name: '', category: '', description: '', price: 0, stock: 0, image: '' }
}

function selectImage(event: Event) {
  if (previewUrl.value) URL.revokeObjectURL(previewUrl.value)
  imageFile.value = (event.target as HTMLInputElement).files?.[0] || null
  previewUrl.value = imageFile.value ? URL.createObjectURL(imageFile.value) : ''
}

function edit(product: Product) {
  editingId.value = product.id
  imageFile.value = null
  form.value = { name: product.name, category: product.category, description: product.description, price: product.price, stock: product.stock, image: product.image || '' }
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

async function save() {
  if (!session.account) return
  saving.value = true
  error.value = ''
  try {
    let image = form.value.image
    if (imageFile.value) {
      const body = new FormData()
      body.append('file', imageFile.value)
      const uploaded = await api<{ url: string }>('/api/uploads/images', { method: 'POST', body })
      image = uploaded.url
    }
    const data = { ...form.value, image, merchantId: session.account.id, status: 'ON_SALE' }
    await api(editingId.value ? `/api/products/${editingId.value}` : '/api/products', {
      method: editingId.value ? 'PUT' : 'POST',
      ...jsonBody(data),
    })
    resetForm()
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '保存商品失败'
  } finally {
    saving.value = false
  }
}

async function changeStatus(product: Product) {
  try {
    const status = product.status === 'ON_SALE' ? 'OFF_SALE' : 'ON_SALE'
    await api(`/api/products/${product.id}`, { method: 'PUT', ...jsonBody({ ...product, status }) })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '更新商品状态失败'
  }
}

async function remove(product: Product) {
  if (!window.confirm(`确定删除“${product.name}”吗？`)) return
  try {
    await api(`/api/products/${product.id}`, { method: 'DELETE' })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '删除商品失败'
  }
}

onMounted(() => load().catch(cause => { error.value = cause instanceof Error ? cause.message : '商品加载失败' }))
onUnmounted(() => { if (previewUrl.value) URL.revokeObjectURL(previewUrl.value) })
</script>

<template>
  <main class="portal-page">
    <div class="section-title"><div><p class="eyebrow">YOUR CRAFTS</p><h1>商品管理</h1></div><span>共 {{ products.length }} 件</span></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <form class="product-editor" @submit.prevent="save">
      <div class="section-title"><h2>{{ editingId ? '编辑商品' : '发布新商品' }}</h2><button v-if="editingId" type="button" class="text-btn" @click="resetForm">取消编辑</button></div>
      <div class="editor-grid">
        <label>商品名称<input v-model="form.name" required maxlength="160"></label>
        <label>分类<input v-model="form.category" required placeholder="如：漆器、陶艺"></label>
        <label>价格<input v-model.number="form.price" type="number" min="0.01" step="0.01" required></label>
        <label>库存<input v-model.number="form.stock" type="number" min="0" required></label>
        <label class="editor-wide">商品描述<textarea v-model="form.description" required rows="3"></textarea></label>
        <label class="editor-wide">商品图片（JPG/PNG/WEBP/GIF，最大 5MB）<input type="file" accept="image/jpeg,image/png,image/webp,image/gif" @change="selectImage"></label>
      </div>
      <img v-if="previewUrl" class="upload-preview" :src="previewUrl" alt="图片预览">
      <img v-else-if="form.image" class="upload-preview" :src="form.image" alt="商品图片">
      <button class="primary" :disabled="saving">{{ saving ? '保存中…' : editingId ? '保存修改' : '发布商品' }}</button>
    </form>
    <section class="merchant-product-list">
      <article v-for="product in products" :key="product.id" class="merchant-product-row">
        <img v-if="product.image" :src="product.image" :alt="product.name"><div v-else class="merchant-product-placeholder">{{ product.category }}</div>
        <div class="merchant-product-copy"><h3>{{ product.name }}</h3><span>{{ product.category }} · ¥{{ Number(product.price).toFixed(2) }} · 库存 {{ product.stock }}</span></div>
        <span class="order-status">{{ product.status === 'ON_SALE' ? '销售中' : '已下架' }}</span>
        <button class="secondary" @click="edit(product)">编辑</button><button class="text-btn" @click="changeStatus(product)">{{ product.status === 'ON_SALE' ? '下架' : '上架' }}</button><button class="text-btn danger-text" @click="remove(product)">删除</button>
      </article>
      <p v-if="!products.length" class="empty-state">还没有发布商品，请使用上方表单发布。</p>
    </section>
  </main>
</template>
