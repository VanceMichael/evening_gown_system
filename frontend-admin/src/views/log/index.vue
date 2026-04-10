<template>
  <div class="log-page">
    <div class="page-header">
      <h2>操作日志</h2>
      <el-popconfirm title="确定要清空所有日志吗？" @confirm="handleClear">
        <template #reference>
          <el-button type="danger">
            <el-icon><Delete /></el-icon>清空日志
          </el-button>
        </template>
      </el-popconfirm>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-form">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="模块">
          <el-input v-model="queryForm.module" placeholder="操作模块" clearable />
        </el-form-item>
        <el-form-item label="用户">
          <el-input v-model="queryForm.username" placeholder="用户名" clearable />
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
        <el-table-column prop="module" label="模块" width="100" />
        <el-table-column prop="operation" label="操作" width="120" />
        <el-table-column prop="method" label="请求方法" min-width="200" show-overflow-tooltip />
        <el-table-column prop="ip" label="IP" width="130" />
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
              {{ row.status === 1 ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="100">
          <template #default="{ row }">{{ row.costTime }}ms</template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
      </el-table>
      
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="pagination.pageNum"
          v-model:page-size="pagination.pageSize"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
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
import { ElMessage } from 'element-plus'
import { getLogList, clearLogs } from '@/api/log'
import { withMinLoading } from '@/composables/useMinLoading'

const loading = ref(false)
const tableData = ref([])

const queryForm = reactive({
  module: '',
  username: ''
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 20,
  total: 0
})

const fetchData = async () => {
  loading.value = true
  try {
    const res = await withMinLoading(() => getLogList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    }))()
    tableData.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取日志列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryForm.module = ''
  queryForm.username = ''
  handleSearch()
}

const handleClear = async () => {
  try {
    await clearLogs()
    ElMessage.success('日志已清空')
    fetchData()
  } catch (error) {
    console.error('清空失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>
