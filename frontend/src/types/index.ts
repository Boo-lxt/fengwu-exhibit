export type Role = 'ADMIN' | 'MERCHANT' | 'USER'

export interface Account {
  id: number
  username: string
  nickname: string
  phone?: string
  role: Role
}

export interface Product {
  id: number
  name: string
  category: string
  description: string
  price: number
  stock: number
  image: string | null
  status: string
  merchantId: number | null
}

export interface CartItem {
  id: number
  userId: number
  productId: number
  quantity: number
}

export interface ShippingAddress {
  id: number
  userId: number
  receiver: string
  phone: string
  province: string
  city: string
  district: string
  detail: string
  isDefault: boolean
}

export interface SalesOrder {
  id: number
  orderNo: string
  userId: number
  productId: number
  quantity: number
  amount: number
  status: string
}

export interface Review {
  id: number
  userId: number
  productId: number
  rating: number
  content: string
}

export interface ReturnRequest {
  id: number
  orderId: number
  reason: string
  status: string
}

export interface Banner {
  id: number
  title: string
  imageUrl: string
  linkUrl: string
  sortOrder: number
  status: string
}
