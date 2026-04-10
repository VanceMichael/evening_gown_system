<template>
  <div class="profile-page container">
    <h1 class="page-title">个人中心</h1>
    
    <div class="profile-layout">
      <!-- 侧边导航 -->
      <aside class="profile-sidebar card">
        <div class="user-card">
          <el-avatar :size="64" :src="userStore.userInfo.avatar">
            {{ userStore.nickname?.charAt(0) }}
          </el-avatar>
          <div class="user-name">{{ userStore.nickname }}</div>
          <div class="user-id">ID: {{ userStore.userInfo.id }}</div>
        </div>
        
        <el-menu :default-active="activeMenu" @select="activeMenu = $event">
          <el-menu-item index="profile">
            <el-icon><User /></el-icon>
            <span>个人资料</span>
          </el-menu-item>
          <el-menu-item index="password">
            <el-icon><Lock /></el-icon>
            <span>修改密码</span>
          </el-menu-item>
        </el-menu>
      </aside>
      
      <!-- 内容区 -->
      <main class="profile-main card">
        <!-- 个人资料 -->
        <template v-if="activeMenu === 'profile'">
          <h3>个人资料</h3>
          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="100px">
            <el-form-item label="头像">
              <div class="avatar-wrapper">
                <el-upload
                  class="avatar-uploader"
                  action="/api/file/upload"
                  :headers="uploadHeaders"
                  :show-file-list="false"
                  :on-success="handleAvatarSuccess"
                  :on-error="handleAvatarError"
                  :before-upload="beforeAvatarUpload"
                  accept=".jpg,.jpeg,.png,.gif,.webp"
                >
                  <el-avatar :size="80" :src="profileForm.avatar">{{ profileForm.nickname?.charAt(0) }}</el-avatar>
                  <div class="upload-tip">点击更换</div>
                </el-upload>
                <div class="upload-hint">支持 jpg、png、gif 格式，不超过 10MB</div>
              </div>
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" placeholder="请输入昵称" />
            </el-form-item>
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>
            <el-form-item label="邮箱" prop="email">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="profileForm.gender">
                <el-radio :value="0">保密</el-radio>
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="生日">
              <el-date-picker v-model="profileForm.birthday" type="date" placeholder="选择日期" />
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="profileForm.address" placeholder="请输入地址" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="profileLoading" @click="handleSaveProfile">保存</el-button>
            </el-form-item>
          </el-form>
        </template>
        
        <!-- 修改密码 -->
        <template v-if="activeMenu === 'password'">
          <h3>修改密码</h3>
          <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="100px" style="max-width: 400px">
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请确认新密码" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleSavePassword">保存</el-button>
            </el-form-item>
          </el-form>
        </template>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { updateProfile, updatePassword } from '@/api'
import CryptoJS from 'crypto-js'

const userStore = useUserStore()

const activeMenu = ref('profile')
const profileFormRef = ref()
const passwordFormRef = ref()
const profileLoading = ref(false)
const passwordLoading = ref(false)

const uploadHeaders = computed(() => ({
  Authorization: `Bearer ${userStore.token}`
}))

const profileForm = reactive({
  nickname: '',
  phone: '',
  email: '',
  avatar: '',
  gender: 0,
  birthday: null,
  address: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePhone = (rule, value, callback) => {
  if (!value) {
    callback()
    return
  }
  const phoneReg = /^1[3-9]\d{9}$/
  if (!phoneReg.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const validateEmail = (rule, value, callback) => {
  if (!value) {
    callback()
    return
  }
  const emailReg = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  if (!emailReg.test(value)) {
    callback(new Error('请输入正确的邮箱'))
  } else {
    callback()
  }
}

const profileRules = {
  nickname: [{ required: true, message: '请输入昵称', trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }]
}

const validateConfirm = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirm, trigger: 'blur' }
  ]
}

const initProfileForm = () => {
  const user = userStore.userInfo
  Object.assign(profileForm, {
    nickname: user.nickname || '',
    phone: user.phone || '',
    email: user.email || '',
    avatar: user.avatar || '',
    gender: user.gender || 0,
    birthday: user.birthday || null,
    address: user.address || ''
  })
}

const beforeAvatarUpload = (file) => {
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

const handleAvatarSuccess = (res) => {
  if (res.code === 200) {
    profileForm.avatar = res.data
    ElMessage.success('头像上传成功')
  } else {
    ElMessage.error(res.message || '上传失败')
  }
}

const handleAvatarError = (error) => {
  let message = '头像上传失败，请重试'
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

const handleSaveProfile = async () => {
  await profileFormRef.value.validate(async (valid) => {
    if (!valid) return
    profileLoading.value = true
    try {
      await updateProfile(profileForm)
      await userStore.fetchUserInfo()
      ElMessage.success('保存成功')
    } catch (e) {} finally {
      profileLoading.value = false
    }
  })
}

const handleSavePassword = async () => {
  await passwordFormRef.value.validate(async (valid) => {
    if (!valid) return
    passwordLoading.value = true
    try {
      await updatePassword({
        oldPassword: CryptoJS.SHA256(passwordForm.oldPassword).toString(),
        newPassword: CryptoJS.SHA256(passwordForm.newPassword).toString()
      })
      ElMessage.success('密码修改成功')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    } catch (e) {} finally {
      passwordLoading.value = false
    }
  })
}

onMounted(() => {
  initProfileForm()
})
</script>

<style lang="scss" scoped>
.profile-page {
  .profile-layout {
    display: flex;
    gap: 24px;
  }
  
  .profile-sidebar {
    width: 240px;
    flex-shrink: 0;
    padding: 24px;
    
    .user-card {
      text-align: center;
      padding-bottom: 20px;
      margin-bottom: 20px;
      border-bottom: 1px solid #E5E7EB;
      
      .user-name {
        font-size: 18px;
        font-weight: 600;
        margin-top: 12px;
      }
      
      .user-id {
        font-size: 12px;
        color: #9CA3AF;
        margin-top: 4px;
      }
    }
    
    .el-menu {
      border-right: none;
      
      .el-menu-item {
        border-radius: 8px;
        margin-bottom: 4px;
        
        &.is-active {
          background: #EDE9FE;
          color: #3B82F6;
        }
      }
    }
  }
  
  .profile-main {
    flex: 1;
    padding: 24px;
    
    h3 {
      font-size: 18px;
      font-weight: 600;
      margin: 0 0 24px;
      padding-bottom: 16px;
      border-bottom: 1px solid #E5E7EB;
    }
    
    .avatar-wrapper {
      display: flex;
      flex-direction: column;
      align-items: flex-start;
      gap: 8px;
    }
    
    .avatar-uploader {
      cursor: pointer;
      position: relative;
      display: inline-block;
      flex-shrink: 0;
      
      .upload-tip {
        position: absolute;
        bottom: 0;
        left: 0;
        right: 0;
        background: rgba(0, 0, 0, 0.5);
        color: #fff;
        font-size: 12px;
        text-align: center;
        padding: 4px;
        border-radius: 0 0 50% 50%;
        opacity: 0;
        transition: opacity 0.3s;
      }
      
      &:hover .upload-tip {
        opacity: 1;
      }
    }
    
    .upload-hint {
      font-size: 12px;
      color: #9CA3AF;
    }
  }
}
</style>
