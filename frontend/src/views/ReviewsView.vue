<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api } from '../api/client'
import type { Product, Review } from '../types'

const reviews = ref<Review[]>([])
const products = ref<Product[]>([])
const error = ref('')
onMounted(async () => {
  try {
    ;[reviews.value, products.value] = await Promise.all([api<Review[]>('/api/reviews'), api<Product[]>('/api/products')])
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '评价加载失败'
  }
})
</script>

<template>
  <main class="page-container">
    <div class="section-title"><div><p class="eyebrow">COMMUNITY STORIES</p><h1>评价互动</h1></div><a href="#/profile">去个人中心评价已购商品 →</a></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <div v-if="reviews.length" class="reviews-grid">
      <article v-for="review in reviews" :key="review.id" class="review-card">
        <div class="review-card-top"><div class="review-avatar">匠</div><div><b>风物体验官 #{{ review.userId }}</b><small>{{ products.find(p => p.id === review.productId)?.name || '匠心好物' }}</small></div></div>
        <div class="review-stars">{{ '★'.repeat(review.rating) }}{{ '☆'.repeat(5 - review.rating) }}</div>
        <p>{{ review.content }}</p><a :href="`#/products/${review.productId}`">查看商品 →</a>
      </article>
    </div>
    <div v-else class="empty-panel"><h2>期待你的第一条分享</h2><p>完成订单后，在个人中心留下评价，和大家交流手作体验。</p><a href="#/products" class="primary">去发现好物</a></div>
  </main>
</template>
