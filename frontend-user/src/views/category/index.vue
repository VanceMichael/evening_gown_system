<template>
  <div class="category-page container">
    <div class="page-layout">
      <!-- 侧边筛选 -->
      <aside class="filter-sidebar">
        <div class="filter-card">
          <h3>商品分类</h3>
          <div class="filter-list">
            <div 
              :class="['filter-item', { active: !currentCategory }]" 
              @click="currentCategory = null; fetchData()"
            >
              全部礼服
            </div>
            <div 
              v-for="cat in categories" 
              :key="cat.id" 
              :class="['filter-item', { active: currentCategory === cat.id }]"
              @click="currentCategory = cat.id; fetchData()"
            >
              {{ cat.name }}
            </div>
          </div>
        </div>
      </aside>
      
      <!-- 商品列表 -->
      <main class="product-main">
        <div class="search-bar">
          <el-input v-model="keyword" placeholder="搜索礼服名称" clearable @keyup.enter="handleSearch">
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
        
        <div class="dress-grid" v-loading="loading">
          <template v-if="dressList.length">
            <div v-for="dress in dressList" :key="dress.id" class="card dress-card" @click="$router.push(`/dress/${dress.id}`)">
              <el-image :src="dress.mainImage" fit="cover" class="dress-image">
                <template #error><div class="image-placeholder"><el-icon><Picture /></el-icon></div></template>
              </el-image>
              <div class="dress-info">
                <div class="dress-name">{{ dress.name }}</div>
                <div class="dress-price">
                  <span class="price">¥{{ dress.price }}</span>
                  <span class="rental-price">租赁 ¥{{ dress.rentalPrice }}/天</span>
                </div>
                <div class="dress-meta">
                  <span class="rating"><el-icon><Star /></el-icon>{{ dress.rating }}</span>
                  <span>销量 {{ dress.sales }}</span>
                </div>
              </div>
            </div>
          </template>
          <div v-else class="empty-state">
            <el-icon class="empty-icon"><Box /></el-icon>
            <p class="empty-text">暂无礼服</p>
          </div>
        </div>
        
        <div v-if="total > 0" class="pagination-wrap">
          <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="fetchData"
          />
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { Search } from '@element-plus/icons-vue'
import { getCategoryList, getDressList } from '@/api'

const route = useRoute()

const loading = ref(false)
const categories = ref([])
const dressList = ref([])
const currentCategory = ref(null)
const keyword = ref('')
const pageNum = ref(1)
const pageSize = ref(12)
const total = ref(0)

const fetchCategories = async () => {
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
  } catch (e) {}
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getDressList({
      pageNum: pageNum.value,
      pageSize: pageSize.value,
      categoryId: currentCategory.value,
      keyword: keyword.value,
      status: 1
    })
    dressList.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {} finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pageNum.value = 1
  fetchData()
}

watch(() => route.params.id, (id) => {
  if (id) {
    currentCategory.value = Number(id)
    fetchData()
  }
}, { immediate: true })

onMounted(() => {
  fetchCategories()
  if (!route.params.id) {
    fetchData()
  }
})
</script>

<style lang="scss" scoped>
.category-page {
  .page-layout {
    display: flex;
    gap: 24px;
  }
  
  .filter-sidebar {
    width: 220px;
    flex-shrink: 0;
    
    .filter-card {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
      
      h3 {
        font-size: 16px;
        font-weight: 600;
        margin: 0 0 16px;
        color: #1F2937;
      }
      
      .filter-list {
        .filter-item {
          padding: 10px 12px;
          border-radius: 8px;
          cursor: pointer;
          color: #6B7280;
          transition: all 0.3s;
          
          &:hover {
            background: #F3F4F6;
          }
          
          &.active {
            background: #EDE9FE;
            color: #3B82F6;
            font-weight: 500;
          }
        }
      }
    }
  }
  
  .product-main {
    flex: 1;
    
    .search-bar {
      margin-bottom: 20px;
      
      .el-input {
        max-width: 400px;
      }
    }
    
    .dress-grid {
      display: grid;
      grid-template-columns: repeat(3, 1fr);
      gap: 20px;
      min-height: 400px;
    }
    
    .pagination-wrap {
      margin-top: 24px;
      display: flex;
      justify-content: center;
    }
  }
  
  .image-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F3F4F6;
    
    .el-icon { font-size: 48px; color: #D1D5DB; }
  }
}
</style>
