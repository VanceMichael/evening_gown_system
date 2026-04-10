<template>
  <div class="detail-page container" v-loading="loading">
    <template v-if="dress">
      <div class="detail-content">
        <!-- 图片区 -->
        <div class="image-section">
          <el-image :src="mainImage" fit="cover" class="main-image">
            <template #error><div class="image-placeholder"><el-icon><Picture /></el-icon></div></template>
          </el-image>
          <div v-if="dress.images?.length" class="thumb-list">
            <div 
              v-for="(img, idx) in dress.images" 
              :key="idx" 
              :class="['thumb-item', { active: mainImage === img.url }]"
              @click="mainImage = img.url"
            >
              <el-image :src="img.url" fit="cover" />
            </div>
          </div>
        </div>
        
        <!-- 信息区 -->
        <div class="info-section">
          <h1 class="dress-name">{{ dress.name }}</h1>
          
          <div class="price-box">
            <div class="price-row">
              <span class="label">购买价格</span>
              <span class="price">¥{{ dress.price }}</span>
            </div>
            <div class="price-row">
              <span class="label">租赁价格</span>
              <span class="rental-price">¥{{ dress.rentalPrice }}/天</span>
            </div>
          </div>
          
          <div class="meta-info">
            <div class="meta-item"><span class="label">品牌</span><span>{{ dress.brand || '无' }}</span></div>
            <div class="meta-item"><span class="label">颜色</span><span>{{ dress.color || '无' }}</span></div>
            <div class="meta-item"><span class="label">评分</span><span class="rating">{{ dress.rating }} 分</span></div>
            <div class="meta-item"><span class="label">销量</span><span>{{ dress.sales }}</span></div>
          </div>
          
          <div class="size-select">
            <span class="label">尺码</span>
            <div class="size-options">
              <div 
                v-for="size in dress.sizes" 
                :key="size.id" 
                :class="['size-item', { active: selectedSize === size.size, disabled: size.stock <= 0 }]"
                @click="size.stock > 0 && (selectedSize = size.size)"
              >
                {{ size.size }}
                <span v-if="size.stock <= 0" class="stock-out">缺货</span>
              </div>
            </div>
          </div>
          
          <div class="quantity-select">
            <span class="label">数量</span>
            <el-input-number v-model="quantity" :min="1" :max="selectedSizeStock" />
            <span v-if="selectedSizeStock > 0" class="stock-info">库存: {{ selectedSizeStock }}</span>
          </div>
          
          <div class="type-select">
            <span class="label">类型</span>
            <el-radio-group v-model="orderType">
              <el-radio :value="1">购买</el-radio>
              <el-radio :value="2">租赁</el-radio>
            </el-radio-group>
          </div>
          
          <div v-if="orderType === 2" class="rental-select">
            <span class="label">租期</span>
            <div class="rental-picker">
              <el-date-picker 
                v-model="rentalDateRange" 
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                :disabled-date="disabledRentalDate"
                @change="handleRentalDateChange"
              />
              <span v-if="rentalDays > 0" class="rental-days-info">
                共 <strong>{{ rentalDays }}</strong> 天，租金：<strong class="rental-total">¥{{ (dress.rentalPrice * rentalDays).toFixed(2) }}</strong>
              </span>
            </div>
          </div>
          
          <div class="action-buttons">
            <el-button type="danger" size="large" class="btn-buy" @click="handleBuyNow" :loading="buyNowLoading">
              <el-icon><Sell /></el-icon>{{ orderType === 1 ? '立即购买' : '立即租赁' }}
            </el-button>
            <el-button type="primary" size="large" class="btn-cart" @click="handleAddCart" :loading="cartLoading">
              <el-icon><ShoppingCart /></el-icon>加入购物车
            </el-button>
            <el-button size="large" class="btn-fav" @click="handleFavorite" :loading="favLoading">
              <el-icon><Star :style="{ color: isFavorite ? '#F59E0B' : '' }" /></el-icon>
              {{ isFavorite ? '已收藏' : '收藏' }}
            </el-button>
            <el-button size="large" class="btn-appoint" @click="showAppointment = true">
              <el-icon><Calendar /></el-icon>预约试穿
            </el-button>
          </div>
        </div>
      </div>
      
      <!-- 描述和评价 -->
      <div class="detail-tabs">
        <el-tabs v-model="activeTab">
          <el-tab-pane label="商品描述" name="desc">
            <div class="desc-content">{{ dress.description || '暂无描述' }}</div>
          </el-tab-pane>
          <el-tab-pane label="用户评价" name="review">
            <div class="review-list">
              <div v-for="review in reviews" :key="review.id" class="review-item">
                <div class="review-header">
                  <el-avatar :size="40" :src="review.userAvatar">{{ review.username?.charAt(0) }}</el-avatar>
                  <div class="review-user">
                    <span class="username">{{ review.username }}</span>
                    <el-rate v-model="review.rating" disabled size="small" />
                  </div>
                  <span class="review-time">{{ review.createTime }}</span>
                </div>
                <div class="review-content">{{ review.content }}</div>
                <div v-if="review.adminReply" class="admin-reply">
                  <span class="reply-label">店家回复：</span>{{ review.adminReply }}
                </div>
              </div>
              <div v-if="!reviews.length" class="empty-state">
                <p class="empty-text">暂无评价</p>
              </div>
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
    </template>
    
    <!-- 预约弹窗 -->
    <el-dialog v-model="showAppointment" title="预约试穿" width="500px">
      <el-form ref="appointFormRef" :model="appointForm" :rules="appointRules" label-width="100px">
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-date-picker v-model="appointForm.appointmentTime" type="datetime" placeholder="选择时间" :disabled-date="disabledDate" />
        </el-form-item>
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="appointForm.contactName" placeholder="请输入联系人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="appointForm.contactPhone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="appointForm.remark" type="textarea" :rows="3" placeholder="选填" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAppointment = false">取消</el-button>
        <el-button type="primary" :loading="appointLoading" @click="handleAppointment">提交预约</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, watch, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getDressDetail, getDressReviews, addFavorite, removeFavorite, checkFavorite, createAppointment } from '@/api'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const loading = ref(true)
