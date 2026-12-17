<script setup lang="ts">
import { computed, ref } from 'vue'

type Section = '首页' | '商品管理' | '订单交易' | '评价互动' | '售后退款' | '商家管理' | '用户前台'
type Role = 'ADMIN' | 'MERCHANT' | 'USER'
type Account = { id: number; username: string; nickname: string; role: Role }
type Product = { id: number; name: string; category: string; description: string; price: number; stock: number; image: string; status: string; sales: number; art: string }
type CartItem = { id: number; userId: number; productId: number; quantity: number }
type Address = { id: number; userId: number; receiver: string; phone: string; province: string; city: string; district: string; detail: string; isDefault: boolean }
type SalesOrder = { id: number; orderNo: string; userId: number; productId: number; quantity: number; amount: number; status: string }
type Review = { id: number; userId: number; productId: number; rating: number; content: string }
type ReturnRequest = { id: number; orderId: number; reason: string; status: string }
type Banner = { id: number; title: string; imageUrl: string; linkUrl: string; sortOrder: number; status: string }
type ManagedUser = { id: number; username: string; nickname: string; phone: string; role: string; status: string }

const active = ref<Section>('首页')
const sections: Section[] = ['首页', '商品管理', '订单交易', '评价互动', '售后退款', '商家管理', '用户前台']
const currentUser = ref<Account | null>(null)
const username = ref('')
const password = ref('')
const loginError = ref('')
const dataError = ref('')
const selectedRole = ref<Role>('USER')
const authMode = ref<'login' | 'register'>('login')
const registerNickname = ref('')
const registerPhone = ref('')
const registerPasswordAgain = ref('')
const products = ref<Product[]>([])
const selectedCategory = ref('全部')
const cartCount = ref(0)
const cartItems = ref<CartItem[]>([])
const addresses = ref<Address[]>([])
const orders = ref<SalesOrder[]>([])
const reviews = ref<Review[]>([])
const returns = ref<ReturnRequest[]>([])
const banners = ref<Banner[]>([])
const managedUsers = ref<ManagedUser[]>([])
const showCart = ref(false)
const showAddress = ref(false)
const showReview = ref(false)
const reviewProductId = ref<number | null>(null)
const reviewRating = ref(5)
const reviewContent = ref('')
const returnOrderId = ref<number | null>(null)
const returnReason = ref('')
const showProductForm = ref(false)
const productForm = ref({ name: '', category: '漆器', description: '', price: 0, stock: 0 })
const categories = computed(() => ['全部', ...new Set(products.value.map(product => product.category).filter(Boolean))])
const visibleProducts = computed(() => products.value.filter(product =>
  (selectedCategory.value === '全部' || product.category === selectedCategory.value)
  && product.status === 'ON_SALE',
))
async function loadProducts() {
  dataError.value = ''
  try {
    const response = await fetch('/api/products')
    if (!response.ok) throw new Error('商品数据加载失败')
    const data = await response.json() as Omit<Product, 'sales' | 'art'>[]
    const sales = [246, 189, 431, 102]
    products.value = data.map((product, index) => ({
      ...product,
      sales: sales[index] ?? 0,
      art: ['box', 'vase', 'basket', 'zhu'][index % 4],
    }))
  } catch {
    products.value = []
    dataError.value = '无法连接后端，请确认 IDEA 中 ExhibitApplication 正在运行。'
  }
}

  async function loadUserData() {
    if (!currentUser.value) return
    const [cartRes, addressRes, orderRes, reviewRes, returnRes] = await Promise.all([
      fetch(`/api/cart?userId=${currentUser.value.id}`),
      fetch(`/api/addresses?userId=${currentUser.value.id}`),
      fetch(currentUser.value.role === 'ADMIN' ? '/api/orders' : `/api/orders/user/${currentUser.value.id}`),
      fetch('/api/reviews'),
      fetch('/api/returns'),
    ])
    cartItems.value = cartRes.ok ? await cartRes.json() : []
    addresses.value = addressRes.ok ? await addressRes.json() : []
    orders.value = orderRes.ok ? await orderRes.json() : []
    reviews.value = reviewRes.ok ? await reviewRes.json() : []
    returns.value = returnRes.ok ? await returnRes.json() : []
    cartCount.value = cartItems.value.reduce((sum, item) => sum + item.quantity, 0)
    const bannerRes = await fetch('/api/banners')
    banners.value = bannerRes.ok ? await bannerRes.json() : []
    const userRes = await fetch('/api/users')
    managedUsers.value = userRes.ok ? await userRes.json() : []
  }

  async function addToCart(product: Product) {
    if (!currentUser.value) return
    await fetch(`/api/cart?userId=${currentUser.value.id}`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ productId: product.id, quantity: 1 }),
    })
    await loadUserData()
    showCart.value = true
  }

  async function checkout() {
    if (!currentUser.value || cartItems.value.length === 0) return
    const response = await fetch('/api/orders/checkout', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        userId: currentUser.value.id,
        items: cartItems.value.map(item => ({ productId: item.productId, quantity: item.quantity })),
      }),
    })
    if (!response.ok) {
      dataError.value = await response.text()
      return
    }
    await fetch(`/api/cart/user/${currentUser.value.id}`, { method: 'DELETE' })
    showCart.value = false
    await loadProducts()
    await loadUserData()
  }

  async function payOrder(orderId: number) {
    await fetch(`/api/orders/${orderId}/pay`, { method: 'PUT' })
    await loadUserData()
  }

  async function submitAddress(event: Event) {
    event.preventDefault()
    if (!currentUser.value) return
    const form = event.target as HTMLFormElement
    const fields = new FormData(form)
    await fetch(`/api/addresses?userId=${currentUser.value.id}`, {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        receiver: fields.get('receiver'), phone: fields.get('phone'),
        province: fields.get('province'), city: fields.get('city'),
        district: fields.get('district'), detail: fields.get('detail'), isDefault: fields.get('isDefault') === 'on',
      }),
    })
    showAddress.value = false
    form.reset()
    await loadUserData()
  }

  async function submitReview() {
    if (!currentUser.value || !reviewProductId.value) return
    await fetch('/api/reviews', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId: currentUser.value.id, productId: reviewProductId.value, rating: reviewRating.value, content: reviewContent.value }),
    })
    showReview.value = false
    reviewContent.value = ''
    await loadUserData()
  }

  async function submitReturn() {
    if (!returnOrderId.value) return
    await fetch('/api/returns', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ orderId: returnOrderId.value, reason: returnReason.value, status: 'PENDING' }),
    })
    returnReason.value = ''
    returnOrderId.value = null
    await loadUserData()
  }

  async function saveProduct() {
    await fetch('/api/products', {
      method: 'POST', headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ ...productForm.value, image: 'jinshu', status: 'ON_SALE' }),
    })
    showProductForm.value = false
    productForm.value = { name: '', category: '漆器', description: '', price: 0, stock: 0 }
    await loadProducts()
  }

