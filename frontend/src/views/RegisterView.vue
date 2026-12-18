<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { api, jsonBody } from '../api/client'
import { setAccount } from '../stores/session'
import type { Account, Role } from '../types'

const currentHash = ref(location.hash)
const role = computed<Role>(() => currentHash.value.includes('/merchant') ? 'MERCHANT' : 'USER')
const username = ref('')
const nickname = ref('')
const phone = ref('')
const password = ref('')
const passwordAgain = ref('')
const error = ref('')
const pending = ref(false)
function updateHash() { currentHash.value = location.hash }
onMounted(() => window.addEventListener('hashchange', updateHash))
onUnmounted(() => window.removeEventListener('hashchange', updateHash))

async function submit() {
  error.value = ''
  if (password.value !== passwordAgain.value) {
    error.value = '两次输入的密码不一致'
    return
  }
  pending.value = true
  try {
    const account = await api<Account>('/api/auth/register', {
      method: 'POST',
      ...jsonBody({
        username: username.value.trim(),
        nickname: nickname.value.trim(),
        phone: phone.value.trim(),
        password: password.value,
        role: role.value,
      }),
    })
    setAccount(account)
    location.hash = role.value === 'MERCHANT' ? '#/merchant' : '#/products'
  } catch (cause) {
    error.value = cause instanceof Error ? cause.message : '注册失败'
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <div class="auth-page">
    <section class="auth-card">
      <a class="store-logo auth-logo" href="#/login"><span>匠</span><strong>风物匠集</strong></a>
      <p class="eyebrow">CREATE YOUR ACCOUNT</p>
      <h1>注册{{ role === 'MERCHANT' ? '商家' : '用户' }}账号</h1>
      <form @submit.prevent="submit">
        <label>账号<input v-model="username" minlength="3" required placeholder="至少3个字符"></label>
        <label>昵称<input v-model="nickname" placeholder="用于页面展示"></label>
        <label>手机号<input v-model="phone" autocomplete="tel" placeholder="请输入手机号"></label>
        <label>密码<input v-model="password" type="password" minlength="6" required placeholder="至少6个字符"></label>
        <label>确认密码<input v-model="passwordAgain" type="password" minlength="6" required placeholder="再次输入密码"></label>
        <p v-if="error" class="form-error">{{ error }}</p>
        <button class="primary auth-submit" :disabled="pending">{{ pending ? '提交中…' : '创建账号' }}</button>
      </form>
      <p class="auth-register">已有账号？<a href="#/login">返回登录</a></p>
    </section>
  </div>
</template>
