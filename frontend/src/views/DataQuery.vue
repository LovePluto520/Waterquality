<template>
  <div class="data-query">
    <el-card shadow="hover" class="query-card">
      <template #header>
        <div class="card-header">
          <span>数据查询</span>
        </div>
      </template>
      <el-form :model="queryForm" label-width="120px" class="query-form">
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="海区">
              <el-select v-model="queryForm.seaArea" placeholder="请选择海区" clearable @change="handleSeaAreaChange" style="width: 120px;">
                <el-option label="全部" value=""></el-option>
                <el-option v-for="item in seaAreas" :key="item" :label="item" :value="item"></el-option>
              </el-select>
            </el-form-item>
            
            <el-form-item label="省份">
              <el-select v-model="queryForm.province" placeholder="请选择省份" clearable style="width: 120px;">
                <el-option label="全部" value=""></el-option>
                <el-option v-for="item in provinces" :key="item" :label="item" :value="item"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="年份">
              <el-date-picker v-model="queryForm.year" type="year" placeholder="选择年份" format="YYYY" value-format="YYYY" clearable />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item>
              <el-button type="primary" @click="queryData">查询</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <div class="result-card">
      <div class="card-header">
        <span>查询结果</span>
        <div class="header-right">
          <span class="result-count">共 {{ total }} 条记录</span>
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="pageNum"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50]"
              :total="total"
              layout="sizes, prev, pager, next, jumper"
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
            />
          </div>
        </div>
      </div>
      <div v-if="dataList.length > 0">
        <div class="table-container">
          <el-table :data="dataList" style="width: 100%" border>
            <el-table-column prop="seaArea" label="海区" width="120"></el-table-column>
            <el-table-column prop="province" label="省份" width="100"></el-table-column>
            <el-table-column prop="city" label="城市" width="100"></el-table-column>
            <el-table-column prop="stationCode" label="点位编码" width="150"></el-table-column>
            <el-table-column prop="longitude" label="实测经度" width="120"></el-table-column>
            <el-table-column prop="latitude" label="实测纬度" width="120"></el-table-column>
            <el-table-column prop="monitorTime" label="监测时间" width="180"></el-table-column>
            <el-table-column prop="ph" label="pH" width="80"></el-table-column>
            <el-table-column prop="dissolvedOxygen" label="溶解氧" width="100"></el-table-column>
            <el-table-column prop="chemicalOxygenDemand" label="化学需氧量" width="120"></el-table-column>
            <el-table-column prop="inorganicNitrogen" label="无机氮" width="100"></el-table-column>
            <el-table-column prop="activePhosphate" label="活性磷酸盐" width="120"></el-table-column>
            <el-table-column prop="petroleum" label="石油类" width="100"></el-table-column>
            <el-table-column prop="waterQualityCategory" label="水质类别" width="100"></el-table-column>
          </el-table>
        </div>
      </div>
      <div v-else>
        <p>暂无数据</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted, reactive } from 'vue'
import axios from 'axios'

export default {
  name: 'DataQuery',
  setup() {
    const seaAreas = ref([])
    const provinces = ref([])
    const dataList = ref([])
    const total = ref(0)
    const pageNum = ref(1)
    const pageSize = ref(50)

    const queryForm = reactive({
      seaArea: '',
      province: '',
      year: ''
    })

    const queryData = async () => {
      try {
        const params = {
          seaArea: queryForm.seaArea || '',
          province: queryForm.province || '',
          year: queryForm.year || '',
          pageNum: pageNum.value,
          pageSize: pageSize.value
        }
        const response = await axios.post('/water-quality/list', params)
        if (response.data.code === 200) {
          dataList.value = response.data.data.list
          total.value = response.data.data.total
        } else {
          console.error('查询数据失败:', response.data.message)
        }
      } catch (error) {
        console.error('查询数据失败:', error)
      }
    }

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
        queryForm.province = ''
      } catch (error) {
        console.error('获取省份数据失败:', error)
      }
    }

    const fetchOptions = async () => {
      await fetchSeaAreas()
      await fetchProvinces('')
    }

    const handleSeaAreaChange = async () => {
      await fetchProvinces(queryForm.seaArea)
      // 当海区变化时，重新查询数据
      pageNum.value = 1
      queryData()
    }

    const resetForm = () => {
      queryForm.seaArea = ''
      queryForm.province = ''
      queryForm.year = ''
      pageNum.value = 1
      queryData()
    }

    const handleSizeChange = (val) => {
      pageSize.value = val
      pageNum.value = 1
      queryData()
    }

    const handleCurrentChange = (val) => {
      pageNum.value = val
      queryData()
    }

    onMounted(() => {
      fetchOptions()
      queryData()
    })

    return {
      seaAreas,
      provinces,
      dataList,
      total,
      pageNum,
      pageSize,
      queryForm,
      queryData,
      resetForm,
      handleSizeChange,
      handleCurrentChange,
      handleSeaAreaChange
    }
  }
}
</script>

<style scoped>
.data-query { 
  padding: 20px; 
  min-height: calc(100vh - 100px);
}
.query-card { margin-bottom: 20px; }
.query-form { margin-top: 20px; }
.result-card {
  margin-bottom: 20px;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  padding: 20px;
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}
.result-count { 
  color: #1e3c72; 
  font-weight: bold; 
  margin-right: 20px;
}
.pagination-container { 
  display: inline-block;
}
.card-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}
.header-right {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  flex: 1;
  margin-left: 20px;
}
.table-container {
  max-height: 300px;
  overflow-y: auto;
  border: 1px solid #ebeef5;
  border-radius: 4px;
  height: 300px;
}
.table-container::-webkit-scrollbar {
  width: 8px;
  height: 8px;
}
.table-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}
.table-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 4px;
}
.table-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
