<script setup lang="ts">
import { computed, onUnmounted, ref, watch } from 'vue'
import { api } from '../api/client'
import { jsonBody } from '../api/client'
import { cartState } from '../stores/cart'
import { session } from '../stores/session'
import ProductCard from '../components/ProductCard.vue'
import type { CartItem, Product, Review } from '../types'

const product = ref<Product | null>(null)
const reviews = ref<Review[]>([])
const related = ref<Product[]>([])
const error = ref('')
const feedback = ref('')
const currentHash = ref(location.hash)
const id = computed(() => Number(currentHash.value.split('/').pop()))

async function load() {
  try {
    const [item, allReviews, allProducts] = await Promise.all([
      api<Product>(`/api/products/${id.value}`),
      api<Review[]>('/api/reviews'),
      api<Product[]>('/api/products'),
    ])
    product.value = item
    reviews.value = allReviews.filter(review => review.productId === id.value)
    related.value = allProducts.filter(other => other.category === item.category && other.id !== id.value).slice(0, 4)
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '商品加载失败'
  }
}
function updateHash() { currentHash.value = location.hash }
watch(id, () => { void load() }, { immediate: true })
window.addEventListener('hashchange', updateHash)
onUnmounted(() => window.removeEventListener('hashchange', updateHash))

async function addToCart() {
  if (!product.value || !session.account) {
    location.hash = '#/login'
    return
  }
  try {
    await api(`/api/cart?userId=${session.account.id}`, {
      method: 'POST', ...jsonBody({ productId: product.value.id, quantity: 1 }),
    })
    const items = await api<CartItem[]>(`/api/cart?userId=${session.account.id}`)
    cartState.count = items.reduce((sum, item) => sum + item.quantity, 0)
    feedback.value = '已加入购物车'
  } catch (cause) {
    feedback.value = cause instanceof Error ? cause.message : '加入购物车失败'
  }
}
</script>

<template>
  <main class="page-container">
    <p v-if="error" class="form-error">{{ error }}</p>
    <a class="back-link" href="#/products">← 返回商城</a>
    <section v-if="product" class="detail-card">
      <div class="detail-image">
        <img v-if="product.image" :src="product.image" :alt="product.name">
        <span v-else class="product-placeholder">{{ product.category }}</span>
      </div>
      <div class="detail-copy">
        <p class="eyebrow">{{ product.category }} · 匠心手作</p><h1>{{ product.name }}</h1>
        <p>{{ product.description }}</p><strong class="detail-price">¥{{ Number(product.price).toFixed(2) }}</strong>
        <p>库存：{{ product.stock }} 件</p>
        <button class="primary" :disabled="product.stock <= 0" @click="addToCart">加入购物车</button>
        <a class="detail-cart-link" href="#/cart">前往购物车 →</a><p v-if="feedback" class="cart-feedback">{{ feedback }}</p>
      </div>
    </section>
    <section v-if="product" class="detail-reviews">
      <div class="section-title"><div><p class="eyebrow">CUSTOMER VOICES</p><h2>评价互动</h2></div><a href="#/reviews">查看全部评价 →</a></div>
      <article v-for="review in reviews" :key="review.id" class="review-card"><div class="review-stars">{{ '★'.repeat(review.rating) }}{{ '☆'.repeat(5 - review.rating) }}</div><p>{{ review.content }}</p><small>用户 #{{ review.userId }}</small></article>
      <p v-if="reviews.length === 0" class="empty-state">还没有评价，欢迎成为第一个分享体验的人。</p>
    </section>
    <section v-if="related.length" class="related-products"><div class="section-title"><h2>同类好物</h2></div><div class="product-grid"><ProductCard v-for="item in related" :key="item.id" :product="item" /></div></section>
  </main>
</template>
