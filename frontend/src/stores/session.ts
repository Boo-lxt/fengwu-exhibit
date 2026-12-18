import { reactive } from 'vue'
import type { Account } from '../types'

const saved = localStorage.getItem('fengwu-account')
let parsed: Account | null = null
try {
  parsed = saved ? JSON.parse(saved) as Account : null
} catch {
  localStorage.removeItem('fengwu-account')
}

export const session = reactive<{ account: Account | null }>({ account: parsed })

export function setAccount(account: Account | null) {
  session.account = account
  if (account) localStorage.setItem('fengwu-account', JSON.stringify(account))
  else localStorage.removeItem('fengwu-account')
}
