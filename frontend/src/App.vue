<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { api } from './api/client'
import { session } from './stores/session'
import { cartState } from './stores/cart'
import StoreLayout from './layouts/StoreLayout.vue'
import MerchantLayout from './layouts/MerchantLayout.vue'
import AdminLayout from './layouts/AdminLayout.vue'
import LoginView from './views/LoginView.vue'
import RegisterView from './views/RegisterView.vue'
import HomeView from './views/HomeView.vue'
import CartView from './views/CartView.vue'
import ProfileView from './views/ProfileView.vue'
import ProductDetailView from './views/ProductDetailView.vue'
import ReviewsView from './views/ReviewsView.vue'
import MerchantProductsView from './views/MerchantProductsView.vue'
import MerchantOrdersView from './views/MerchantOrdersView.vue'
import AdminView from './views/AdminView.vue'
import MerchantHomeView from './views/MerchantHomeView.vue'
import type { CartItem } from './types'

const route = ref(location.hash || '#/login')
function guardRoute() {
  const path = location.hash || '#/login'
  if (!session.account && !path.startsWith('#/login') && !path.startsWith('#/register')) {
    location.hash = '#/login'
    return
  }
  if (session.account?.role === 'ADMIN' && !path.startsWith('#/admin') && !path.startsWith('#/login')) {
    location.hash = '#/admin'
    return
  }
  if (session.account?.role === 'MERCHANT' && !path.startsWith('#/merchant') && !path.startsWith('#/reviews') && !path.startsWith('#/login')) {
    location.hash = '#/merchant'
    return
  }
  if (session.account?.role === 'USER' && (path.startsWith('#/admin') || path.startsWith('#/merchant'))) {
    location.hash = '#/products'
    return
  }
  route.value = path
}

const page = computed(() => {
  const path = route.value.split('?')[0]
  if (path.startsWith('#/register')) return RegisterView
  if (path.startsWith('#/products/')) return ProductDetailView
  if (path === '#/cart') return CartView
  if (path === '#/profile') return ProfileView
  if (path === '#/reviews') return ReviewsView
  if (path.startsWith('#/merchant/products')) return MerchantProductsView
  if (path.startsWith('#/merchant/orders')) return MerchantOrdersView
  if (path === '#/merchant' || path === '#/merchant/') return MerchantHomeView
  if (path.startsWith('#/merchant')) return MerchantProductsView
  if (path.startsWith('#/admin')) return AdminView
  if (path === '#/products' || path === '#/') return HomeView
  return LoginView
})

const layout = computed(() => route.value.startsWith('#/admin') ? 'admin' : route.value.startsWith('#/merchant') ? 'merchant' : route.value.startsWith('#/login') || route.value.startsWith('#/register') ? 'none' : 'store')
function onHashChange() {
  guardRoute()
}

onMounted(() => {
  window.addEventListener('hashchange', onHashChange)
  guardRoute()
  if (session.account?.role === 'USER') {
    api<CartItem[]>(`/api/cart?userId=${session.account.id}`)
      .then(items => { cartState.count = items.reduce((sum, item) => sum + item.quantity, 0) })
      .catch(() => { cartState.count = 0 })
  }
})
onUnmounted(() => window.removeEventListener('hashchange', onHashChange))
</script>

<template>
  <AdminLayout v-if="layout === 'admin'"><component :is="page" /></AdminLayout>
  <MerchantLayout v-else-if="layout === 'merchant'"><component :is="page" /></MerchantLayout>
  <StoreLayout v-else-if="layout === 'store'"><component :is="page" /></StoreLayout>
  <component v-else :is="page" />
</template>
