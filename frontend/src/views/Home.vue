<template>
  <div class="home">
    <el-card shadow="hover" class="welcome-card">
      <template #header>
        <div class="card-header">
          <span>欢迎使用海洋水质监测数据系统</span>
        </div>
      </template>
      <div class="welcome-content">
        <p>本系统提供海洋水质监测数据的查询、可视化和下载功能，支持多维度数据分析和地理空间可视化。</p>
        <p>系统特点：</p>
        <ul>
          <li>多维度数据查询，支持按海区、省份、城市、点位编码等条件查询</li>
          <li>数据可视化，包括水质类别分布、参数平均值和趋势变化</li>
          <li>批量数据下载，支持Excel、CSV、JSON格式</li>
          <li>用户权限管理，区分普通用户和管理员</li>
        </ul>
      </div>
    </el-card>

    <div class="stats-container">
      <el-card shadow="hover" class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalData }}</div>
          <div class="stat-label">监测数据总量</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalStations }}</div>
          <div class="stat-label">监测点位数量</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalProvinces }}</div>
          <div class="stat-label">覆盖省份数量</div>
        </div>
      </el-card>
      <el-card shadow="hover" class="stat-card">
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalCities }}</div>
          <div class="stat-label">覆盖城市数量</div>
        </div>
      </el-card>
    </div>

    <div class="quick-access">
      <el-card shadow="hover" class="access-card">
        <template #header>
          <div class="card-header">
            <span>快速访问</span>
          </div>
        </template>
        <div class="access-buttons">
          <el-button type="primary" @click="navigateTo('/data-query')">
            <el-icon><Search /></el-icon>
            <span>数据查询</span>
          </el-button>
          <el-button type="success" @click="navigateTo('/visualization')">
            <el-icon><PieChart /></el-icon>
            <span>数据可视化</span>
          </el-button>
          <el-button type="warning" @click="navigateTo('/download')">
            <el-icon><Download /></el-icon>
            <span>数据下载</span>
          </el-button>
          <el-button type="info" @click="navigateTo('/admin/users')" v-if="isAdmin">
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </el-button>
        </div>
      </el-card>
    </div>

    <div class="data-info">
      <el-card shadow="hover" class="info-card">
        <template #header>
          <div class="card-header">
            <span>数据说明</span>
          </div>
        </template>
        <div class="info-content">
          <h4>数据覆盖范围</h4>
          <p>覆盖我国渤海、黄海、东海、南海近岸海域</p>
          <h4>指标计量单位</h4>
          <ul>
            <li>溶解氧：mg/L</li>
            <li>化学需氧量：mg/L</li>
            <li>无机氮：mg/L</li>
            <li>活性磷酸盐：mg/L</li>
            <li>石油类：mg/L</li>
            <li>pH值：无单位</li>
          </ul>
          <h4>数据更新周期</h4>
          <p>每日凌晨更新前一日监测数据</p>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Search, PieChart, Download, Setting } from '@element-plus/icons-vue'
import axios from 'axios'

export default {
  name: 'Home',
  components: {
    Search,
    PieChart,
    Download,
    Setting
  },
  setup() {
    const router = useRouter()
    const stats = ref({
      totalData: 0,
      totalStations: 0,
      totalProvinces: 0,
      totalCities: 0
    })

    const isAdmin = computed(() => {
      const userStr = localStorage.getItem('user')
      if (userStr) {
        const user = JSON.parse(userStr)
        return user.role === 'ADMIN'
      }
      return false
    })

    const navigateTo = (path) => {
      router.push(path)
    }

    const fetchStats = async () => {
      try {
        // 这里应该调用后端API获取统计数据
        // 暂时使用模拟数据
        stats.value = {
          totalData: 31649,
          totalStations: 1200,
          totalProvinces: 11,
          totalCities: 52
        }
      } catch (error) {
        console.error('获取统计数据失败', error)
      }
    }

    onMounted(() => {
      fetchStats()
    })

    return {
      stats,
      isAdmin,
      navigateTo
    }
  }
}
</script>

<style scoped>
.home {
  padding: 20px;
}

.welcome-card {
  margin-bottom: 20px;
}

.stats-container {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  text-align: center;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #1e3c72;
  margin-bottom: 10px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.quick-access {
  margin-bottom: 20px;
}

.access-buttons {
  display: flex;
  gap: 10px;
  flex-wrap: wrap;
}

.data-info {
  margin-bottom: 20px;
}

.info-content h4 {
  margin-top: 15px;
  margin-bottom: 10px;
  color: #1e3c72;
}

.info-content ul {
  margin-left: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>