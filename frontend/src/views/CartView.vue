<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { api, jsonBody } from '../api/client'
import { cartState } from '../stores/cart'
import { session } from '../stores/session'
import type { CartItem, Product, ShippingAddress } from '../types'

type CartRow = { item: CartItem; product: Product }
const rows = ref<CartRow[]>([])
const addresses = ref<ShippingAddress[]>([])
const selectedAddress = ref<number | null>(null)
const error = ref('')
const busy = ref(false)
const total = computed(() => rows.value.reduce((sum, row) => sum + Number(row.product.price) * row.item.quantity, 0))

async function load() {
  if (!session.account) return
  const [cart, products, savedAddresses] = await Promise.all([
    api<CartItem[]>(`/api/cart?userId=${session.account.id}`),
    api<Product[]>('/api/products'),
    api<ShippingAddress[]>(`/api/addresses?userId=${session.account.id}`),
  ])
  rows.value = cart.flatMap(item => {
    const product = products.find(candidate => candidate.id === item.productId)
    return product ? [{ item, product }] : []
  })
  addresses.value = savedAddresses
  selectedAddress.value = savedAddresses.find(address => address.isDefault)?.id ?? savedAddresses[0]?.id ?? null
  cartState.count = cart.reduce((sum, item) => sum + item.quantity, 0)
}

async function setQuantity(row: CartRow, quantity: number) {
  try {
    await api(`/api/cart/${row.item.id}`, { method: 'PUT', ...jsonBody({ quantity }) })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '更新购物车失败'
  }
}

async function remove(row: CartRow) {
  try {
    await api(`/api/cart/${row.item.id}`, { method: 'DELETE' })
    await load()
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '删除商品失败'
  }
}

async function checkout() {
  if (!session.account || rows.value.length === 0) return
  if (!selectedAddress.value) {
    error.value = '请先在个人中心添加收货地址'
    return
  }
  busy.value = true
  error.value = ''
  try {
    await api('/api/orders/checkout', {
      method: 'POST',
      ...jsonBody({
        userId: session.account.id,
        addressId: selectedAddress.value,
        items: rows.value.map(row => ({ productId: row.product.id, quantity: row.item.quantity })),
      }),
    })
    await api(`/api/cart/user/${session.account.id}`, { method: 'DELETE' })
    cartState.count = 0
    location.hash = '#/profile'
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '下单失败'
  } finally {
    busy.value = false
  }
}

onMounted(() => load().catch(cause => { error.value = cause instanceof Error ? cause.message : '购物车加载失败' }))
</script>

<template>
  <main class="page-container">
    <div class="section-title"><div><p class="eyebrow">YOUR SELECTION</p><h1>我的购物车</h1></div><a href="#/products">继续逛逛 →</a></div>
    <p v-if="error" class="form-error">{{ error }}</p>
    <section v-if="rows.length" class="cart-page-grid">
      <div class="cart-list">
        <article v-for="row in rows" :key="row.item.id" class="cart-product-row">
          <a class="cart-product-image" :href="`#/products/${row.product.id}`"><img v-if="row.product.image" :src="row.product.image" :alt="row.product.name"><span v-else>{{ row.product.category }}</span></a>
          <div class="cart-product-detail"><small>{{ row.product.category }}</small><a :href="`#/products/${row.product.id}`"><h3>{{ row.product.name }}</h3></a><p>¥{{ Number(row.product.price).toFixed(2) }}</p></div>
          <div class="quantity-control"><button :disabled="row.item.quantity <= 1" @click="setQuantity(row, row.item.quantity - 1)">−</button><span>{{ row.item.quantity }}</span><button :disabled="row.item.quantity >= row.product.stock" @click="setQuantity(row, row.item.quantity + 1)">＋</button></div>
          <strong>¥{{ (Number(row.product.price) * row.item.quantity).toFixed(2) }}</strong>
          <button class="remove-button" @click="remove(row)">移除</button>
        </article>
      </div>
      <aside class="checkout-card">
        <h2>订单摘要</h2><div class="summary-row"><span>商品金额</span><strong>¥{{ total.toFixed(2) }}</strong></div><div class="summary-row"><span>配送</span><span>包邮</span></div>
        <label>收货地址<select v-model="selectedAddress"><option :value="null" disabled>请选择地址</option><option v-for="address in addresses" :key="address.id" :value="address.id">{{ address.receiver }} {{ address.phone }} · {{ address.city }} {{ address.detail }}</option></select></label>
        <a v-if="addresses.length === 0" href="#/profile" class="address-hint">还没有地址？去个人中心添加</a>
        <div class="summary-total"><span>合计</span><strong>¥{{ total.toFixed(2) }}</strong></div>
        <button class="primary checkout-button" :disabled="busy" @click="checkout">{{ busy ? '提交中…' : '提交订单' }}</button>
      </aside>
    </section>
    <section v-else class="empty-panel"><div class="empty-bag">◇</div><h2>购物车还是空的</h2><p>去风物匠集挑选几件喜欢的手作吧。</p><a class="primary" href="#/products">去逛逛</a></section>
  </main>
</template>
