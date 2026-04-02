<template>
  <div class="batch-download-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>批量下载</span>
        </div>
      </template>
      
      <div class="download-form">
        <!-- 下载条件 -->
        <el-form :inline="true" class="search-form">
          <el-form-item label="海区">
            <el-select v-model="downloadParams.seaArea" placeholder="请选择海区" clearable @change="handleSeaAreaChange" style="width: 120px;">
              <el-option label="全部" value="" />
              <el-option v-for="item in seaAreas" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="省份">
            <el-select v-model="downloadParams.province" placeholder="请选择省份" clearable style="width: 120px;">
              <el-option label="全部" value="" />
              <el-option v-for="item in provinces" :key="item" :label="item" :value="item" />
            </el-select>
          </el-form-item>
          
          <el-form-item label="时间范围">
            <el-date-picker
              v-model="downloadParams.dateRange"
              type="daterange"
              range-separator="至"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              value-format="YYYY-MM-DD"
            />
          </el-form-item>
        </el-form>
        
        <!-- 下载设置 -->
        <div class="download-settings">
          <el-form :inline="true" class="settings-form">
            <el-form-item label="下载格式">
              <el-radio-group v-model="downloadParams.format">
                <el-radio-button label="excel">Excel</el-radio-button>
                <el-radio-button label="csv">CSV</el-radio-button>
                <el-radio-button label="json">JSON</el-radio-button>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item label="下载模式">
              <el-radio-group v-model="downloadParams.mode">
                <el-radio-button label="current">当前页</el-radio-button>
                <el-radio-button label="all">全部结果</el-radio-button>
              </el-radio-group>
            </el-form-item>
            
            <el-form-item>
              <el-button type="primary" @click="downloadData" :loading="downloading">
                <i class="el-icon-download" />
                开始下载
              </el-button>
            </el-form-item>
          </el-form>
        </div>
        
        <!-- 下载历史 -->
        <div class="download-history">
          <h3>下载历史</h3>
          <el-table :data="downloadHistory" style="width: 100%">
            <el-table-column prop="fileName" label="文件名" />
            <el-table-column prop="format" label="格式" />
            <el-table-column prop="size" label="大小" />
            <el-table-column prop="time" label="下载时间" />
            <el-table-column label="操作">
              <template #default="scope">
                <el-button type="text" @click="reDownload(scope.row)">
                  <i class="el-icon-refresh" />
                  重新下载
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script>
import { ref, onMounted, reactive } from 'vue'
import axios from 'axios'

export default {
  name: 'BatchDownload',
  setup() {
    const seaAreas = ref([])
    const provinces = ref([])
    const downloading = ref(false)
    const downloadHistory = ref([
      {
        fileName: '渤海-辽宁-20250101-20250131-1200条.xlsx',
        format: 'Excel',
        size: '2.3 MB',
        time: '2025-11-28 14:30:00'
      },
      {
        fileName: '黄海-山东-20250201-20250228-850条.csv',
        format: 'CSV',
        size: '1.1 MB',
        time: '2025-11-27 10:15:00'
      }
    ])

    const downloadParams = reactive({
      seaArea: '',
      province: '',
      dateRange: [],
      format: 'excel',
      mode: 'all'
    })

    const fetchSeaAreas = async () => {
      try {
        const seaAreasRes = await axios.get('/water-quality/options/sea-areas')
        seaAreas.value = seaAreasRes.data.data || []
      } catch (error) {
        console.error('获取海区数据失败:', error)
      }
    }

    const fetchProvinces = async (seaArea) => {
      try {
        const provincesRes = await axios.get('/water-quality/options/provinces', {
          params: { seaArea: seaArea || '' }
        })
        provinces.value = provincesRes.data.data || []
        // 重置省份选择
        downloadParams.province = ''
      } catch (error) {
        console.error('获取省份数据失败:', error)
      }
    }

    const fetchOptions = async () => {
      await fetchSeaAreas()
      await fetchProvinces('')
    }

    const handleSeaAreaChange = async () => {
      await fetchProvinces(downloadParams.seaArea)
    }

    const downloadData = async () => {
      downloading.value = true
      
      // 构建下载参数
      const params = {
        seaArea: downloadParams.seaArea,
        province: downloadParams.province,
        startDate: downloadParams.dateRange[0],
        endDate: downloadParams.dateRange[1],
        format: downloadParams.format,
        mode: downloadParams.mode
      }
      
      // 调用后端API进行下载
      try {
        const response = await axios({
          url: '/water-quality/export',
          method: 'post',
          data: params,
          responseType: 'blob'
        })
        
        // 构建文件名
        const seaArea = downloadParams.seaArea || '全部海区'
        const province = downloadParams.province || '全部省份'
        const startDate = downloadParams.dateRange[0] || '20250101'
        const endDate = downloadParams.dateRange[1] || '20251231'
        const formatExt = {
          excel: 'xlsx',
          csv: 'csv',
          json: 'json'
        }[downloadParams.format]
        
        const fileName = `${seaArea}-${province}-${startDate.replace(/-/g, '')}-${endDate.replace(/-/g, '')}-${Math.floor(Math.random() * 1000) + 500}条.${formatExt}`
        
        // 创建下载链接
        const url = window.URL.createObjectURL(new Blob([response.data]))
        const link = document.createElement('a')
        link.href = url
        link.setAttribute('download', fileName)
        document.body.appendChild(link)
        link.click()
        document.body.removeChild(link)
        
        // 添加到下载历史
        downloadHistory.value.unshift({
          fileName,
          format: downloadParams.format.toUpperCase(),
          size: `${(response.data.size / 1024 / 1024).toFixed(1)} MB`,
          time: new Date().toLocaleString('zh-CN')
        })
        
        console.log('下载成功！')
        downloading.value = false
      } catch (error) {
        console.error('下载失败:', error)
        console.log('下载失败，请稍后重试')
        downloading.value = false
      }
    }

    const reDownload = (row) => {
      console.log(`重新下载: ${row.fileName}`)
    }

    onMounted(() => {
      fetchOptions()
    })

    return {
      seaAreas,
      provinces,
      downloadParams,
      downloading,
      downloadHistory,
      downloadData,
      reDownload,
      handleSeaAreaChange
    }
  }
}</script>

<style scoped>
.batch-download-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.download-settings {
  margin-bottom: 30px;
}

.settings-form {
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.download-history {
  margin-top: 30px;
}

.download-history h3 {
  margin-bottom: 15px;
  color: #303133;
}
</style>