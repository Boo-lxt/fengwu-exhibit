<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api } from '../api/client'
import ProductCard from '../components/ProductCard.vue'
import type { Product } from '../types'

const products = ref<Product[]>([])
const query = ref('')
const category = ref('全部')
const error = ref('')
const categories = computed(() => ['全部', ...new Set(products.value.map(item => item.category).filter(Boolean))])
const filtered = computed(() => products.value.filter(item => {
  const search = query.value.trim().toLowerCase()
  const matchesText = !search || `${item.name} ${item.category} ${item.description}`.toLowerCase().includes(search)
  return matchesText && (category.value === '全部' || item.category === category.value) && item.status === 'ON_SALE'
}))

onMounted(async () => {
  try {
    products.value = await api<Product[]>('/api/products')
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '商品加载失败'
  }
})
</script>

<template>
  <main>
    <section class="craft-hero">
      <div><p class="eyebrow">A GATHERING OF CRAFTS</p><h1>让传统手艺，<br>走进日常生活。</h1><p>精选匠心手作，收藏东方风物。</p><a class="hero-cta" href="#catalog">开始寻宝 <span>→</span></a></div>
      <div class="hero-seal">风物<br>匠集</div>
    </section>
    <section class="catalog-section" id="catalog">
      <div class="section-title"><div><p class="eyebrow">CURATED FOR YOU</p><h2>寻一件称心好物</h2></div><a href="#reviews">看看大家怎么说 →</a></div>
      <form class="product-search" @submit.prevent>
        <span>⌕</span><input v-model="query" placeholder="搜索商品、分类或手作技艺"><button type="submit">搜索</button>
      </form>
      <div class="category-filter"><button v-for="item in categories" :key="item" :class="{ active: category === item }" @click="category = item">{{ item }}</button></div>
      <p v-if="error" class="form-error">{{ error }}</p>
      <div v-if="filtered.length" class="product-grid"><ProductCard v-for="product in filtered" :key="product.id" :product="product" /></div>
      <div v-else class="empty-state">没有找到符合条件的商品，试试其他关键词。</div>
    </section>
    <section class="review-promo"><div><p class="eyebrow">CRAFTS & STORIES</p><h2>每件手作，都有自己的故事</h2><p>去评价互动看看买家分享，也欢迎你留下真实体验。</p></div><a class="secondary-link" href="#reviews">进入评价互动 →</a></section>
  </main>
</template>
