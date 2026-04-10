<template>
  <div class="dress-page">
    <div class="page-header">
      <h2>礼服管理</h2>
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon>新增礼服
      </el-button>
    </div>
    
    <!-- 搜索区域 -->
    <div class="search-form">
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="分类">
          <el-select v-model="queryForm.categoryId" placeholder="全部分类" clearable>
            <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="queryForm.keyword" placeholder="名称/描述" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryForm.status" placeholder="全部" clearable>
            <el-option label="上架" :value="1" />
            <el-option label="下架" :value="0" />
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
        <el-table-column label="图片" width="100">
          <template #default="{ row }">
            <el-image 
              :src="row.mainImage || defaultImage" 
              :preview-src-list="row.mainImage ? [row.mainImage] : []" 
              fit="cover" 
              class="dress-image"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="名称" min-width="150" />
        <el-table-column prop="categoryName" label="分类" width="100" />
        <el-table-column label="购买价格" width="110">
          <template #default="{ row }">
            <span class="price-text">¥{{ row.price }}</span>
          </template>
        </el-table-column>
        <el-table-column label="租赁价格" width="120">
          <template #default="{ row }">
            <span class="price-text rental">¥{{ row.rentalPrice }}<span class="text-secondary">/天</span></span>
          </template>
        </el-table-column>
        <el-table-column prop="stock" label="库存" width="80" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column prop="rating" label="评分" width="80">
          <template #default="{ row }">
            <span class="rating">{{ row.rating }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="1"
              :inactive-value="0"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-popconfirm title="确定删除该礼服吗？" @confirm="handleDelete(row)">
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
    
    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑礼服' : '新增礼服'" width="700px" class="form-dialog">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入礼服名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="分类" prop="categoryId">
              <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%">
                <el-option v-for="item in categoryList" :key="item.id" :label="item.name" :value="item.id" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="购买价格" prop="price">
              <el-input-number v-model="form.price" :min="0" :max="99999" :precision="2" :controls="false" style="width: 100%">
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="租赁价格" prop="rentalPrice">
              <el-input-number v-model="form.rentalPrice" :min="0" :max="99999" :precision="2" :controls="false" style="width: 100%">
                <template #prefix>¥</template>
              </el-input-number>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" placeholder="品牌" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="颜色">
              <el-input v-model="form.color" placeholder="颜色" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入描述" />
        </el-form-item>
        <el-form-item label="主图" prop="mainImage">
          <div class="upload-wrapper">
            <el-upload
              class="image-uploader"
              action="/api/file/upload"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              :before-upload="beforeUpload"
              accept=".jpg,.jpeg,.png,.gif,.webp"
            >
              <img v-if="form.mainImage" :src="form.mainImage" class="uploaded-image" />
              <el-icon v-else class="upload-icon"><Plus /></el-icon>
            </el-upload>
            <div class="upload-tip">支持 jpg、png、gif 格式，不超过 10MB</div>
          </div>
        </el-form-item>
        <el-form-item label="尺码库存">
          <div class="sizes-input">
            <div class="sizes-header">
              <span class="header-size">尺码</span>
              <span class="header-stock">库存</span>
              <span class="header-action">操作</span>
            </div>
            <div v-for="(size, index) in form.sizes" :key="index" class="size-item">
              <el-input v-model="size.size" placeholder="尺码" class="size-input" />
              <el-input-number v-model="size.stock" :min="0" :max="99999" placeholder="库存" class="stock-input" />
              <el-button type="danger" :icon="Delete" circle size="small" @click="form.sizes.splice(index, 1)" />
            </div>
            <div class="sizes-footer">
              <el-button type="primary" size="small" @click="form.sizes.push({ size: '', stock: 0 })">
                <el-icon><Plus /></el-icon>添加尺码
              </el-button>
              <span class="total-stock">总库存: <strong>{{ totalStock }}</strong></span>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage } from 'element-plus'
import { Delete, Picture } from '@element-plus/icons-vue'
import { getDressList, createDress, updateDress, deleteDress, updateDressStatus, getDressDetail } from '@/api/dress'
import { getCategoryList } from '@/api/category'
import { useUserStore } from '@/stores/user'
import { withMinLoading } from '@/composables/useMinLoading'

