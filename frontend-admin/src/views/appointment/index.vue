<template>
  <div class="appointment-page">
    <div class="page-header">
      <h2>预约管理</h2>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-form">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable>
            <el-option label="待确认" :value="0" />
            <el-option label="已确认" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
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
        <el-table-column prop="username" label="用户" width="100" />
        <el-table-column label="礼服" min-width="200">
          <template #default="{ row }">
            <div class="dress-info">
              <el-image :src="row.dressImage" fit="cover" class="dress-image" />
              <span>{{ row.dressName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="contactName" label="联系人" width="100" />
        <el-table-column prop="contactPhone" label="联系电话" width="130" />
        <el-table-column prop="appointmentTime" label="预约时间" width="170" />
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
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleConfirm(row)">确认</el-button>
              <el-button type="danger" size="small" @click="handleCancel(row)">取消</el-button>
            </template>
            <template v-else-if="row.status === 1">
              <el-button type="primary" size="small" @click="handleComplete(row)">完成</el-button>
              <el-button type="danger" size="small" @click="handleCancel(row)">取消</el-button>
            </template>
            <span v-else class="text-secondary">-</span>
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAppointmentList, updateAppointmentStatus, cancelAppointment } from '@/api/appointment'
import { withMinLoading } from '@/composables/useMinLoading'

const loading = ref(false)
const tableData = ref([])

const queryForm = reactive({
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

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
    const res = await withMinLoading(() => getAppointmentList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    }))()
    tableData.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取预约列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryForm.status = null
  handleSearch()
}

const handleConfirm = async (row) => {
  await ElMessageBox.confirm('确定要确认该预约吗？', '提示', { type: 'warning' })
  try {
    await updateAppointmentStatus(row.id, 1)
    ElMessage.success('已确认')
    fetchData()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleComplete = async (row) => {
  await ElMessageBox.confirm('确定要完成该预约吗？', '提示', { type: 'warning' })
  try {
    await updateAppointmentStatus(row.id, 2)
    ElMessage.success('已完成')
    fetchData()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleCancel = async (row) => {
  await ElMessageBox.confirm('确定要取消该预约吗？', '提示', { type: 'warning' })
  try {
    await cancelAppointment(row.id)
    ElMessage.success('已取消')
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
.appointment-page {
  .dress-info {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .dress-image {
      width: 50px;
      height: 50px;
      border-radius: 4px;
    }
  }
  
  .text-secondary {
    color: #9CA3AF;
  }
}
</style>
