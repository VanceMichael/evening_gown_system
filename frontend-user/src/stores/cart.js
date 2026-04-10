import { defineStore } from 'pinia'
import { getCart, addToCart, updateCartItem, removeCartItem, clearCart } from '@/api'

export const useCartStore = defineStore('cart', {
  state: () => ({
    cart: null,
    loading: false,
    // 立即购买的商品（不加入购物车，直接结算）
    buyNowItem: null
  }),
  
  getters: {
    items: (state) => state.cart?.items || [],
    totalCount: (state) => {
      return state.cart?.items?.reduce((sum, item) => sum + item.quantity, 0) || 0
    },
    selectedItems: (state) => {
      // 如果有立即购买商品，优先返回
      if (state.buyNowItem) {
        return [state.buyNowItem]
      }
      return state.cart?.items?.filter(item => item.selected) || []
    },
    selectedTotal: (state) => {
      // 如果有立即购买商品，计算该商品价格
      if (state.buyNowItem) {
        const item = state.buyNowItem
        if (item.type === 2) {
          return (item.rentalPrice || 0) * (item.rentalDays || 1) * item.quantity
        }
        return (item.dressPrice || 0) * item.quantity
      }
      return state.cart?.items
        ?.filter(item => item.selected)
        ?.reduce((sum, item) => {
          // 根据类型计算价格：1-购买用dressPrice，2-租赁用rentalPrice*天数
          if (item.type === 2) {
            return sum + (item.rentalPrice || 0) * (item.rentalDays || 1) * item.quantity
          }
          return sum + (item.dressPrice || 0) * item.quantity
        }, 0) || 0
    },
    // 是否为立即购买模式
    isBuyNowMode: (state) => !!state.buyNowItem
  },
  
  actions: {
    async fetchCart() {
      this.loading = true
      try {
        const res = await getCart()
        this.cart = res.data
      } catch (e) {
        console.error('获取购物车失败:', e)
      } finally {
        this.loading = false
      }
    },
    
    async addItem(data) {
      await addToCart(data)
      await this.fetchCart()
    },
    
    async updateQuantity(id, quantity) {
      await updateCartItem(id, quantity)
      await this.fetchCart()
    },
    
    async removeItem(id) {
      await removeCartItem(id)
      await this.fetchCart()
    },
    
    async clear() {
      await clearCart()
      await this.fetchCart()
    },
    
    // 设置立即购买商品
    setBuyNowItem(item) {
      this.buyNowItem = item
    },
    
    // 清除立即购买商品
    clearBuyNowItem() {
      this.buyNowItem = null
    }
  }
})
