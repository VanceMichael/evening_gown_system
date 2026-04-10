<template>
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout-aside">
      <div class="logo">
        <el-icon><Ticket /></el-icon>
        <span v-show="!isCollapse">礼服订购管理</span>
      </div>
      
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="aside-menu"
      >
        <template v-for="item in visibleMenus" :key="item.path">
          <el-menu-item :index="item.path">
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>
    
    <!-- 主区域 -->
    <el-container class="layout-main">
      <!-- 顶栏 -->
      <el-header class="layout-header">
        <div class="header-left">
          <el-icon class="collapse-btn" @click="toggleCollapse">
            <Expand v-if="isCollapse" />
            <Fold v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">{{ route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="userStore.userInfo.avatar">
                {{ userStore.nickname?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userStore.nickname }}</span>
              <el-icon><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <!-- 内容区 -->
      <el-main class="layout-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)

const allMenus = computed(() => {
  const layoutRoute = router.options.routes.find(r => r.path === '/')
  if (!layoutRoute?.children) return []
  return layoutRoute.children
    .filter(child => child.meta?.title && child.meta?.icon)
    .map(child => ({
      path: `/${child.path}`,
      title: child.meta.title,
      icon: child.meta.icon,
      requiredRole: child.meta.requiredRole ?? 0
    }))
})

const visibleMenus = computed(() => {
  return allMenus.value.filter(item => userStore.role >= item.requiredRole)
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 响应式自动收起菜单
const handleResize = () => {
  if (window.innerWidth < 768) {
    isCollapse.value = true
  }
}

onMounted(() => {
  handleResize()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})

const handleCommand = async (command) => {
  if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await userStore.logout()
    router.push('/login')
  }
}
</script>

<style lang="scss" scoped>
.layout-container {
  height: 100vh;
}

.layout-aside {
  background: linear-gradient(180deg, #1F2937 0%, #111827 100%);
  transition: width 0.3s;
  overflow: hidden;
  flex-shrink: 0;
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 10px;
    color: #fff;
    font-size: 18px;
    font-weight: 600;
    border-bottom: 1px solid rgba(255, 255, 255, 0.1);
    white-space: nowrap;
    overflow: hidden;
    
    .el-icon {
      font-size: 24px;
      color: #3B82F6;
      flex-shrink: 0;
    }
  }
  
  .aside-menu {
    border-right: none;
    background: transparent;
    width: 100% !important;
    
    :deep(.el-menu-item) {
      color: #9CA3AF;
      
      &:hover {
        background: rgba(139, 92, 246, 0.1);
        color: #fff;
      }
      
      &.is-active {
        background: linear-gradient(90deg, #3B82F6, #2563EB);
        color: #fff;
      }
    }
    
    // 菜单收起时图标居中
    &.el-menu--collapse {
      width: 100% !important;
      
      :deep(.el-menu-item) {
        padding: 0 !important;
        display: flex;
        justify-content: center;
        
        .el-icon {
          margin: 0;
        }
      }
    }
  }
}

.layout-main {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.layout-header {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  flex-shrink: 0;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 16px;
    
    .collapse-btn {
      font-size: 20px;
      cursor: pointer;
      color: #6B7280;
      
      &:hover {
        color: #3B82F6;
      }
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      
      .username {
        color: #1F2937;
        font-weight: 500;
      }
      
      .el-icon {
        color: #6B7280;
      }
    }
  }
}

.layout-content {
  background: #F9FAFB;
  padding: 20px;
  overflow-y: auto;
  flex: 1;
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
  .layout-header {
    padding: 0 12px;
    
    .header-left {
      gap: 8px;
    }
    
    .header-right {
      .username {
        display: none;
      }
    }
  }
  
  .layout-content {
    padding: 12px;
  }
}
</style>
