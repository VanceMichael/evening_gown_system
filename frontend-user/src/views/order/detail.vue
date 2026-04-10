<template>
  <div class="order-detail-page container" v-loading="loading">
    <h1 class="page-title">订单详情</h1>
    
    <template v-if="order">
      <!-- 订单状态 -->
      <div class="status-card card">
        <div class="status-icon" :class="getStatusClass(order.status)">
          <el-icon v-if="order.status === 0"><Clock /></el-icon>
          <el-icon v-else-if="order.status === 4"><CircleCheck /></el-icon>
          <el-icon v-else><Box /></el-icon>
        </div>
        <div class="status-info">
          <div class="status-text">{{ getStatusText(order.status) }}</div>
          <div class="status-desc">{{ getStatusDesc(order.status) }}</div>
        </div>
        <div v-if="order.status === 0" class="status-action">
          <el-button type="primary" @click="handlePay">立即支付</el-button>
          <el-button @click="handleCancel">取消订单</el-button>
        </div>
      </div>
      
      <!-- 收货信息 -->
      <div class="section card">
        <h3>收货信息</h3>
        <div class="info-grid">
          <div class="info-item"><span class="label">收货人</span><span>{{ order.receiverName }}</span></div>
          <div class="info-item"><span class="label">联系电话</span><span>{{ order.receiverPhone }}</span></div>
          <div class="info-item full"><span class="label">收货地址</span><span>{{ order.receiverAddress }}</span></div>
        </div>
      </div>
      
      <!-- 订单信息 -->
      <div class="section card">
        <h3>订单信息</h3>
        <div class="info-grid">
          <div class="info-item"><span class="label">订单编号</span><span>{{ order.orderNo }}</span></div>
          <div class="info-item"><span class="label">订单类型</span><span>{{ order.orderType === 1 ? '购买' : '租赁' }}</span></div>
          <div class="info-item"><span class="label">创建时间</span><span>{{ order.createTime }}</span></div>
          <div class="info-item" v-if="order.paymentTime"><span class="label">支付时间</span><span>{{ order.paymentTime }}</span></div>
          <div class="info-item full" v-if="order.orderType === 2">
            <span class="label">租赁时间</span>
            <span>{{ order.rentalStart }} 至 {{ order.rentalEnd }}</span>
          </div>
        </div>
      </div>
      
      <!-- 商品清单 -->
      <div class="section card">
        <h3>商品清单</h3>
        <div class="item-list">
          <div v-for="item in order.items" :key="item.id" class="order-item">
            <el-image :src="item.dressImage" fit="cover" class="item-image" @click="$router.push(`/dress/${item.dressId}`)" />
            <div class="item-info">
              <div class="item-name">{{ item.dressName }}</div>
              <div class="item-meta">
                <span>尺码: {{ item.size }}</span>
                <el-tag :type="item.type === 2 ? 'warning' : 'primary'" size="small">
                  {{ item.type === 2 ? '租赁' : '购买' }}
                </el-tag>
                <span v-if="item.type === 2" class="rental-days">{{ item.rentalDays }}天</span>
              </div>
            </div>
            <div class="item-quantity">× {{ item.quantity }}</div>
            <div class="item-price">¥{{ item.subtotal }}</div>
          </div>
        </div>
        
        <div class="order-summary">
          <div class="summary-row total">
            <span>商品金额</span>
            <span class="price">¥{{ order.totalAmount }}</span>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, cancelOrder, createPayment, mockPayment } from '@/api'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const order = ref(null)

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '待发货', 2: '已发货', 3: '待收货', 4: '已完成', 5: '已取消' }
  return map[status] || '未知'
}

const getStatusDesc = (status) => {
  const map = {
    0: '请尽快完成支付',
    1: '商家正在准备发货',
    2: '商品已发出，请注意查收',
    3: '商品已送达，请确认收货',
    4: '订单已完成',
    5: '订单已取消'
  }
  return map[status] || ''
}

const getStatusClass = (status) => {
  const map = { 0: 'warning', 1: 'info', 2: 'primary', 3: 'primary', 4: 'success', 5: 'info' }
  return map[status] || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getOrderDetail(route.params.id)
    order.value = res.data
  } catch (e) {
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
}

const handlePay = async () => {
  try {
    const res = await createPayment(order.value.orderNo, 1)
    await mockPayment(res.data.paymentNo)
    ElMessage.success('支付成功')
    fetchData()
  } catch (e) {}
}

const handleCancel = async () => {
  await ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' })
  try {
    await cancelOrder(order.value.id)
    ElMessage.success('订单已取消')
    fetchData()
  } catch (e) {}
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.order-detail-page {
  .status-card {
    display: flex;
    align-items: center;
    gap: 20px;
    padding: 24px;
    margin-bottom: 20px;
    
    .status-icon {
      width: 56px;
      height: 56px;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 28px;
      color: #fff;
      
      &.warning { background: #F59E0B; }
      &.success { background: #10B981; }
      &.primary { background: #3B82F6; }
      &.info { background: #6B7280; }
    }
    
    .status-info {
      flex: 1;
      
      .status-text { font-size: 18px; font-weight: 600; color: #1F2937; }
      .status-desc { font-size: 14px; color: #6B7280; margin-top: 4px; }
    }
    
    .status-action {
      display: flex;
      gap: 12px;
    }
  }
  
  .section {
    padding: 24px;
    margin-bottom: 20px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      margin: 0 0 16px;
      padding-bottom: 12px;
      border-bottom: 1px solid #E5E7EB;
    }
  }
  
  .info-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
    
    .info-item {
      display: flex;
      gap: 12px;
      
      &.full { grid-column: span 2; }
      
      .label { color: #6B7280; min-width: 70px; }
    }
  }
  
  .item-list {
    .order-item {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 12px 0;
      border-bottom: 1px solid #F3F4F6;
      
      &:last-child { border-bottom: none; }
      
      .item-image {
        width: 60px;
        height: 60px;
        border-radius: 8px;
        cursor: pointer;
      }
      
      .item-info {
        flex: 1;
        .item-name { font-weight: 500; }
        .item-meta { 
          font-size: 13px; 
          color: #6B7280; 
          margin-top: 4px;
          display: flex;
          align-items: center;
          gap: 8px;
          
          .rental-days { color: #F59E0B; font-weight: 500; }
        }
      }
      
      .item-quantity { color: #6B7280; }
      .item-price { font-weight: 500; color: #EF4444; }
    }
  }
  
  .order-summary {
    margin-top: 20px;
    padding-top: 20px;
    border-top: 1px solid #E5E7EB;
    
    .summary-row {
      display: flex;
      justify-content: flex-end;
      gap: 20px;
      margin-bottom: 8px;
      color: #6B7280;
      
      &.total {
        font-size: 16px;
        color: #1F2937;
        .price { font-size: 24px; font-weight: 600; color: #EF4444; }
      }
    }
  }
}
</style>
