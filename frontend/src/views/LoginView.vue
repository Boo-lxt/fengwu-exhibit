<script setup lang="ts">
import { ref } from 'vue'
import { api, jsonBody } from '../api/client'
import { setAccount } from '../stores/session'
import type { Account, Role } from '../types'

const role = ref<Role>('USER')
const username = ref('')
const password = ref('')
const error = ref('')
const pending = ref(false)

async function submit() {
  error.value = ''
  pending.value = true
  try {
    const account = await api<Account>('/api/auth/login', {
      method: 'POST',
      ...jsonBody({ username: username.value.trim(), password: password.value, role: role.value }),
    })
    setAccount(account)
    location.hash = account.role === 'ADMIN' ? '#/admin' : account.role === 'MERCHANT' ? '#/merchant' : '#/products'
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '登录失败'
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <section class="auth-card">
      <a class="store-logo auth-logo" href="#/login"><span>匠</span><strong>风物匠集</strong></a>
      <p class="eyebrow">TRADITIONAL CRAFTS · MODERN LIFE</p>
      <h1>欢迎来到风物匠集</h1>
      <p class="auth-subtitle">请选择入口，登录对应工作台</p>
      <div class="role-cards">
        <button :class="{ selected: role === 'USER' }" @click="role = 'USER'"><b>用户入口</b><span>发现手作好物</span></button>
        <button :class="{ selected: role === 'MERCHANT' }" @click="role = 'MERCHANT'"><b>商家入口</b><span>管理店铺商品</span></button>
        <button :class="{ selected: role === 'ADMIN' }" @click="role = 'ADMIN'"><b>管理员入口</b><span>平台运营管理</span></button>
      </div>
      <form @submit.prevent="submit">
        <label>账号<input v-model="username" autocomplete="username" required placeholder="请输入账号"></label>
        <label>密码<input v-model="password" type="password" autocomplete="current-password" required placeholder="请输入密码"></label>
        <p v-if="error" class="form-error">{{ error }}</p>
        <button class="primary auth-submit" :disabled="pending">{{ pending ? '登录中…' : '登 录' }}</button>
      </form>
      <p v-if="role !== 'ADMIN'" class="auth-register">还没有{{ role === 'USER' ? '用户' : '商家' }}账号？ <a :href="`#/register/${role.toLowerCase()}`">立即注册</a></p>
      <p v-else class="auth-hint">管理员账号由平台统一分配，不开放注册。</p>
      <details class="demo-hint"><summary>本地演示账号</summary><span>管理员 admin / Admin@123</span><span>商家 merchant / Merchant@123</span><span>用户 customer / User@123</span></details>
    </section>
  </div>
</template>
