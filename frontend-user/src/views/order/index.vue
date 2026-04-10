<template>
  <div class="order-page container">
    <h1 class="page-title">我的订单</h1>
    
    <div class="order-tabs">
      <el-tabs v-model="activeStatus" @tab-change="handleTabChange">
        <el-tab-pane label="全部" name="all" />
        <el-tab-pane label="待支付" name="0" />
        <el-tab-pane label="待发货" name="1" />
        <el-tab-pane label="待收货" name="2" />
        <el-tab-pane label="已完成" name="4" />
      </el-tabs>
    </div>
    
    <div class="order-list" v-loading="loading">
      <template v-if="orders.length">
        <div v-for="order in orders" :key="order.id" class="order-card card">
          <div class="order-header">
            <span class="order-no">订单号: {{ order.orderNo }}</span>
            <span class="order-status" :class="getStatusClass(order.status)">{{ getStatusText(order.status) }}</span>
          </div>
          
          <div class="order-items" @click="$router.push(`/order/${order.id}`)">
            <div v-for="item in order.items" :key="item.id" class="order-item">
              <el-image :src="item.dressImage" fit="cover" class="item-image" />
              <div class="item-info">
                <div class="item-name">{{ item.dressName }}</div>
                <div class="item-meta">尺码: {{ item.size }} × {{ item.quantity }}</div>
              </div>
              <div class="item-price">¥{{ item.subtotal }}</div>
            </div>
          </div>
          
          <div class="order-footer">
            <div class="order-total">
              共 {{ order.items?.length }} 件商品，合计: <span class="price">¥{{ order.totalAmount }}</span>
            </div>
            <div class="order-actions">
              <template v-if="order.status === 0">
                <el-button type="primary" size="small" @click="handlePay(order)">立即支付</el-button>
                <el-button size="small" @click="handleCancel(order)">取消订单</el-button>
              </template>
              <template v-if="order.status === 2">
                <el-button type="primary" size="small" @click="handleConfirm(order)">确认收货</el-button>
              </template>
              <template v-if="order.status === 4">
                <el-button size="small" @click="handleReview(order)">去评价</el-button>
              </template>
              <el-button size="small" @click="$router.push(`/order/${order.id}`)">查看详情</el-button>
            </div>
          </div>
        </div>
      </template>
      
      <div v-else class="empty-state">
        <el-icon class="empty-icon"><List /></el-icon>
        <p class="empty-text">暂无订单</p>
      </div>
    </div>
    
    <div v-if="total > pageSize" class="pagination-wrap">
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="pageSize" layout="prev, pager, next" @current-change="fetchData" />
    </div>
    
    <!-- 评价弹框 -->
    <el-dialog v-model="reviewVisible" title="发表评价" width="500px">
      <el-form :model="reviewForm" label-width="80px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" :colors="['#3B82F6', '#3B82F6', '#3B82F6']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.content" type="textarea" :rows="4" placeholder="请输入您的评价" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="reviewVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, cancelOrder, createPayment, mockPayment, confirmReceive, createReview } from '@/api'

const router = useRouter()

const loading = ref(false)
const orders = ref([])
const activeStatus = ref('all')
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '待发货', 2: '待收货', 3: '待收货', 4: '已完成', 5: '已取消' }
  return map[status] || '未知'
}

const getStatusClass = (status) => {
  const map = { 0: 'warning', 1: 'info', 2: 'primary', 3: 'primary', 4: 'success', 5: 'info' }
  return map[status] || ''
}

const fetchData = async () => {
  loading.value = true
  try {
    const params = { pageNum: pageNum.value, pageSize: pageSize.value }
    if (activeStatus.value !== 'all') {
      params.status = Number(activeStatus.value)
    }
    const res = await getMyOrders(params)
    orders.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {} finally {
    loading.value = false
  }
}

const handleTabChange = () => {
  pageNum.value = 1
  fetchData()
}

const handlePay = async (order) => {
  try {
    // 创建支付
    const res = await createPayment(order.orderNo, 1)
    // 模拟支付成功
    await mockPayment(res.data.paymentNo)
    ElMessage.success('支付成功')
    fetchData()
  } catch (e) {}
}

const handleCancel = async (order) => {
  await ElMessageBox.confirm('确定取消该订单吗？', '提示', { type: 'warning' })
  try {
    await cancelOrder(order.id)
    ElMessage.success('订单已取消')
    fetchData()
  } catch (e) {}
}

const handleConfirm = async (order) => {
  await ElMessageBox.confirm('确认已收到商品吗？', '提示', { type: 'warning' })
  try {
    await confirmReceive(order.id)
    ElMessage.success('已确认收货')
    fetchData()
  } catch (e) {}
}

// 评价相关
const reviewVisible = ref(false)
const reviewForm = ref({
  orderId: null,
  dressId: null,
  rating: 5,
  content: ''
})

const handleReview = (order) => {
  if (order.items && order.items.length > 0) {
    reviewForm.value = {
      orderId: order.id,
      dressId: order.items[0].dressId,
      rating: 5,
      content: ''
    }
    reviewVisible.value = true
  }
}

const submitReview = async () => {
  if (!reviewForm.value.content.trim()) {
    ElMessage.warning('请输入评价内容')
    return
  }
  try {
    await createReview(reviewForm.value)
    ElMessage.success('评价成功')
    reviewVisible.value = false
  } catch (e) {}
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.order-page {
  .order-tabs {
    background: #fff;
    border-radius: 12px;
    padding: 0 20px;
    margin-bottom: 20px;
  }
  
  .order-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    min-height: 400px;
  }
  
  .order-card {
    padding: 20px;
    
    .order-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-bottom: 12px;
      border-bottom: 1px solid #E5E7EB;
      
      .order-no { color: #6B7280; font-size: 13px; }
      
      .order-status {
        font-weight: 500;
        &.warning { color: #F59E0B; }
        &.success { color: #10B981; }
        &.primary { color: #3B82F6; }
        &.info { color: #6B7280; }
      }
    }
    
    .order-items {
      padding: 16px 0;
      cursor: pointer;
      
      .order-item {
        display: flex;
        align-items: center;
        gap: 16px;
        
        &:not(:last-child) { margin-bottom: 12px; }
        
        .item-image {
          width: 60px;
          height: 60px;
          border-radius: 8px;
        }
        
        .item-info {
          flex: 1;
          .item-name { font-weight: 500; }
          .item-meta { font-size: 13px; color: #6B7280; margin-top: 4px; }
        }
        
        .item-price { color: #EF4444; font-weight: 500; }
      }
    }
    
    .order-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 12px;
      border-top: 1px solid #E5E7EB;
      
      .order-total {
        color: #6B7280;
        .price { font-size: 18px; font-weight: 600; color: #EF4444; }
      }
      
      .order-actions {
        display: flex;
        gap: 8px;
      }
    }
  }
  
  .pagination-wrap {
    display: flex;
    justify-content: center;
    margin-top: 24px;
  }
}
</style>
