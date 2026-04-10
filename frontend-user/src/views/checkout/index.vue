<template>
  <div class="checkout-page container">
    <h1 class="page-title">确认订单</h1>
    
    <div class="checkout-content">
      <!-- 收货信息 -->
      <div class="section card">
        <h3 class="section-title">收货信息</h3>
        <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
          <el-row :gutter="20">
            <el-col :span="12">
              <el-form-item label="收货人" prop="receiverName">
                <el-input v-model="form.receiverName" placeholder="请输入收货人姓名" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系电话" prop="receiverPhone">
                <el-input v-model="form.receiverPhone" placeholder="请输入联系电话" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="收货地址" prop="receiverAddress">
            <el-input v-model="form.receiverAddress" placeholder="请输入详细地址" />
          </el-form-item>
          <el-row v-if="hasRentalItems" :gutter="20">
            <el-col :span="12">
              <el-form-item label="租赁开始" prop="rentalStart">
                <el-date-picker v-model="form.rentalStart" type="date" placeholder="选择开始日期" :disabled-date="disabledDate" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="租赁说明">
                <span class="rental-tip">租赁商品将根据各商品的租期天数计算结束日期</span>
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="选填" />
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 商品清单 -->
      <div class="section card">
        <h3 class="section-title">商品清单</h3>
        <div class="item-list">
          <div v-for="item in selectedItems" :key="item.id" class="order-item">
            <el-image :src="item.dressImage" fit="cover" class="item-image">
              <template #error>
                <div class="image-placeholder">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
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
            <div class="item-price">
              <template v-if="item.type === 2">
                ¥{{ item.rentalPrice }}/天 × {{ item.rentalDays }}天 × {{ item.quantity }}
              </template>
              <template v-else>
                ¥{{ item.dressPrice }} × {{ item.quantity }}
              </template>
            </div>
            <div class="item-subtotal">
              ¥{{ item.type === 2 ? (item.rentalPrice * item.rentalDays * item.quantity).toFixed(2) : (item.dressPrice * item.quantity).toFixed(2) }}
            </div>
          </div>
        </div>
      </div>
      
      <!-- 结算信息 -->
      <div class="settlement card">
        <div class="settlement-row">
          <span>商品金额</span>
          <span>¥{{ totalAmount.toFixed(2) }}</span>
        </div>
        <div class="settlement-row total">
          <span>应付金额</span>
          <span class="price">¥{{ totalAmount.toFixed(2) }}</span>
        </div>
        <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleSubmit">
          提交订单
        </el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { useCartStore } from '@/stores/cart'
import { createOrder } from '@/api'
import dayjs from 'dayjs'

const router = useRouter()
const cartStore = useCartStore()

const formRef = ref()
const loading = ref(false)

const selectedItems = computed(() => cartStore.selectedItems)

const form = reactive({
  receiverName: '',
  receiverPhone: '',
  receiverAddress: '',
  rentalStart: null,
  remark: ''
})

// 是否有租赁商品
const hasRentalItems = computed(() => selectedItems.value.some(item => item.type === 2))

// 判断订单类型：如果所有商品都是购买则为1，有租赁则为2（混合订单按租赁处理）
const orderType = computed(() => hasRentalItems.value ? 2 : 1)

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

// 动态验证租赁开始时间
const validateRentalStart = (rule, value, callback) => {
  if (!hasRentalItems.value) {
    callback()
    return
  }
  if (!value) {
    callback(new Error('请选择租赁开始日期'))
    return
  }
  callback()
}

const rules = {
  receiverName: [{ required: true, message: '请输入收货人', trigger: 'blur' }],
  receiverPhone: [{ required: true, validator: validatePhone, trigger: 'blur' }],
  receiverAddress: [{ required: true, message: '请输入收货地址', trigger: 'blur' }],
  rentalStart: [{ validator: validateRentalStart, trigger: 'change' }]
}

const disabledDate = (date) => date.getTime() < Date.now() - 24 * 60 * 60 * 1000

// 总金额直接使用购物车计算好的金额（已包含租赁天数）
const totalAmount = computed(() => cartStore.selectedTotal)

const handleSubmit = async () => {
  if (!selectedItems.value.length) {
    ElMessage.warning('请选择商品')
    return
  }
  
  // 如果有租赁商品，必须选择租赁开始日期
  if (hasRentalItems.value && !form.rentalStart) {
    ElMessage.warning('请选择租赁开始日期')
    return
  }
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      // 计算租赁商品中最大的租赁天数，用于计算结束日期
      const maxRentalDays = Math.max(...selectedItems.value.filter(item => item.type === 2).map(item => item.rentalDays || 0), 0)
      
      const data = {
        ...form,
        orderType: orderType.value,
        // 如果有租赁商品，计算结束日期
        rentalEnd: hasRentalItems.value && form.rentalStart 
          ? dayjs(form.rentalStart).add(maxRentalDays, 'day').format('YYYY-MM-DD HH:mm:ss')
          : null,
        rentalStart: form.rentalStart ? dayjs(form.rentalStart).format('YYYY-MM-DD HH:mm:ss') : null,
        items: selectedItems.value.map(item => ({
          dressId: item.dressId,
          size: item.size,
          quantity: item.quantity,
          type: item.type,
          rentalDays: item.rentalDays || 0
        }))
      }
      
      const res = await createOrder(data)
      ElMessage.success('订单创建成功')
      
      // 清空购物车中已下单的商品
      await cartStore.fetchCart()
      
      router.push(`/order/${res.data.id}`)
    } catch (e) {} finally {
      loading.value = false
    }
  })
}

onMounted(() => {
  if (!selectedItems.value.length) {
    ElMessage.warning('请先选择商品')
    router.push('/cart')
    return
  }
  
  // 如果是立即购买模式，且商品已有租赁日期，预填充租赁开始日期
  if (cartStore.isBuyNowMode && cartStore.buyNowItem?.rentalStart) {
    form.rentalStart = new Date(cartStore.buyNowItem.rentalStart)
  }
})
</script>

<style lang="scss" scoped>
.checkout-page {
  .checkout-content {
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .section {
    padding: 24px;
    
    .section-title {
      font-size: 16px;
      font-weight: 600;
      color: #1F2937;
      margin: 0 0 20px;
      padding-bottom: 12px;
      border-bottom: 1px solid #E5E7EB;
    }
    
    .rental-tip {
      color: #F59E0B;
      font-size: 13px;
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
        
        .image-placeholder {
          width: 100%;
          height: 100%;
          display: flex;
          align-items: center;
          justify-content: center;
          background: #F3F4F6;
          border-radius: 8px;
          
          .el-icon {
            font-size: 24px;
            color: #D1D5DB;
          }
        }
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
      
      .item-price { color: #6B7280; font-size: 13px; }
      .item-subtotal { color: #EF4444; font-weight: 600; min-width: 80px; text-align: right; }
    }
  }
  
  .settlement {
    padding: 24px;
    
    .settlement-row {
      display: flex;
      justify-content: flex-end;
      gap: 20px;
      margin-bottom: 12px;
      color: #6B7280;
      
      &.total {
        font-size: 16px;
        color: #1F2937;
        
        .price {
          font-size: 24px;
          font-weight: 600;
          color: #EF4444;
        }
      }
    }
    
    .submit-btn {
      width: 100%;
      margin-top: 20px;
      height: 48px;
      font-size: 16px;
    }
  }
}
</style>
