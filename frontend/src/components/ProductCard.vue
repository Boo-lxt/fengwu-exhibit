<script setup lang="ts">
import { ref } from 'vue'
import { api, jsonBody } from '../api/client'
import { cartState } from '../stores/cart'
import { session } from '../stores/session'
import type { CartItem } from '../types'
import type { Product } from '../types'
defineProps<{ product: Product }>()
const message = ref('')
function imageUrl(path: string | null) {
  return path || ''
}
async function addToCart(product: Product) {
  if (!session.account) {
    location.hash = '#/login'
    return
  }
  try {
    await api(`/api/cart?userId=${session.account.id}`, {
      method: 'POST',
      ...jsonBody({ productId: product.id, quantity: 1 }),
    })
    const items = await api<CartItem[]>(`/api/cart?userId=${session.account.id}`)
    cartState.count = items.reduce((sum, item) => sum + item.quantity, 0)
    message.value = '已加入购物车'
    window.setTimeout(() => { message.value = '' }, 2200)
  } catch (cause) {
    message.value = cause instanceof Error ? cause.message : '加入购物车失败'
  }
}
</script>

<template>
  <article class="store-product">
    <a class="product-art" :href="`#/products/${product.id}`">
      <img v-if="imageUrl(product.image)" :src="imageUrl(product.image)" :alt="product.name">
      <span v-else class="product-placeholder">{{ product.category }}</span>
      <span class="craft-badge">风物匠选</span>
    </a>
    <div class="product-info">
      <small>{{ product.category }}</small>
      <a :href="`#/products/${product.id}`"><h3>{{ product.name }}</h3></a>
      <p>{{ product.description }}</p>
      <div class="product-card-actions"><strong>¥{{ Number(product.price).toFixed(2) }}</strong><a class="product-more" :href="`#/products/${product.id}`">查看详情 →</a><button class="add-cart-button" :disabled="product.stock <= 0" @click="addToCart(product)">{{ product.stock > 0 ? '加入购物车' : '暂时售罄' }}</button></div>
      <small v-if="message" class="cart-feedback">{{ message }}</small>
    </div>
  </article>
</template>