const cartLoading = ref(false)
const buyNowLoading = ref(false)
const favLoading = ref(false)
const appointLoading = ref(false)
const dress = ref(null)
const mainImage = ref('')
const selectedSize = ref('')
const quantity = ref(1)
const orderType = ref(1) // 1-购买，2-租赁
const rentalDateRange = ref(null) // 租赁日期范围
const rentalDays = ref(0) // 租赁天数
const isFavorite = ref(false)

// 计算当前选中尺码的库存
const selectedSizeStock = computed(() => {
  if (!dress.value?.sizes || !selectedSize.value) return 0
  const size = dress.value.sizes.find(s => s.size === selectedSize.value)
  return size ? size.stock : 0
})

// 监听尺码变化，如果当前数量超过库存则自动调整
watch(selectedSize, () => {
  if (quantity.value > selectedSizeStock.value && selectedSizeStock.value > 0) {
    quantity.value = selectedSizeStock.value
  }
})
const activeTab = ref('desc')
const reviews = ref([])
const showAppointment = ref(false)
const appointFormRef = ref()

const appointForm = reactive({
  appointmentTime: null,
  contactName: '',
  contactPhone: '',
  remark: ''
})

const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请输入联系电话'))
    return
  }
  const phoneReg = /^1[3-9]\d{9}$/
  if (!phoneReg.test(value)) {
    callback(new Error('请输入正确的手机号格式'))
  } else {
    callback()
  }
}

const appointRules = {
  appointmentTime: [{ required: true, message: '请选择预约时间', trigger: 'change' }],
  contactName: [{ required: true, message: '请输入联系人', trigger: 'blur' }],
  contactPhone: [{ required: true, validator: validatePhone, trigger: 'blur' }]
}

const disabledDate = (date) => date.getTime() < Date.now() - 24 * 60 * 60 * 1000

// 租赁日期不能选过去的日期
const disabledRentalDate = (date) => date.getTime() < Date.now() - 24 * 60 * 60 * 1000

// 计算租赁天数（向上取整：超过1天不到2天按2天算）
const handleRentalDateChange = (val) => {
  if (val && val.length === 2) {
    const start = new Date(val[0])
    const end = new Date(val[1])
    const diffTime = end.getTime() - start.getTime()
    const diffDays = diffTime / (1000 * 60 * 60 * 24)
    // 向上取整，至少1天
    rentalDays.value = Math.max(1, Math.ceil(diffDays))
  } else {
    rentalDays.value = 0
  }
}

