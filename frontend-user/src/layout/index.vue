<template>
  <div class="layout">
    <!-- 顶部导航 -->
    <header class="header">
      <div class="container header-content">
        <div class="logo" @click="$router.push('/')">
          <el-icon><Ticket /></el-icon>
          <span>礼服订购</span>
        </div>
        
        <nav class="nav">
          <router-link to="/" class="nav-item" active-class="">首页</router-link>
          <router-link to="/category" class="nav-item">全部礼服</router-link>
        </nav>
        
        <div class="header-right">
          <router-link to="/cart" class="cart-btn">
            <el-badge :value="cartStore.totalCount" :hidden="!cartStore.totalCount">
              <el-icon :size="22"><ShoppingCart /></el-icon>
            </el-badge>
          </router-link>
          
          <template v-if="userStore.isLogin">
            <el-dropdown @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" :src="userStore.userInfo.avatar">
                  {{ userStore.nickname?.charAt(0) }}
                </el-avatar>
                <span>{{ userStore.nickname }}</span>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="order">
                    <el-icon><List /></el-icon>我的订单
                  </el-dropdown-item>
                  <el-dropdown-item command="appointment">
                    <el-icon><Calendar /></el-icon>我的预约
                  </el-dropdown-item>
                  <el-dropdown-item command="favorite">
                    <el-icon><Star /></el-icon>我的收藏
                  </el-dropdown-item>
                  <el-dropdown-item command="logout" divided>
                    <el-icon><SwitchButton /></el-icon>退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <router-link to="/login" class="login-btn">登录</router-link>
            <router-link to="/register" class="register-btn">注册</router-link>
          </template>
        </div>
      </div>
    </header>
    
    <!-- 主内容 -->
    <main class="main">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
    
    <!-- 页脚 -->
    <footer class="footer">
      <div class="container">
        <p>&copy; 2024 礼服订购系统. All rights reserved.</p>
      </div>
    </footer>
  </div>
</template>

<script setup>
import { onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import { useCartStore } from '@/stores/cart'

const router = useRouter()
const userStore = useUserStore()
const cartStore = useCartStore()

const handleCommand = async (command) => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', { type: 'warning' })
    await userStore.logout()
    router.push('/')
  } else {
    router.push(`/${command}`)
  }
}

onMounted(() => {
  if (userStore.isLogin) {
    cartStore.fetchCart()
  }
})
</script>

<style lang="scss" scoped>
.layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
  
  .header-content {
    height: 64px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 16px;
  }
  
  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 20px;
    font-weight: 600;
    color: #3B82F6;
    cursor: pointer;
    flex-shrink: 0;
    
    .el-icon {
      font-size: 28px;
    }
  }
  
  .nav {
    display: flex;
    gap: 32px;
    
    .nav-item {
      color: #6B7280;
      text-decoration: none;
      font-size: 15px;
      transition: color 0.3s;
      white-space: nowrap;
      
      &:hover, &.router-link-active, &.router-link-exact-active {
        color: #3B82F6;
      }
    }
  }
  
  .header-right {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-shrink: 0;
    
    .cart-btn {
      color: #6B7280;
      cursor: pointer;
      transition: color 0.3s;
      
      &:hover {
        color: #3B82F6;
      }
    }
    
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      
      span {
        color: #1F2937;
        font-weight: 500;
      }
    }
    
    .login-btn, .register-btn {
      padding: 8px 16px;
      border-radius: 6px;
      text-decoration: none;
      font-size: 14px;
      transition: all 0.3s;
    }
    
    .login-btn {
      color: #3B82F6;
      border: 1px solid #3B82F6;
      
      &:hover {
        background: #3B82F6;
        color: #fff;
      }
    }
    
    .register-btn {
      background: #3B82F6;
      color: #fff;
      
      &:hover {
        background: #2563EB;
      }
    }
  }
}

.main {
  flex: 1;
  padding: 24px 0;
}

.footer {
  background: #1F2937;
  color: #9CA3AF;
  padding: 24px 0;
  text-align: center;
  
  p {
    margin: 0;
    font-size: 14px;
  }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

// 响应式布局
@media screen and (max-width: 768px) {
  .header {
    .header-content {
      padding: 0 12px;
      gap: 12px;
    }
    
    .logo {
      span {
        display: none;
      }
    }
    
    .nav {
      gap: 12px;
      
      .nav-item {
        font-size: 14px;
      }
    }
    
    .header-right {
      gap: 8px;
      
      .user-info span {
        display: none;
      }
      
      .login-btn, .register-btn {
        padding: 6px 10px;
        font-size: 13px;
      }
    }
  }
  
  .main {
    padding: 16px 0;
  }
}

@media screen and (max-width: 576px) {
  .header {
    .header-content {
      height: 56px;
    }
    
    .nav {
      gap: 8px;
      
      .nav-item {
        font-size: 13px;
      }
    }
    
    .header-right {
      gap: 6px;
      
      .login-btn, .register-btn {
        padding: 4px 8px;
        font-size: 12px;
      }
    }
  }
  
  .main {
    padding: 12px 0;
  }
}
</style>
