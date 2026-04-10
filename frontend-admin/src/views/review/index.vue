<template>
  <div class="review-page">
    <div class="page-header">
      <h2>评价管理</h2>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-form">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable>
            <el-option label="待审核" :value="0" />
            <el-option label="已通过" :value="1" />
            <el-option label="已拒绝" :value="2" />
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
        <el-table-column prop="dressName" label="礼服" width="150" />
        <el-table-column label="评分" width="140">
          <template #default="{ row }">
            <el-rate v-model="row.rating" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="内容" min-width="200" show-overflow-tooltip />
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <div v-if="row.images" class="review-images">
              <el-image
                v-for="(img, idx) in row.images.split(',')"
                :key="idx"
                :src="img"
                :preview-src-list="row.images.split(',')"
                fit="cover"
                class="review-image"
              />
            </div>
            <span v-else class="text-secondary">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleAudit(row, 1)">通过</el-button>
              <el-button type="warning" size="small" @click="handleAudit(row, 2)">拒绝</el-button>
            </template>
            <el-button type="primary" size="small" @click="handleReply(row)">回复</el-button>
            <el-popconfirm title="确定删除该评价吗？" @confirm="handleDelete(row)">
              <template #reference>
                <el-button type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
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
    
    <!-- 回复对话框 -->
    <el-dialog v-model="replyVisible" title="回复评价" width="500px">
      <el-form :model="replyForm" label-width="80px">
        <el-form-item label="评价内容">
          <div class="review-content">{{ replyForm.content }}</div>
        </el-form-item>
        <el-form-item label="回复">
          <el-input v-model="replyForm.reply" type="textarea" :rows="4" placeholder="请输入回复内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmitReply">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getReviewList, auditReview, deleteReview } from '@/api/review'
import { withMinLoading } from '@/composables/useMinLoading'

const loading = ref(false)
const submitLoading = ref(false)
const replyVisible = ref(false)
const tableData = ref([])

const queryForm = reactive({
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const replyForm = reactive({
  id: null,
  content: '',
  reply: ''
})

const getStatusText = (status) => {
  const map = { 0: '待审核', 1: '已通过', 2: '已拒绝' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'warning', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await withMinLoading(() => getReviewList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    }))()
    tableData.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取评价列表失败:', error)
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

const handleAudit = async (row, status) => {
  const action = status === 1 ? '通过' : '拒绝'
  await ElMessageBox.confirm(`确定要${action}该评价吗？`, '提示', { type: 'warning' })
  
  try {
    await auditReview(row.id, status, null)
    ElMessage.success(`已${action}`)
    fetchData()
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleReply = (row) => {
  replyForm.id = row.id
  replyForm.content = row.content
  replyForm.reply = row.adminReply || ''
  replyVisible.value = true
}

const handleSubmitReply = async () => {
  if (!replyForm.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }
  
  submitLoading.value = true
  try {
    await auditReview(replyForm.id, 1, replyForm.reply)
    ElMessage.success('回复成功')
    replyVisible.value = false
    fetchData()
  } catch (error) {
    console.error('回复失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleDelete = async (row) => {
  try {
    await deleteReview(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.review-page {
  .review-images {
    display: flex;
    gap: 4px;
    
    .review-image {
      width: 40px;
      height: 40px;
      border-radius: 4px;
    }
  }
  
  .text-secondary {
    color: #9CA3AF;
  }
  
  .review-content {
    background: #F9FAFB;
    padding: 12px;
    border-radius: 8px;
    color: #6B7280;
    line-height: 1.6;
  }
}
</style>