const fetchDetail = async () => {
  loading.value = true
  try {
    const res = await getDressDetail(route.params.id)
    dress.value = res.data
    mainImage.value = res.data.mainImage || res.data.images?.[0]?.url
    if (res.data.sizes?.length) {
      const available = res.data.sizes.find(s => s.stock > 0)
      if (available) selectedSize.value = available.size
    }
    
    // 获取评价
    const reviewRes = await getDressReviews(route.params.id, { pageNum: 1, pageSize: 10 })
    reviews.value = reviewRes.data.list || []
    
    // 检查收藏状态
    if (userStore.isLogin) {
      const favRes = await checkFavorite(route.params.id)
      isFavorite.value = favRes.data.favorite
    }
  } catch (e) {
    ElMessage.error('获取详情失败')
  } finally {
    loading.value = false
  }
}

// 验证选项（尺码、租期等）
const validateOptions = () => {
  if (!selectedSize.value) {
    ElMessage.warning('请选择尺码')
    return false
  }
  // 验证数量不能超过库存
  if (quantity.value > selectedSizeStock.value) {
    ElMessage.warning(`所选尺码库存不足，当前库存: ${selectedSizeStock.value}`)
    return false
  }
  // 如果是租赁，验证租赁日期
  if (orderType.value === 2) {
    if (!rentalDateRange.value || rentalDateRange.value.length !== 2) {
      ElMessage.warning('请选择租赁日期')
      return false
    }
    if (rentalDays.value < 1) {
      ElMessage.warning('租赁天数至少为1天')
      return false
    }
  }
  return true
}

const handleAddCart = async () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!validateOptions()) return
  
  cartLoading.value = true
  try {
    await cartStore.addItem({
      dressId: dress.value.id,
      size: selectedSize.value,
      quantity: quantity.value,
      type: orderType.value,
      rentalDays: orderType.value === 2 ? rentalDays.value : 0
    })
    ElMessage.success('已加入购物车')
  } catch (e) {} finally {
    cartLoading.value = false
  }
}

// 立即购买/租赁
const handleBuyNow = () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  if (!validateOptions()) return
  
  buyNowLoading.value = true
  try {
    // 构建立即购买商品数据
    const buyNowItem = {
      dressId: dress.value.id,
      dressName: dress.value.name,
      dressImage: dress.value.mainImage || dress.value.images?.[0]?.url,
      dressPrice: dress.value.price,
      rentalPrice: dress.value.rentalPrice,
      size: selectedSize.value,
      quantity: quantity.value,
      type: orderType.value,
      rentalDays: orderType.value === 2 ? rentalDays.value : 0,
      // 租赁时传递租赁日期范围
      rentalStart: orderType.value === 2 && rentalDateRange.value ? rentalDateRange.value[0] : null,
      rentalEnd: orderType.value === 2 && rentalDateRange.value ? rentalDateRange.value[1] : null
    }
    
    // 设置立即购买商品
    cartStore.setBuyNowItem(buyNowItem)
    
    // 跳转到结账页
    router.push('/checkout')
  } finally {
    buyNowLoading.value = false
  }
}

const handleFavorite = async () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  favLoading.value = true
  try {
    if (isFavorite.value) {
      await removeFavorite(dress.value.id)
      isFavorite.value = false
      ElMessage.success('已取消收藏')
    } else {
      await addFavorite(dress.value.id)
      isFavorite.value = true
      ElMessage.success('收藏成功')
    }
  } catch (e) {} finally {
    favLoading.value = false
  }
}

const handleAppointment = async () => {
  if (!userStore.isLogin) {
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return
  }
  await appointFormRef.value.validate(async (valid) => {
    if (!valid) return
    appointLoading.value = true
    try {
      await createAppointment({ ...appointForm, dressId: dress.value.id })
      ElMessage.success('预约成功')
      showAppointment.value = false
    } catch (e) {} finally {
      appointLoading.value = false
    }
  })
}

onMounted(fetchDetail)
</script>