const userStore = useUserStore()

// 默认图片（SVG 占位图）
const defaultImage = 'data:image/svg+xml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHdpZHRoPSIxMDAiIGhlaWdodD0iMTAwIiB2aWV3Qm94PSIwIDAgMTAwIDEwMCI+PHJlY3Qgd2lkdGg9IjEwMCIgaGVpZ2h0PSIxMDAiIGZpbGw9IiNmNWY1ZjUiLz48dGV4dCB4PSI1MCIgeT0iNTAiIGZvbnQtc2l6ZT0iMTIiIGZpbGw9IiNjY2MiIHRleHQtYW5jaG9yPSJtaWRkbGUiIGR5PSIuM2VtIj7mmoLml6Dlm77niYc8L3RleHQ+PC9zdmc+'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const tableData = ref([])
const categoryList = ref([])
const formRef = ref()

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

// 计算总库存（所有尺码库存之和）
const totalStock = computed(() => {
  return form.sizes.reduce((sum, item) => sum + (item.stock || 0), 0)
})

const queryForm = reactive({
  categoryId: null,
  keyword: '',
  status: null
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const initForm = () => ({
  id: null,
  categoryId: null,
  name: '',
  description: '',
  price: 0,
  rentalPrice: 0,
  brand: '',
  color: '',
  material: '',
  mainImage: '',
  stock: 0,
  status: 1,
  images: [],
  sizes: [{ size: 'S', stock: 0 }, { size: 'M', stock: 0 }, { size: 'L', stock: 0 }]
})

const form = reactive(initForm())

// 校验租赁价格不能超过购买价格
const validateRentalPrice = (rule, value, callback) => {
  if (value !== null && value !== undefined && form.price !== null && form.price !== undefined) {
    if (value > form.price) {
      callback(new Error('租赁价格不能超过购买价格'))
    } else {
      callback()
    }
  } else {
    callback()
  }
}

const rules = {
  name: [{ required: true, message: '请输入名称', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [
    { required: true, message: '请输入购买价格', trigger: 'blur' },
    { type: 'number', max: 99999, message: '购买价格不能超过99999', trigger: 'blur' }
  ],
  rentalPrice: [
    { required: true, message: '请输入租赁价格', trigger: 'blur' },
    { type: 'number', max: 99999, message: '租赁价格不能超过99999', trigger: 'blur' },
    { validator: validateRentalPrice, trigger: 'blur' }
  ],
  mainImage: [{ required: true, message: '请上传主图', trigger: 'change' }]
}

const fetchCategories = async () => {
  try {
    const res = await getCategoryList(true)
    categoryList.value = res.data || []
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await withMinLoading(() => getDressList({
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize,
      ...queryForm
    }))()
    tableData.value = res.data.list || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error('获取礼服列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.pageNum = 1
  fetchData()
}

const handleReset = () => {
  queryForm.categoryId = null
  queryForm.keyword = ''
  queryForm.status = null
  handleSearch()
}

const handleAdd = () => {
  Object.assign(form, initForm())
  dialogVisible.value = true
  // 清除表单校验状态
  nextTick(() => {
    formRef.value?.clearValidate()
  })
}

const handleEdit = async (row) => {
  try {
    const res = await getDressDetail(row.id)
    const data = res.data
    Object.assign(form, {
      id: data.id,
      categoryId: data.categoryId,
      name: data.name,
      description: data.description,
      price: data.price,
      rentalPrice: data.rentalPrice,
      brand: data.brand,
      color: data.color,
      material: data.material,
      mainImage: data.mainImage,
      stock: data.stock,
      status: data.status,
      images: data.images?.map(img => img.url) || [],
      sizes: data.sizes?.length ? data.sizes.map(s => ({ size: s.size, stock: s.stock })) : [{ size: 'S', stock: 0 }, { size: 'M', stock: 0 }, { size: 'L', stock: 0 }]
    })
    dialogVisible.value = true
    // 清除表单校验状态
    nextTick(() => {
      formRef.value?.clearValidate()
    })
  } catch (error) {
    console.error('获取详情失败:', error)
  }
}

const beforeUpload = (file) => {
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  const isValidType = allowedTypes.includes(file.type)
  const isLt10M = file.size / 1024 / 1024 < 10

  if (!isValidType) {
    ElMessage.error('只能上传 JPG、PNG、GIF、WEBP 格式的图片')
    return false
  }
  if (!isLt10M) {
    ElMessage.error('图片大小不能超过 10MB')
    return false
  }
  return true
}

const handleUploadSuccess = (res) => {
  if (res.code === 200) {
    form.mainImage = res.data
    ElMessage.success('上传成功')
    formRef.value?.validateField('mainImage')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleUploadError = (error) => {
  let message = '图片上传失败，请重试'
  try {
    const res = JSON.parse(error.message)
    if (res.message) message = res.message
  } catch {
    if (error.status === 413) {
      message = '图片文件过大，请压缩后重试'
    }
  }
  ElMessage.error(message)
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      // 自动计算总库存
      const submitData = { ...form, stock: totalStock.value }
      if (form.id) {
        await updateDress(form.id, submitData)
        ElMessage.success('更新成功')
      } else {
        await createDress(submitData)
        ElMessage.success('创建成功')
      }
      dialogVisible.value = false
      fetchData()
    } catch (error) {
      console.error('操作失败:', error)
    } finally {
      submitLoading.value = false
    }
  })
}

const handleStatusChange = async (row) => {
  try {
    await updateDressStatus(row.id, row.status)
    ElMessage.success('状态更新成功')
  } catch (error) {
    row.status = row.status === 1 ? 0 : 1
    console.error('状态更新失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await deleteDress(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

onMounted(() => {
  fetchCategories()
  fetchData()
})
</script>

<style lang="scss" scoped>
.dress-page {
  .dress-image {
    width: 60px;
    height: 60px;
    border-radius: 8px;
  }
  
  .image-error {
    width: 60px;
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #f5f5f5;
    border-radius: 8px;
    color: #ccc;
    font-size: 24px;
  }
  
  .text-secondary {
    font-size: 12px;
    color: #6B7280;
  }
  
  .price-text {
    font-weight: 600;
    color: #EF4444;
    
    &.rental {
      color: #F59E0B;
    }
  }
  
  .rating {
    color: #F59E0B;
    font-weight: 600;
  }
  
  .sizes-input {
    width: 100%;
    
    .sizes-header {
      display: flex;
      gap: 8px;
      margin-bottom: 8px;
      font-size: 12px;
      color: #6B7280;
      
      .header-size {
        width: 100px;
      }
      .header-stock {
        width: 120px;
      }
      .header-action {
        width: 32px;
        text-align: center;
      }
    }
    
    .size-item {
      display: flex;
      gap: 8px;
      margin-bottom: 8px;
      align-items: center;
      
      .size-input {
        width: 100px;
      }
      
      .stock-input {
        width: 120px;
      }
    }
    
    .sizes-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 12px;
      padding-top: 12px;
      border-top: 1px dashed #E5E7EB;
      
      .total-stock {
        font-size: 14px;
        color: #6B7280;
        
        strong {
          color: #3B82F6;
          font-size: 16px;
        }
      }
    }
  }
  
  .upload-wrapper {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
  }

  .image-uploader {
    :deep(.el-upload) {
      border: 2px dashed #E5E7EB;
      border-radius: 8px;
      cursor: pointer;
      overflow: hidden;
      transition: border-color 0.3s;
      
      &:hover {
        border-color: #3B82F6;
      }
    }
    
    .upload-icon {
      font-size: 28px;
      color: #8c939d;
      width: 120px;
      height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;
    }
    
    .uploaded-image {
      width: 120px;
      height: 120px;
      object-fit: cover;
    }
  }
  
  .upload-tip {
    font-size: 12px;
    color: #9CA3AF;
    margin-top: 8px;
  }
}
</style>
