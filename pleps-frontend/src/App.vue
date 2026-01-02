<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { useSettingsStore } from '@/stores/settings'
import { ElMessageBox } from 'element-plus'
import ProfileDialog from '@/components/common/ProfileDialog.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const settingsStore = useSettingsStore()

// 个人资料弹窗
const profileDialogVisible = ref(false)

// 判断是否显示侧边栏（登录页不显示）
const showLayout = computed(() => route.path !== '/login')

// 侧边栏折叠状态
const isCollapsed = ref(false)
const sidebarWidth = computed(() => isCollapsed.value ? '64px' : '220px')

// 移动端检测
const isMobile = ref(false)
const checkMobile = () => {
  isMobile.value = window.innerWidth < 768
  if (isMobile.value) {
    isCollapsed.value = true
  }
}

onMounted(async () => {
  checkMobile()
  window.addEventListener('resize', checkMobile)
  
  // 初始化设置（包括暗黑模式）
  if (userStore.token && !settingsStore.initialized) {
    try {
      await settingsStore.fetchSettings()
    } catch (e) {
      // 获取设置失败时使用默认值
      console.warn('Failed to fetch settings:', e)
    }
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', checkMobile)
})

// 切换侧边栏
const toggleSidebar = () => {
  isCollapsed.value = !isCollapsed.value
}

// 导航菜单
const menuItems = [
  { path: '/', icon: 'DataBoard', title: '仪表盘' },
  { path: '/course', icon: 'Reading', title: '课程管理' },
  { path: '/task', icon: 'Tickets', title: '任务管理' },
  { path: '/pomodoro', icon: 'Clock', title: '番茄钟' },
  { path: '/review', icon: 'EditPen', title: '每日复盘' },
  { path: '/statistics', icon: 'TrendCharts', title: '数据统计' },
  { path: '/settings', icon: 'Setting', title: '个人设置' }
]

// 当前页面标题
const currentTitle = computed(() => {
  const item = menuItems.find(m => m.path === route.path)
  return item ? item.title : ''
})

// 用户名显示
const displayName = computed(() => {
  return userStore.user?.username || userStore.user?.email || '用户'
})

// 打开个人资料弹窗
const openProfileDialog = () => {
  profileDialogVisible.value = true
}

// 处理下拉菜单命令
const handleCommand = (command) => {
  if (command === 'profile') {
    openProfileDialog()
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<template>
  <div class="app-container">
    <!-- 登录页直接显示 -->
    <router-view v-if="!showLayout" />
    
    <!-- 其他页面显示布局 -->
    <el-container v-else class="main-layout">
      <!-- 侧边栏 -->
      <el-aside :width="sidebarWidth" class="sidebar" :class="{ collapsed: isCollapsed }">
        <div class="logo">
          <h2 v-if="!isCollapsed">学思录</h2>
          <span v-else class="logo-mini">学</span>
        </div>
        
        <el-menu
          :default-active="route.path"
          :collapse="isCollapsed"
          router
          class="sidebar-menu"
        >
          <el-menu-item
            v-for="item in menuItems"
            :key="item.path"
            :index="item.path"
          >
            <el-icon><component :is="item.icon" /></el-icon>
            <template #title>{{ item.title }}</template>
          </el-menu-item>
        </el-menu>
      </el-aside>
      
      <!-- 右侧容器 -->
      <el-container class="right-container">
        <!-- 顶部栏 -->
        <el-header class="header">
          <div class="header-left">
            <el-button 
              :icon="isCollapsed ? 'Expand' : 'Fold'" 
              text 
              @click="toggleSidebar"
              class="collapse-btn"
            />
            <span class="page-title">{{ currentTitle }}</span>
          </div>
          
          <div class="header-right">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="user-info">
                <el-avatar :size="32" class="user-avatar">
                  {{ displayName.charAt(0).toUpperCase() }}
                </el-avatar>
                <span class="user-name" v-if="!isMobile">{{ displayName }}</span>
                <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    个人资料
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </el-header>
        
        <!-- 主内容区 -->
        <el-main class="main-content">
          <router-view />
        </el-main>
      </el-container>
    </el-container>
    
    <!-- 个人资料弹窗 -->
    <ProfileDialog v-model:visible="profileDialogVisible" />
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.app-container {
  height: 100vh;
}

.main-layout {
  height: 100%;
}

// 侧边栏
.sidebar {
  background: var(--paper-cream);
  border-right: 1px solid var(--border-color);
  transition: width 0.3s ease;
  overflow: hidden;
  
  &.collapsed {
    .logo {
      padding: 0;
    }
  }
  
  .logo {
    height: 60px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-bottom: 1px solid var(--border-color);
    
    h2 {
      font-family: $font-title;
      font-size: 20px;
      color: var(--ink-black);
      white-space: nowrap;
    }
    
    .logo-mini {
      font-family: $font-title;
      font-size: 24px;
      color: var(--ink-black);
      font-weight: 600;
    }
  }
  
  .sidebar-menu {
    border-right: none;
    background: transparent;
    
    &:not(.el-menu--collapse) {
      .el-menu-item {
        margin: 4px 8px;
        border-radius: $border-radius-small;
      }
    }
    
    .el-menu-item {
      &.is-active {
        background: rgba(74, 111, 165, 0.1);
        color: var(--indigo);
      }
      
      &:hover {
        background: var(--paper-warm);
      }
    }
  }
}

// 右侧容器
.right-container {
  flex-direction: column;
  height: 100%;
  overflow: hidden;
}

// 顶部栏
.header {
  height: 60px;
  background: var(--paper-cream);
  border-bottom: 1px solid var(--border-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  
  .header-left {
    display: flex;
    align-items: center;
    gap: 12px;
    
    .collapse-btn {
      font-size: 18px;
      color: var(--ink-gray);
      
      &:hover {
        color: var(--indigo);
      }
    }
    
    .page-title {
      font-size: $font-size-subtitle;
      font-weight: 500;
      color: var(--ink-black);
    }
  }
  
  .header-right {
    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      cursor: pointer;
      padding: 4px 8px;
      border-radius: $border-radius-small;
      transition: background 0.2s;
      
      &:hover {
        background: var(--paper-warm);
      }
      
      .user-avatar {
        background: var(--indigo);
        color: white;
        font-size: 14px;
      }
      
      .user-name {
        color: var(--ink-gray);
        font-size: $font-size-body;
        max-width: 100px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }
      
      .dropdown-icon {
        color: var(--ink-light);
        font-size: 12px;
      }
    }
  }
}

// 主内容区
.main-content {
  background: var(--paper-white);
  padding: 0 !important;
  overflow-y: auto;
  flex: 1;
  
  .page-container {
    padding: 20px;
    min-height: 100%;
  }
}

// 响应式
@media (max-width: 768px) {
  .header {
    padding: 0 12px;
    
    .page-title {
      font-size: $font-size-body;
    }
  }
}
</style>
