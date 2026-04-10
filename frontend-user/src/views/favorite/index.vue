<template>
  <div class="favorite-page container">
    <h1 class="page-title">我的收藏</h1>
    
    <div class="favorite-grid" v-loading="loading">
      <template v-if="favorites.length">
        <div v-for="item in favorites" :key="item.id" class="card dress-card">
          <div class="card-actions">
            <el-button type="danger" :icon="Delete" circle size="small" @click.stop="handleRemove(item)" />
          </div>
          <el-image :src="item.dress?.mainImage" fit="cover" class="dress-image" @click="$router.push(`/dress/${item.dressId}`)">
            <template #error><div class="image-placeholder"><el-icon><Picture /></el-icon></div></template>
          </el-image>
          <div class="dress-info" @click="$router.push(`/dress/${item.dressId}`)">
            <div class="dress-name">{{ item.dress?.name }}</div>
            <div class="dress-price">
              <span class="price">¥{{ item.dress?.price }}</span>
              <span class="rental-price">租赁 ¥{{ item.dress?.rentalPrice }}/天</span>
            </div>
          </div>
        </div>
      </template>
      
      <div v-else class="empty-state full-width">
        <el-icon class="empty-icon"><Star /></el-icon>
        <p class="empty-text">暂无收藏</p>
        <el-button type="primary" @click="$router.push('/category')">去逛逛</el-button>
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
import { Delete } from '@element-plus/icons-vue'
import { getFavorites, removeFavorite } from '@/api'

const loading = ref(false)
const favorites = ref([])
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getFavorites({ pageNum: pageNum.value, pageSize: pageSize.value })
    favorites.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {} finally {
    loading.value = false
  }
}

const handleRemove = async (item) => {
  await ElMessageBox.confirm('确定取消收藏吗？', '提示', { type: 'warning' })
  try {
    await removeFavorite(item.dressId)
    ElMessage.success('已取消收藏')
    fetchData()
  } catch (e) {}
}

onMounted(fetchData)
</script>

<style lang="scss" scoped>
.favorite-page {
  .favorite-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    min-height: 400px;
    
    .full-width {
      grid-column: span 4;
    }
  }
  
  .dress-card {
    position: relative;
    
    .card-actions {
      position: absolute;
      top: 8px;
      right: 8px;
      z-index: 10;
      opacity: 0;
      transition: opacity 0.3s;
    }
    
    &:hover .card-actions {
      opacity: 1;
    }
  }
  
  .image-placeholder {
    width: 100%;
    height: 100%;
    aspect-ratio: 3/4;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F3F4F6;
    
    .el-icon { font-size: 48px; color: #D1D5DB; }
  }
  
  .pagination-wrap {
    display: flex;
    justify-content: center;
    margin-top: 24px;
  }
}
</style>