async function deleteReview(reviewId: number) {
  await fetch(`/api/reviews/${reviewId}`, { method: 'DELETE' })
  await loadUserData()
}

async function approveReturn(returnId: number) {
  await fetch(`/api/returns/${returnId}`, {
    method: 'PUT', headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ id: returnId, status: 'APPROVED' }),
  })
  await loadUserData()
}

async function shipOrder(orderId: number) {
  await fetch(`/api/orders/${orderId}/ship`, { method: 'PUT' })
  await loadUserData()
}
async function login() {
  loginError.value = ''
  try {
    const response = await fetch('/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username: username.value.trim(), password: password.value, role: selectedRole.value }),
    })
    if (!response.ok) {
      loginError.value = response.status === 401 ? '账号或密码错误' : '登录失败，请检查后端服务'
      return
    }
    currentUser.value = await response.json() as Account
    active.value = '首页'
    await loadProducts()
    await loadUserData()
  } catch {
    loginError.value = '无法连接后端，请先在 IDEA 中运行 ExhibitApplication'
  }
}

async function register() {
  loginError.value = ''
  if (password.value !== registerPasswordAgain.value) {
    loginError.value = '两次输入的密码不一致'
    return
  }
  try {
    const response = await fetch('/api/auth/register', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        username: username.value.trim(),
        password: password.value,
        nickname: registerNickname.value.trim(),
        phone: registerPhone.value.trim(),
        role: selectedRole.value,
      }),
    })
    if (!response.ok) {
      const text = await response.text()
      loginError.value = text.includes('已存在') ? '该账号已存在，请直接登录' : '注册失败，请检查账号和密码'
      return
    }
    currentUser.value = await response.json() as Account
    active.value = '首页'
    await loadProducts()
    await loadUserData()
  } catch {
    loginError.value = '无法连接后端，请先运行后端服务'
  }
}