<style lang="scss" scoped>
.detail-page {
  .detail-content {
    display: flex;
    gap: 40px;
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    margin-bottom: 24px;
  }
  
  .image-section {
    width: 480px;
    flex-shrink: 0;
    
    .main-image {
      width: 100%;
      aspect-ratio: 3/4;
      border-radius: 12px;
      overflow: hidden;
    }
    
    .thumb-list {
      display: flex;
      gap: 10px;
      margin-top: 12px;
      
      .thumb-item {
        width: 72px;
        height: 72px;
        border-radius: 8px;
        overflow: hidden;
        cursor: pointer;
        border: 2px solid transparent;
        
        &.active { border-color: #3B82F6; }
        
        .el-image { width: 100%; height: 100%; }
      }
    }
  }
  
  .info-section {
    flex: 1;
    
    .dress-name {
      font-size: 24px;
      font-weight: 600;
      color: #1F2937;
      margin: 0 0 20px;
    }
    
    .price-box {
      background: #FEF3C7;
      border-radius: 8px;
      padding: 16px;
      margin-bottom: 20px;
      
      .price-row {
        display: flex;
        align-items: baseline;
        gap: 12px;
        
        &:not(:last-child) { margin-bottom: 8px; }
        
        .label { color: #92400E; font-size: 14px; }
        .price { font-size: 28px; font-weight: 600; color: #DC2626; }
        .rental-price { font-size: 18px; font-weight: 500; color: #F59E0B; }
      }
    }
    
    .meta-info {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 12px;
      margin-bottom: 20px;
      
      .meta-item {
        .label { color: #6B7280; margin-right: 8px; }
        .rating { color: #F59E0B; font-weight: 600; }
      }
    }
    
    .size-select, .quantity-select, .type-select, .rental-select {
      display: flex;
      align-items: center;
      gap: 16px;
      margin-bottom: 20px;
      
      .label { color: #6B7280; width: 40px; flex-shrink: 0; }
    }
    
    .quantity-select {
      .stock-info {
        color: #9CA3AF;
        font-size: 13px;
      }
    }
    
    .rental-select {
      .rental-picker {
        display: flex;
        align-items: center;
        gap: 16px;
        flex-wrap: wrap;
        
        .rental-days-info {
          color: #6B7280;
          font-size: 14px;
          
          strong { color: #1F2937; }
          .rental-total { color: #F59E0B; font-size: 16px; }
        }
      }
    }
    
    .size-options {
      display: flex;
      gap: 10px;
      
      .size-item {
        min-width: 48px;
        height: 36px;
        padding: 0 12px;
        border: 1px solid #E5E7EB;
        border-radius: 6px;
        display: flex;
        align-items: center;
        justify-content: center;
        cursor: pointer;
        transition: all 0.3s;
        position: relative;
        
        &:hover:not(.disabled) { border-color: #3B82F6; }
        &.active { border-color: #3B82F6; background: #DBEAFE; color: #3B82F6; }
        &.disabled { opacity: 0.5; cursor: not-allowed; }
        
        .stock-out { font-size: 10px; color: #EF4444; margin-left: 4px; }
      }
    }
    
    .action-buttons {
      display: flex;
      gap: 12px;
      margin-top: 32px;
      
      .el-button {
        padding: 12px 24px;
        font-size: 15px;
        display: inline-flex;
        align-items: center;
        justify-content: center;
        gap: 6px;
        
        .el-icon {
          font-size: 18px;
        }
      }
      
      // 给每个按钮设置固定宽度，防止 loading 或文字变化时宽度跳动
      .btn-buy {
        width: 130px;
      }
      .btn-cart {
        width: 140px;
      }
      .btn-fav {
        width: 110px;
      }
      .btn-appoint {
        width: 130px;
      }
    }
  }
  
  .detail-tabs {
    background: #fff;
    border-radius: 12px;
    padding: 24px;
    
    .desc-content {
      line-height: 1.8;
      color: #4B5563;
      white-space: pre-wrap;
    }
    
    .review-list {
      .review-item {
        padding: 16px 0;
        border-bottom: 1px solid #E5E7EB;
        
        .review-header {
          display: flex;
          align-items: center;
          gap: 12px;
          margin-bottom: 12px;
          
          .review-user {
            flex: 1;
            .username { display: block; font-weight: 500; margin-bottom: 4px; }
          }
          
          .review-time { font-size: 12px; color: #9CA3AF; }
        }
        
        .review-content { color: #4B5563; line-height: 1.6; }
        
        .admin-reply {
          margin-top: 12px;
          padding: 12px;
          background: #F9FAFB;
          border-radius: 8px;
          font-size: 13px;
          color: #6B7280;
          
          .reply-label { color: #3B82F6; font-weight: 500; }
        }
      }
    }
  }
  
  .image-placeholder {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #F3F4F6;
    .el-icon { font-size: 64px; color: #D1D5DB; }
  }
}
</style>
