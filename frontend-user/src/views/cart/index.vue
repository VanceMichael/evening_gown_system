<template>
  <div class="cart-page container">
    <h1 class="page-title">购物车</h1>
    
    <div v-if="cartStore.items.length" class="cart-content">
      <div class="cart-list">
        <div v-for="item in cartStore.items" :key="item.id" class="cart-item">
          <el-checkbox v-model="item.selected" @change="handleSelect(item)" />
          <el-image :src="item.dressImage" fit="cover" class="item-image" @click="$router.push(`/dress/${item.dressId}`)">
            <template #error>
              <div class="image-placeholder">
                <el-icon><Picture /></el-icon>
              </div>
            </template>
          </el-image>
          <div class="item-info">
            <div class="item-name" @click="$router.push(`/dress/${item.dressId}`)">{{ item.dressName }}</div>
            <div class="item-meta">
              <span>尺码: {{ item.size }}</span>
              <el-tag :type="item.type === 2 ? 'warning' : 'primary'" size="small" class="type-tag">
                {{ item.type === 2 ? '租赁' : '购买' }}
              </el-tag>
              <span v-if="item.type === 2" class="rental-info">{{ item.rentalDays }}天</span>
            </div>
          </div>
          <div class="item-price">
            <template v-if="item.type === 2">
              ¥{{ item.rentalPrice }}/天
            </template>
            <template v-else>
              ¥{{ item.dressPrice }}
            </template>
          </div>
          <el-input-number v-model="item.quantity" :min="1" :max="item.stock" size="small" @change="handleQuantityChange(item)" />
          <div class="item-subtotal">
            ¥{{ item.type === 2 ? (item.rentalPrice * item.rentalDays * item.quantity).toFixed(2) : (item.dressPrice * item.quantity).toFixed(2) }}
          </div>
          <el-button type="danger" text @click="handleRemove(item)">
            <el-icon><Delete /></el-icon>
          </el-button>
        </div>
      </div>
      
      <div class="cart-footer">
        <div class="footer-left">
          <el-checkbox v-model="selectAll" @change="handleSelectAll">全选</el-checkbox>
          <el-button type="danger" text @click="handleClear">清空购物车</el-button>
        </div>
        <div class="footer-right">
          <div class="total-info">
            已选 <span class="count">{{ selectedCount }}</span> 件，合计
            <span class="total-price">¥{{ cartStore.selectedTotal.toFixed(2) }}</span>
          </div>
          <el-button type="primary" size="large" :disabled="!selectedCount" @click="handleCheckout">
            去结算
          </el-button>
        </div>
      </div>
    </div>
    
    <div v-else class="empty-state">
      <el-icon class="empty-icon"><ShoppingCart /></el-icon>
      <p class="empty-text">购物车是空的</p>
      <el-button type="primary" @click="$router.push('/category')">去逛逛</el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const cartStore = useCartStore()

const selectAll = computed({
  get: () => cartStore.items.length > 0 && cartStore.items.every(item => item.selected),
  set: () => {}
})

const selectedCount = computed(() => cartStore.selectedItems.length)

const handleSelect = async (item) => {
  // 本地更新即可，实际项目可调用 API
}

const handleSelectAll = (val) => {
  cartStore.items.forEach(item => item.selected = val)
}

const handleQuantityChange = async (item) => {
  try {
    await cartStore.updateQuantity(item.id, item.quantity)
  } catch (e) {}
}

const handleRemove = async (item) => {
  await ElMessageBox.confirm('确定删除该商品吗？', '提示', { type: 'warning' })
  try {
    await cartStore.removeItem(item.id)
    ElMessage.success('已删除')
  } catch (e) {}
}

const handleClear = async () => {
  await ElMessageBox.confirm('确定清空购物车吗？', '提示', { type: 'warning' })
  try {
    await cartStore.clear()
    ElMessage.success('已清空')
  } catch (e) {}
}

const handleCheckout = () => {
  if (!selectedCount.value) {
    ElMessage.warning('请选择商品')
    return
  }
  router.push('/checkout')
}

onMounted(() => {
  cartStore.fetchCart()
})
</script>

<style lang="scss" scoped>
.cart-page {
  .cart-content {
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    overflow: hidden;
  }
  
  .cart-list {
    .cart-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px;
      border-bottom: 1px solid #E5E7EB;
      
      .item-image {
        width: 80px;
        height: 80px;
        border-radius: 8px;
        cursor: pointer;
        
        .image-placeholder {
          width: 100%;
          height: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
          background: #F3F4F6;
          border-radius: 8px;
          
          .el-icon {
            font-size: 28px;
            color: #D1D5DB;
          }
        }
      }
      
      .item-info {
        flex: 1;
        
        .item-name {
          font-size: 15px;
          font-weight: 500;
          color: #1F2937;
          cursor: pointer;
          
          &:hover { color: #3B82F6; }
        }
        
        .item-meta {
          font-size: 13px;
          color: #6B7280;
          margin-top: 4px;
          display: flex;
          align-items: center;
          gap: 8px;
          
          .type-tag { margin-left: 4px; }
          .rental-info { color: #F59E0B; font-weight: 500; }
        }
      }
      
      .item-price {
        width: 100px;
        text-align: center;
        color: #6B7280;
      }
      
      .item-subtotal {
        width: 100px;
        text-align: center;
        font-weight: 600;
        color: #EF4444;
      }
    }
  }
  
  .cart-footer {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px;
    background: #F9FAFB;
    
    .footer-left {
      display: flex;
      align-items: center;
      gap: 20px;
    }
    
    .footer-right {
      display: flex;
      align-items: center;
      gap: 24px;
      
      .total-info {
        color: #6B7280;
        
        .count { color: #3B82F6; font-weight: 600; }
        .total-price { font-size: 24px; font-weight: 600; color: #EF4444; }
      }
    }
  }
  
  .empty-state {
    background: #fff;
    border-radius: 12px;
    padding: 80px 20px;
  }
}
</style>