function chooseRole(role: Role) {
  selectedRole.value = role
  authMode.value = 'login'
  loginError.value = ''
  password.value = ''
  registerPasswordAgain.value = ''
}

function logout() {
  currentUser.value = null
  password.value = ''
  loginError.value = ''
}

const stats = [
  { label: '今日订单', value: '128', trend: '+12.8%', icon: 'order' },
  { label: '今日销售额', value: '¥24,680', trend: '+8.4%', icon: 'sale' },
  { label: '新增用户', value: '356', trend: '+21.6%', icon: 'user' },
  { label: '商品浏览', value: '8,426', trend: '+16.2%', icon: 'view' },
]

const pageTitle = computed(() => active.value === '首页' ? '数据概览' : active.value)
</script>

<template>
  <div v-if="!currentUser" class="login-page">
    <div class="login-card">
      <div class="login-brand"><span class="brand-mark">匠</span><div><strong>风物匠</strong><small>传统手作 · 在线展销</small></div></div>
      <h1>{{ authMode === 'login' ? '欢迎回来' : '注册账号' }}</h1>
      <p class="login-subtitle">{{ authMode === 'login' ? '选择入口并登录对应角色工作台' : '创建商家或普通用户账号' }}</p>
      <div class="role-tabs" aria-label="角色入口">
        <button type="button" :class="{ chosen: selectedRole === 'USER' }" @click="chooseRole('USER')">普通用户</button>
        <button type="button" :class="{ chosen: selectedRole === 'MERCHANT' }" @click="chooseRole('MERCHANT')">商家</button>
        <button type="button" :class="{ chosen: selectedRole === 'ADMIN' }" @click="chooseRole('ADMIN')">管理员</button>
      </div>
      <form v-if="authMode === 'login'" @submit.prevent="login">
        <label>账号<input v-model="username" autocomplete="username" placeholder="请输入账号" required></label>
        <label>密码<input v-model="password" type="password" autocomplete="current-password" placeholder="请输入密码" required></label>
        <p v-if="loginError" class="login-error">{{ loginError }}</p>
        <button class="primary login-submit" type="submit">登 录</button>
      </form>
      <form v-else @submit.prevent="register">
        <label>账号<input v-model="username" autocomplete="username" placeholder="至少3个字符" minlength="3" required></label>
        <label>昵称<input v-model="registerNickname" placeholder="请输入昵称"></label>
        <label>手机号<input v-model="registerPhone" autocomplete="tel" placeholder="请输入手机号"></label>
        <label>密码<input v-model="password" type="password" autocomplete="new-password" placeholder="至少6个字符" minlength="6" required></label>
        <label>确认密码<input v-model="registerPasswordAgain" type="password" autocomplete="new-password" placeholder="请再次输入密码" minlength="6" required></label>
        <p v-if="loginError" class="login-error">{{ loginError }}</p>
        <button class="primary login-submit" type="submit">注 册</button>
      </form>
      <div v-if="selectedRole !== 'ADMIN'" class="auth-switch">
        <button type="button" @click="authMode = 'login'">已有账号？去登录</button>
        <button type="button" @click="authMode = 'register'">没有账号？立即注册</button>
      </div>
      <div v-else class="demo-accounts"><strong>管理员演示账号</strong><span>admin / Admin@123</span></div>
    </div>
  </div>

  <div v-else-if="currentUser.role === 'USER'" class="storefront">
    <header class="store-header">
      <div class="store-logo"><span>匠</span><strong>风物匠</strong></div>
      <nav><a class="selected">首页</a><a href="#products">匠心好物</a><a href="#story">风物故事</a></nav>
      <div class="store-account"><button class="cart-button" @click="showCart = true">购物袋 {{ cartCount }}</button><span>{{ currentUser.nickname || currentUser.username }}</span><button class="text-btn" @click="logout">退出</button></div>
    </header>
    <section class="store-hero" id="story">
      <span>CRAFTED WITH HEART</span>
      <h1>把一份匠心，带回日常</h1>
      <p>寻访东方手作之美，让传统技艺走进生活。</p>
      <a href="#products">探索好物 ↓</a>
    </section>
    <section class="store-products" id="products">
      <div class="store-title"><div><span>CURATED COLLECTION</span><h2>匠心好物</h2></div><div class="category-tabs"><button v-for="category in categories" :key="category" :class="{ chosen: selectedCategory === category }" @click="selectedCategory = category">{{ category }}</button></div></div>
      <p v-if="dataError" class="portal-error">{{ dataError }}</p>
      <div class="product-grid">
        <article v-for="item in visibleProducts" :key="item.id" class="store-product">
          <div class="product-art" :class="item.art"><span>风物匠选</span></div>
          <div class="product-info"><small>{{ item.category }}</small><h3>{{ item.name }}</h3><p>{{ item.description }}</p><div><strong>¥{{ item.price }}</strong><button @click="addToCart(item)">加入购物袋</button></div></div>
        </article>
      </div>
      <div v-if="showCart" class="drawer-backdrop" @click.self="showCart = false">
        <aside class="cart-drawer">
          <div class="drawer-head"><h2>购物袋</h2><button @click="showCart = false">×</button></div>
          <div v-if="cartItems.length === 0" class="empty-state">购物袋还是空的</div>
          <article v-for="item in cartItems" :key="item.id" class="cart-row">
            <div><strong>{{ products.find(product => product.id === item.productId)?.name || '商品' }}</strong><span>数量：{{ item.quantity }}</span></div>
            <strong>¥{{ (products.find(product => product.id === item.productId)?.price || 0) * item.quantity }}</strong>
          </article>
          <div v-if="cartItems.length" class="drawer-actions">
            <button class="secondary" @click="showAddress = true">收货地址</button>
            <button class="primary" @click="checkout">确认下单并支付</button>
          </div>
          <section class="customer-section">
            <h3>收货地址</h3>
            <button class="text-btn" @click="showAddress = true">＋ 新增地址</button>
            <p v-for="address in addresses" :key="address.id">{{ address.receiver }} {{ address.phone }} · {{ address.province }}{{ address.city }}{{ address.detail }}</p>
          </section>
          <section class="customer-section">
            <h3>我的订单</h3>
            <article v-for="order in orders" :key="order.id" class="order-row">
              <span>#{{ order.orderNo }}</span><span>{{ order.status }}</span>
              <button v-if="order.status === 'PENDING_PAY'" class="text-btn" @click="payOrder(order.id)">去支付</button>
              <button v-if="order.status === 'COMPLETED' && order.productId" class="text-btn" @click="reviewProductId = order.productId; showReview = true">评价</button>
              <button v-if="order.status !== 'PENDING_PAY'" class="text-btn" @click="returnOrderId = order.id">申请退款</button>
            </article>
          </section>
        </aside>
      </div>
      <div v-if="showAddress" class="drawer-backdrop" @click.self="showAddress = false">
        <form class="dialog-card" @submit="submitAddress">
          <div class="drawer-head"><h2>收货地址</h2><button type="button" @click="showAddress = false">×</button></div>
          <div class="address-grid">
            <label>收货人<input name="receiver" required></label><label>手机号<input name="phone" required></label>
            <label>省份<input name="province"></label><label>城市<input name="city"></label>
            <label>区县<input name="district"></label><label>详细地址<input name="detail" required></label>
          </div>
          <label class="check-label"><input type="checkbox" name="isDefault"> 设为默认地址</label>
          <button class="primary" type="submit">保存地址</button>
        </form>
      </div>
      <div v-if="showReview" class="drawer-backdrop" @click.self="showReview = false">
        <form class="dialog-card" @submit.prevent="submitReview">
          <div class="drawer-head"><h2>商品评价</h2><button type="button" @click="showReview = false">×</button></div>
          <label>评分<select v-model="reviewRating"><option :value="5">5 星</option><option :value="4">4 星</option><option :value="3">3 星</option><option :value="2">2 星</option><option :value="1">1 星</option></select></label>
          <label>评价内容<textarea v-model="reviewContent" required></textarea></label>
          <button class="primary" type="submit">提交评价</button>
        </form>
      </div>
      <div v-if="returnOrderId" class="drawer-backdrop" @click.self="returnOrderId = null">
        <form class="dialog-card" @submit.prevent="submitReturn">
          <div class="drawer-head"><h2>申请售后退款</h2><button type="button" @click="returnOrderId = null">×</button></div>
          <label>退款原因<textarea v-model="returnReason" required></textarea></label>
          <button class="primary" type="submit">提交申请</button>
        </form>
      </div>
    </section>
    <footer class="store-footer">风物匠 · 让手艺被看见，让好物被珍藏</footer>
  </div>

  <div v-else-if="currentUser.role === 'MERCHANT'" class="portal">
    <header class="portal-header">
      <div class="store-logo"><span>匠</span><strong>风物匠</strong><small>商家中心</small></div>
      <div class="store-account"><span>欢迎，{{ currentUser.nickname || currentUser.username }}</span><button class="text-btn" @click="logout">退出登录</button></div>
    </header>
    <main class="portal-content">
      <div class="portal-welcome"><div><span>MERCHANT WORKSPACE</span><h1>商家工作台</h1><p>用心经营每一件手作好物</p></div><button class="primary" @click="showProductForm = true">＋ 发布商品</button></div>
      <div v-if="showProductForm" class="drawer-backdrop" @click.self="showProductForm = false">
        <form class="dialog-card" @submit.prevent="saveProduct">
          <div class="drawer-head"><h2>发布商品</h2><button type="button" @click="showProductForm = false">×</button></div>
          <label>商品名称<input v-model="productForm.name" required></label>
          <label>分类<select v-model="productForm.category"><option>漆器</option><option>陶瓷</option><option>竹藤</option></select></label>
          <label>价格<input v-model.number="productForm.price" type="number" min="0" step="0.01" required></label>
          <label>库存<input v-model.number="productForm.stock" type="number" min="0" required></label>
          <label>商品描述<textarea v-model="productForm.description" required></textarea></label>
          <button class="primary" type="submit">上架商品</button>
        </form>
      </div>
      <div class="portal-stats"><article><span>在售商品</span><strong>{{ products.filter(item => item.status === 'ON_SALE').length }}</strong></article><article><span>累计销量</span><strong>{{ products.reduce((sum, item) => sum + item.sales, 0) }}</strong></article><article><span>待处理订单</span><strong>3</strong></article></div>
      <section class="panel module-panel">
        <div class="module-heading"><div><h2>我的商品</h2><p>管理商品信息、价格和库存</p></div><button class="primary" @click="active = '商品管理'">商品管理 →</button></div>
        <p v-if="dataError" class="portal-error">{{ dataError }}</p>
        <table><thead><tr><th>商品</th><th>分类</th><th>价格</th><th>库存</th><th>销量</th><th>状态</th></tr></thead>
          <tbody><tr v-for="item in products" :key="item.id"><td><div class="table-product"><div class="mini-art" :class="item.art"></div>{{ item.name }}</div></td><td>{{ item.category }}</td><td class="amount">¥{{ item.price }}</td><td>{{ item.stock }}</td><td>{{ item.sales }}</td><td><span class="status paid">在售</span></td></tr></tbody>
        </table>
      </section>
      <section class="panel merchant-note"><h2>订单与售后</h2><p>可在订单交易和售后退款模块查看并处理订单。</p><button class="text-btn" @click="active = '订单交易'">查看订单 →</button></section>
    </main>
  </div>

  <div v-else class="shell">
    <aside class="sidebar">
      <div class="brand">
        <div class="brand-mark">匠</div>
        <div><strong>风物匠</strong><span>在线展销系统</span></div>
      </div>
      <nav>
        <button v-for="item in sections" :key="item" :class="{ active: active === item }" @click="active = item">
          <span class="nav-icon" :class="item === '首页' ? 'home' : item === '商品管理' ? 'goods' : item === '订单交易' ? 'cart' : item === '评价互动' ? 'chat' : item === '售后退款' ? 'refund' : item === '商家管理' ? 'shop' : 'person'"></span>
          {{ item }}
        </button>
      </nav>
      <div class="side-footer">
        <div class="avatar">管</div>
        <div><strong>{{ currentUser.nickname || '系统管理员' }}</strong><span>{{ currentUser.username }}</span></div>
        <button class="logout" title="退出登录" @click="logout">↪</button>
      </div>
    </aside>

    <main>
      <header class="topbar">
        <div>
          <span class="breadcrumb">工作台 / {{ pageTitle }}</span>
          <h1>{{ pageTitle }}</h1>
        </div>
        <div class="top-actions">
          <button class="icon-btn">⌕</button>
          <button class="icon-btn notify">♧</button>
          <div class="date">2026年12月17日</div>
        </div>
      </header>

      <template v-if="active === '首页'">
        <p v-if="dataError" class="portal-error">{{ dataError }}</p>
        <section class="stats">
          <article v-for="stat in stats" :key="stat.label" class="stat-card">
            <div class="stat-icon" :class="stat.icon"></div>
            <div><span>{{ stat.label }}</span><strong>{{ stat.value }}</strong></div>
            <em>{{ stat.trend }}</em>
          </article>
        </section>

        <section class="grid-main">
          <article class="panel chart-panel">
            <div class="panel-head"><div><h2>销售趋势</h2><p>近7日销售数据统计</p></div><button>最近7天⌄</button></div>
            <div class="chart">
              <div class="axis"><span>30k</span><span>20k</span><span>10k</span><span>0</span></div>
              <div class="plot">
                <span class="gridline g1"></span><span class="gridline g2"></span><span class="gridline g3"></span>
                <svg viewBox="0 0 600 220" preserveAspectRatio="none">
                  <defs><linearGradient id="area" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#c74b35" stop-opacity=".18"/><stop offset="1" stop-color="#c74b35" stop-opacity="0"/></linearGradient></defs>
                  <path d="M0 170 C55 145,70 155,105 120 S170 150,210 112 S280 92,315 125 S365 70,420 88 S500 45,600 62 L600 220 L0 220 Z" fill="url(#area)"/>
                  <path d="M0 170 C55 145,70 155,105 120 S170 150,210 112 S280 92,315 125 S365 70,420 88 S500 45,600 62" fill="none" stroke="#b93d2c" stroke-width="3"/>
                  <g fill="#fff" stroke="#b93d2c" stroke-width="3"><circle cx="105" cy="120" r="5"/><circle cx="210" cy="112" r="5"/><circle cx="315" cy="125" r="5"/><circle cx="420" cy="88" r="5"/><circle cx="600" cy="62" r="5"/></g>
                </svg>
                <div class="labels"><span>12/11</span><span>12/12</span><span>12/13</span><span>12/14</span><span>12/15</span><span>12/16</span><span>12/17</span></div>
              </div>
            </div>
          </article>

          <article class="panel rank-panel">
            <div class="panel-head"><div><h2>商品热销榜</h2><p>销售数量排行</p></div><button class="more">···</button></div>
            <div v-for="(item, i) in products" :key="item.name" class="rank-item">
              <span class="rank" :class="{ top: i < 3 }">{{ i + 1 }}</span>
              <div class="mini-art" :class="item.art"></div>
              <div class="rank-name"><strong>{{ item.name }}</strong><span>已售 {{ item.sales }} 件</span></div>
            </div>
          </article>
        </section>

        <section class="panel orders-panel">
          <div class="panel-head"><div><h2>最新订单</h2><p>实时交易动态</p></div><button @click="active = '订单交易'" class="text-btn">查看全部 →</button></div>
          <table>
            <thead><tr><th>订单编号</th><th>用户</th><th>商品</th><th>金额</th><th>状态</th><th>时间</th></tr></thead>
            <tbody>
              <tr><td>#FW260318001</td><td><span class="user-dot">林</span>林夏</td><td>苏作螺钿梳妆盒</td><td class="amount">¥1,280</td><td><span class="status paid">已支付</span></td><td>13:42</td></tr>
              <tr><td>#FW260318002</td><td><span class="user-dot jade">张</span>张明</td><td>景德镇青花瓷瓶</td><td class="amount">¥860</td><td><span class="status shipped">已发货</span></td><td>12:18</td></tr>
              <tr><td>#FW260318003</td><td><span class="user-dot gold">陈</span>陈雨</td><td>西湖手作藤编篮</td><td class="amount">¥328</td><td><span class="status pending">待支付</span></td><td>11:05</td></tr>
            </tbody>
          </table>
        </section>
      </template>

      <template v-else>
        <section class="panel module-panel">
          <div class="module-heading">
            <div><h2>{{ active }}</h2><p>{{ active === '商品管理' ? '维护商品档案、库存与销售状态' : '查看并处理当前模块的业务记录' }}</p></div>
            <button class="primary">＋ 新建记录</button>
          </div>
          <div class="toolbar"><input placeholder="搜索名称、编号或关键词"><button>筛选</button></div>
          <table v-if="active === '商品管理'">
            <thead><tr><th>商品</th><th>分类</th><th>价格</th><th>库存</th><th>销量</th><th>状态</th></tr></thead>
            <tbody><tr v-for="item in products" :key="item.id"><td><div class="table-product"><div class="mini-art" :class="item.art"></div>{{ item.name }}</div></td><td>{{ item.category }}</td><td class="amount">¥{{ item.price }}</td><td>{{ item.stock }}</td><td>{{ item.sales }}</td><td><span class="status paid">在售</span></td></tr></tbody>
          </table>
          <table v-else-if="active === '评价互动'">
            <thead><tr><th>评价编号</th><th>商品</th><th>评分</th><th>评价内容</th><th>操作</th></tr></thead>
            <tbody><tr v-for="review in reviews" :key="review.id"><td>#RV-{{ review.id }}</td><td>{{ products.find(item => item.id === review.productId)?.name || review.productId }}</td><td><span class="status paid">{{ review.rating }} 星</span></td><td>{{ review.content }}</td><td><button class="text-btn" @click="deleteReview(review.id)">删除</button></td></tr></tbody>
          </table>
          <table v-else-if="active === '售后退款'">
            <thead><tr><th>退款编号</th><th>订单</th><th>原因</th><th>状态</th><th>操作</th></tr></thead>
            <tbody><tr v-for="item in returns" :key="item.id"><td>#RT-{{ item.id }}</td><td>#{{ item.orderId }}</td><td>{{ item.reason }}</td><td><span class="status shipped">{{ item.status }}</span></td><td><button class="text-btn" @click="approveReturn(item.id)">通过</button></td></tr></tbody>
          </table>
          <table v-else-if="active === '商家管理'">
            <thead><tr><th>商家账号</th><th>名称</th><th>手机号</th><th>状态</th><th>操作</th></tr></thead>
            <tbody><tr v-for="user in managedUsers.filter(item => item.role === 'MERCHANT')" :key="user.id"><td>{{ user.username }}</td><td>{{ user.nickname }}</td><td>{{ user.phone || '-' }}</td><td><span class="status paid">{{ user.status }}</span></td><td><button class="text-btn">审核通过</button></td></tr></tbody>
          </table>
          <table v-else-if="active === '用户前台'">
            <thead><tr><th>用户账号</th><th>昵称</th><th>手机号</th><th>角色</th><th>状态</th></tr></thead>
            <tbody><tr v-for="user in managedUsers.filter(item => item.role === 'USER')" :key="user.id"><td>{{ user.username }}</td><td>{{ user.nickname }}</td><td>{{ user.phone || '-' }}</td><td>普通用户</td><td><span class="status paid">{{ user.status }}</span></td></tr></tbody>
          </table>
          <table v-else-if="active === '订单交易'">
            <thead><tr><th>订单编号</th><th>商品</th><th>数量</th><th>金额</th><th>状态</th><th>操作</th></tr></thead>
            <tbody><tr v-for="order in orders" :key="order.id"><td>#{{ order.orderNo }}</td><td>{{ products.find(item => item.id === order.productId)?.name || order.productId }}</td><td>{{ order.quantity }}</td><td class="amount">¥{{ order.amount }}</td><td><span class="status shipped">{{ order.status }}</span></td><td><button v-if="order.status === 'PAID'" class="text-btn" @click="shipOrder(order.id)">发货</button></td></tr></tbody>
          </table>
          <table v-else>
            <thead><tr><th>编号</th><th>名称</th><th>状态</th><th>更新时间</th><th>操作</th></tr></thead>
            <tbody><tr><td>#FW-001</td><td>{{ active }}示例记录</td><td><span class="status paid">正常</span></td><td>2026-12-17 13:18</td><td><button class="text-btn">详情</button></td></tr></tbody>
          </table>
        </section>
      </template>
    </main>
  </div>
</template>
