<template>
  <div class="app">
    <template v-if="!isLoginOrRegister">
      <el-container>
        <el-header height="60px" class="header">
          <div class="header-left">
            <el-button type="text" @click="toggleSidebar" class="sidebar-toggle">
              <el-icon><Menu /></el-icon>
            </el-button>
            <div class="logo">海洋水质监测数据系统</div>
          </div>
          <div class="user-info">
            <span>{{ username }}</span>
            <el-button type="text" @click="logout">退出登录</el-button>
          </div>
        </el-header>
        <el-container>
          <el-aside :width="sidebarWidth" class="aside" :class="{ 'aside-collapsed': !sidebarOpen }">
            <el-menu
              :default-active="activeMenu"
              class="el-menu-vertical-demo"
              @select="handleMenuSelect"
              :collapse="!sidebarOpen"
              :collapse-transition="false"
            >
              <el-menu-item index="/home">
                <el-icon><HomeFilled /></el-icon>
                <template #title>
                  <span>系统主页</span>
                </template>
              </el-menu-item>
              <el-menu-item index="/data-query">
                <el-icon><Search /></el-icon>
                <template #title>
                  <span>数据查询</span>
                </template>
              </el-menu-item>
              <el-menu-item index="/visualization">
                <el-icon><PieChart /></el-icon>
                <template #title>
                  <span>数据可视化</span>
                </template>
              </el-menu-item>
              <el-menu-item index="/batch-download">
                <el-icon><Download /></el-icon>
                <template #title>
                  <span>批量下载</span>
                </template>
              </el-menu-item>
              <el-menu-item index="/system-management" v-if="isAdmin">
                <el-icon><Setting /></el-icon>
                <template #title>
                  <span>系统管理</span>
                </template>
              </el-menu-item>
            </el-menu>
          </el-aside>
          <el-main class="main">
            <router-view />
          </el-main>
        </el-container>
      </el-container>
    </template>
    <template v-else>
      <router-view />
    </template>
  </div>
</template>

<script>
import { HomeFilled, Search, PieChart, Download, Setting, Menu } from '@element-plus/icons-vue'
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'

export default {
  name: 'App',
  components: {
    HomeFilled,
    Search,
    PieChart,
    Download,
    Setting,
    Menu
  },
  setup() {
    const router = useRouter()
    const activeMenu = ref('/home')
    const username = ref('')
    const role = ref('')
    const sidebarOpen = ref(true)
    const sidebarWidth = ref('200px')

    const isLoggedIn = computed(() => {
      return localStorage.getItem('token') !== null
    })

    const isAdmin = computed(() => {
      return role.value === 'ADMIN'
    })

    const isLoginOrRegister = computed(() => {
      const currentPath = router.currentRoute.value.path
      return currentPath === '/login' || currentPath === '/register'
    })

    const handleMenuSelect = (key) => {
      router.push(key)
      activeMenu.value = key
    }

    const logout = () => {
      localStorage.removeItem('token')
      localStorage.removeItem('user')
      router.push('/login')
    }

    const toggleSidebar = () => {
      sidebarOpen.value = !sidebarOpen.value
      sidebarWidth.value = sidebarOpen.value ? '200px' : '64px'
    }

    const handleResize = () => {
      if (window.innerWidth < 768) {
        sidebarOpen.value = false
        sidebarWidth.value = '64px'
      } else if (window.innerWidth >= 768 && window.innerWidth < 1024) {
        sidebarOpen.value = true
        sidebarWidth.value = '180px'
      } else {
        sidebarOpen.value = true
        sidebarWidth.value = '200px'
      }
    }

    onMounted(() => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const user = JSON.parse(userStr)
        username.value = user.username
        role.value = user.role
      }
      
      // 初始检查屏幕尺寸
      handleResize()
      // 添加窗口 resize 事件监听
      window.addEventListener('resize', handleResize)
    })

    onUnmounted(() => {
      // 移除窗口 resize 事件监听
      window.removeEventListener('resize', handleResize)
    })

    return {
      activeMenu,
      username,
      isLoggedIn,
      isAdmin,
      isLoginOrRegister,
      handleMenuSelect,
      logout,
      toggleSidebar,
      sidebarOpen,
      sidebarWidth
    }
  }
}
</script>

<style scoped>
.app {
  height: 100vh;
  overflow: hidden;
}

.header {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
}

.sidebar-toggle {
  color: white;
  font-size: 18px;
}

.logo {
  font-size: 20px;
  font-weight: bold;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.aside {
  background: #f5f7fa;
  border-right: 1px solid #e4e7ed;
  transition: width 0.3s ease;
}

.aside-collapsed {
  width: 64px !important;
}

.main {
  background: #ffffff;
  overflow-y: auto;
}

/* 响应式设计 */
@media screen and (max-width: 768px) {
  .logo {
    font-size: 16px;
  }
  
  .header {
    padding: 0 10px;
  }
  
  .user-info span {
    display: none;
  }
}

@media screen and (min-width: 768px) and (max-width: 1024px) {
  .logo {
    font-size: 18px;
  }
  
  .aside {
    width: 180px !important;
  }
}
</style>