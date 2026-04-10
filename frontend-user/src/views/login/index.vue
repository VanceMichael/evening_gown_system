<template>
  <div class="login-page">
    <div class="login-box">
      <h2>欢迎回来</h2>
      <p class="subtitle">登录您的账户</p>
      
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="handleLogin">
        <el-form-item prop="username">
          <el-input v-model="form.username" placeholder="用户名" size="large" :prefix-icon="User" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" :prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" size="large" :loading="loading" class="submit-btn" @click="handleLogin">
            登 录
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="footer-text">
        还没有账户？<router-link to="/register">立即注册</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { User, Lock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'
import CryptoJS from 'crypto-js'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const cartStore = useCartStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({ username: '', password: '' })
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const encryptPassword = (password) => {
  return CryptoJS.SHA256(password).toString()
}

const handleLogin = async () => {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    loading.value = true
    try {
      const loginData = {
        username: form.username,
        password: encryptPassword(form.password)
      }
      await userStore.login(loginData)
      await cartStore.fetchCart()
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/'
      router.push(redirect)
    } catch (e) {} finally {
      loading.value = false
    }
  })
}
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1e40af 0%, #3B82F6 50%, #60A5FA 100%);
}

.login-box {
  width: 400px;
  padding: 40px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.2);
  
  h2 {
    text-align: center;
    font-size: 24px;
    color: #1F2937;
    margin: 0 0 8px;
  }
  
  .subtitle {
    text-align: center;
    color: #6B7280;
    margin: 0 0 32px;
  }
  
  .submit-btn {
    width: 100%;
    height: 44px;
    font-size: 16px;
    font-weight: 500;
    background: linear-gradient(135deg, #3B82F6, #2563EB) !important;
    border: none !important;
    color: #fff !important;
    letter-spacing: 4px;
  }
  
  .footer-text {
    text-align: center;
    margin-top: 24px;
    color: #6B7280;
    
    a {
      color: #3B82F6;
      text-decoration: none;
      font-weight: 500;
    }
  }
  
}
</style>
