<template>
  <div class="appointment-page container">
    <h1 class="page-title">我的预约</h1>
    
    <div class="appointment-list" v-loading="loading">
      <template v-if="appointments.length">
        <div v-for="item in appointments" :key="item.id" class="appointment-card card">
          <div class="card-header">
            <span class="time">预约时间: {{ item.appointmentTime }}</span>
            <el-tag :type="getStatusType(item.status)" size="small">{{ getStatusText(item.status) }}</el-tag>
          </div>
          
          <div class="card-body" @click="$router.push(`/dress/${item.dressId}`)">
            <el-image :src="item.dressImage" fit="cover" class="dress-image" />
            <div class="dress-info">
              <div class="dress-name">{{ item.dressName }}</div>
              <div class="contact-info">
                <span>联系人: {{ item.contactName }}</span>
                <span>电话: {{ item.contactPhone }}</span>
              </div>
              <div v-if="item.remark" class="remark">备注: {{ item.remark }}</div>
            </div>
          </div>
          
          <div class="card-footer">
            <span class="create-time">创建于 {{ item.createTime }}</span>
            <el-button v-if="item.status < 2" type="danger" size="small" @click="handleCancel(item)">
              取消预约
            </el-button>
          </div>
        </div>
      </template>
      
      <div v-else class="empty-state">
        <el-icon class="empty-icon"><Calendar /></el-icon>
        <p class="empty-text">暂无预约</p>
        <el-button type="primary" @click="$router.push('/category')">去预约</el-button>
      </div>
    </div>
    
    <div v-if="total > pageSize" class="pagination-wrap">
      <el-pagination v-model:current-page="pageNum" :total="total" :page-size="pageSize" layout="prev, pager, next" @current-change="fetchData" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyAppointments, cancelAppointment } from '@/api'

const loading = ref(false)
const appointments = ref([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

const getStatusText = (status) => {
  const map = { 0: '待确认', 1: '已确认', 2: '已完成', 3: '已取消' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'primary', 2: 'success', 3: 'info' }
  return map[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMyAppointments({ pageNum: pageNum.value, pageSize: pageSize.value })
    appointments.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {} finally {
    loading.value = false
  }
}

const handleCancel = async (item) => {
  await ElMessageBox.confirm('确定取消该预约吗？', '提示', { type: 'warning' })
  try {
    await cancelAppointment(item.id)
    ElMessage.success('预约已取消')
    fetchData()
  } catch (e) {}
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.appointment-page {
  .appointment-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
    min-height: 400px;
  }
  
  .appointment-card {
    padding: 20px;
    
    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 16px;
      
      .time { color: #6B7280; font-size: 14px; }
    }
    
    .card-body {
      display: flex;
      gap: 16px;
      cursor: pointer;
      
      .dress-image {
        width: 100px;
        height: 100px;
        border-radius: 8px;
      }
      
      .dress-info {
        flex: 1;
        
        .dress-name {
          font-size: 16px;
          font-weight: 500;
          margin-bottom: 8px;
          
          &:hover { color: #3B82F6; }
        }
        
        .contact-info {
          display: flex;
          gap: 20px;
          color: #6B7280;
          font-size: 14px;
          margin-bottom: 8px;
        }
        
        .remark {
          font-size: 13px;
          color: #9CA3AF;
        }
      }
    }
    
    .card-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid #E5E7EB;
      
      .create-time { font-size: 12px; color: #9CA3AF; }
    }
  }
  
  .pagination-wrap {
    display: flex;
    justify-content: center;
    margin-top: 24px;
  }
}
</style>
