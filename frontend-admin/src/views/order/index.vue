<template>
  <div class="order-page">
    <div class="page-header">
      <h2>订单管理</h2>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-form">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="订单号">
          <el-input v-model="queryForm.orderNo" placeholder="请输入订单号" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable>
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>搜索
          </el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>
    
    <!-- 表格 -->
    <div class="table-card">
      <el-table :data="tableData" v-loading="loading" stripe>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.orderType === 1 ? 'primary' : 'success'" size="small">
              {{ row.orderType === 1 ? '购买' : '租赁' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="商品" min-width="200">
          <template #default="{ row }">
            <div v-if="row.items?.length" class="order-items">
              <div v-for="item in row.items.slice(0, 2)" :key="item.id" class="order-item">
                {{ item.dressName }} x{{ item.quantity }}
              </div>
              <div v-if="row.items.length > 2" class="more-items">等{{ row.items.length }}件商品</div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="金额" width="140">
          <template #default="{ row }">
            <div class="amount">¥{{ formatAmount(row.totalAmount) }}</div>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleDetail(row)">详情</el-button>
            <el-dropdown v-if="[0, 1, 3].includes(row.status)" @command="(cmd) => handleStatusChange(row, cmd)">
              <el-button type="success" size="small">
                处理<el-icon style="margin-left: 4px;"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item v-if="row.status === 1" :command="2">发货</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 3" :command="4">完成</el-dropdown-item>
                  <el-dropdown-item v-if="row.status === 0" :command="5" divided>取消</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
        </el-table-column>
      </el-table>
      
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </div>
    
    <!-- 详情对话框 -->
    <el-dialog v-model="detailVisible" title="订单详情" width="700px">
      <div v-if="currentOrder" class="order-detail">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ currentOrder.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="订单类型">
            {{ currentOrder.orderType === 1 ? '购买' : '租赁' }}
          </el-descriptions-item>
          <el-descriptions-item label="用户">{{ currentOrder.username }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(currentOrder.status)" size="small">
              {{ getStatusText(currentOrder.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="总金额">
            <span class="amount">¥{{ formatAmount(currentOrder.totalAmount) }}</span>
          </el-descriptions-item>
          <el-descriptions-item label="收货人">{{ currentOrder.receiverName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ currentOrder.receiverPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ currentOrder.receiverAddress }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.orderType === 2" label="租赁时间" :span="2">
            {{ currentOrder.rentalStart }} 至 {{ currentOrder.rentalEnd }}
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ currentOrder.createTime }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ currentOrder.paymentTime || '-' }}</el-descriptions-item>
          <el-descriptions-item v-if="currentOrder.remark" label="备注" :span="2">{{ currentOrder.remark }}</el-descriptions-item>
        </el-descriptions>
        
        <h4>商品列表</h4>
        <el-table :data="currentOrder.items" border size="small">
          <el-table-column label="商品" min-width="200">
            <template #default="{ row }">
              <div class="item-info">
                <el-image :src="row.dressImage" fit="cover" class="item-image" />
                <span>{{ row.dressName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="size" label="尺码" width="80" />
          <el-table-column prop="quantity" label="数量" width="80" />
          <el-table-column prop="price" label="单价" width="100">
            <template #default="{ row }">¥{{ formatAmount(row.price) }}</template>
          </el-table-column>
          <el-table-column prop="subtotal" label="小计" width="110">
            <template #default="{ row }">
              <span class="amount">¥{{ formatAmount(row.subtotal) }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderList, getOrderDetail, updateOrderStatus } from '@/api/order'
import { withMinLoading } from '@/composables/useMinLoading'

const loading = ref(false)
const detailVisible = ref(false)
const tableData = ref([])
const currentOrder = ref(null)

const statusOptions = [
  { label: '待支付', value: 0 },
  { label: '已支付', value: 1 },
  { label: '已发货', value: 2 },
  { label: '已收货', value: 3 },
  { label: '已完成', value: 4 },
  { label: '已取消', value: 5 }
]

const queryForm = reactive({
  orderNo: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const getStatusText = (status) => {
  const map = { 0: '待支付', 1: '已支付', 2: '已发货', 3: '已收货', 4: '已完成', 5: '已取消', 6: '退款中', 7: '已退款' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'warning', 2: 'primary', 3: 'primary', 4: 'success', 5: 'info', 6: 'warning', 7: 'danger' }
  return map[status] || 'info'
}

// 格式化金额（千位分隔符 + 两位小数）
const formatAmount = (amount) => {
  if (amount === null || amount === undefined) return '0.00'
  return Number(amount).toLocaleString('zh-CN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await withMinLoading(() => getOrderList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    }))()
    tableData.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryForm.orderNo = ''
  queryForm.status = null
  handleSearch()
}

const handleDetail = async (row) => {
  try {
    const res = await getOrderDetail(row.id)
    currentOrder.value = res.data
    detailVisible.value = true
  } catch (error) {
    console.error('获取订单详情失败:', error)
  }
}

const handleStatusChange = async (row, status) => {
  const actionMap = { 2: '发货', 4: '完成', 5: '取消' }
  
  await ElMessageBox.confirm(`确定要${actionMap[status]}该订单吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  
  try {
    await updateOrderStatus(row.id, status)
    ElMessage.success('操作成功')
    fetchData()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.order-page {
  .order-items {
    .order-item {
      font-size: 13px;
      line-height: 1.5;
    }
    .more-items {
      font-size: 12px;
      color: #6B7280;
    }
  }
  
  .amount {
    font-weight: 600;
    color: #EF4444;
  }
  
  .order-detail {
    h4 {
      margin: 20px 0 12px;
      font-size: 14px;
      font-weight: 600;
    }
    
    .item-info {
      display: flex;
      align-items: center;
      gap: 10px;
      
      .item-image {
        width: 50px;
        height: 50px;
        border-radius: 4px;
      }
    }
  }
}
</style>
