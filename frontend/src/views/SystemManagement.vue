<template>
  <div class="system-management-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>系统管理</span>
        </div>
      </template>
      
      <el-tabs v-model="activeTab">
        <!-- 用户管理 -->
        <el-tab-pane label="用户管理" name="user">
          <div class="user-management">
            <div class="user-actions">
              <el-button type="primary" @click="addUser">
                <i class="el-icon-plus" />
                新增用户
              </el-button>
              <el-button type="success" @click="importUsers">
                <i class="el-icon-upload2" />
                批量导入
              </el-button>
            </div>
            
            <el-table :data="users" style="width: 100%">
              <el-table-column prop="id" label="用户ID" width="80" />
              <el-table-column prop="username" label="用户名" />
              <el-table-column prop="role" label="角色">
                <template #default="scope">
                  <el-tag :type="scope.row.role === 'admin' ? 'danger' : 'success'">
                    {{ scope.row.role === 'admin' ? '管理员' : '普通用户' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="status" label="状态">
                <template #default="scope">
                  <el-switch
                    v-model="scope.row.status"
                    active-text="启用"
                    inactive-text="禁用"
                    @change="updateUserStatus(scope.row)"
                  />
                </template>
              </el-table-column>
              <el-table-column prop="createdAt" label="创建时间" width="180" />
              <el-table-column label="操作" width="180">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editUser(scope.row)">
                    编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="deleteUser(scope.row.id)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="totalUsers"
              style="margin-top: 20px"
            />
          </div>
        </el-tab-pane>
        
        <!-- 数据管理 -->
        <el-tab-pane label="数据管理" name="data">
          <div class="data-management">
            <div class="data-actions">
              <el-button type="primary" @click="addData">
                <i class="el-icon-plus" />
                新增数据
              </el-button>
              <el-button type="success" @click="importData">
                <i class="el-icon-upload2" />
                批量导入
              </el-button>
              <el-button type="danger" @click="batchDeleteData">
                <i class="el-icon-delete" />
                批量删除
              </el-button>
            </div>
            
            <el-table :data="waterQualityData" style="width: 100%">
              <el-table-column type="selection" width="55" />
              <el-table-column prop="id" label="ID" width="80" />
              <el-table-column prop="seaArea" label="海区" />
              <el-table-column prop="province" label="省份" />
              <el-table-column prop="city" label="城市" />
              <el-table-column prop="stationCode" label="点位编码" />
              <el-table-column prop="monitoringTime" label="监测时间" width="180" />
              <el-table-column prop="waterQualityCategory" label="水质类别" />
              <el-table-column label="操作" width="150">
                <template #default="scope">
                  <el-button type="primary" size="small" @click="editData(scope.row)">
                    编辑
                  </el-button>
                  <el-button type="danger" size="small" @click="deleteData(scope.row.id)">
                    删除
                  </el-button>
                </template>
              </el-table-column>
            </el-table>
            
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="totalData"
              style="margin-top: 20px"
            />
          </div>
        </el-tab-pane>
        
        <!-- 日志管理 -->
        <el-tab-pane label="日志管理" name="log">
          <div class="log-management">
            <el-form :inline="true" class="log-search-form">
              <el-form-item label="操作用户">
                <el-input v-model="logSearch.username" placeholder="请输入用户名" />
              </el-form-item>
              <el-form-item label="操作时间">
                <el-date-picker
                  v-model="logSearch.dateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  value-format="YYYY-MM-DD"
                />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="searchLogs">
                  <i class="el-icon-search" />
                  查询
                </el-button>
              </el-form-item>
            </el-form>
            
            <el-table :data="systemLogs" style="width: 100%">
              <el-table-column prop="id" label="日志ID" width="80" />
              <el-table-column prop="username" label="操作用户" />
              <el-table-column prop="operation" label="操作内容" />
              <el-table-column prop="ipAddress" label="IP地址" width="150" />
              <el-table-column prop="result" label="操作结果">
                <template #default="scope">
                  <el-tag :type="scope.row.result === 'success' ? 'success' : 'danger'">
                    {{ scope.row.result }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="timestamp" label="操作时间" width="180" />
            </el-table>
            
            <el-pagination
              @size-change="handleSizeChange"
              @current-change="handleCurrentChange"
              :current-page="currentPage"
              :page-sizes="[10, 20, 50, 100]"
              :page-size="pageSize"
              layout="total, sizes, prev, pager, next, jumper"
              :total="totalLogs"
              style="margin-top: 20px"
            />
          </div>
        </el-tab-pane>
        
        <!-- 基础设置 -->
        <el-tab-pane label="基础设置" name="settings">
          <div class="settings-management">
            <el-form :model="settings" label-width="150px">
              <el-form-item label="数据更新周期">
                <el-select v-model="settings.dataUpdateCycle" placeholder="请选择更新周期">
                  <el-option label="每日" value="daily" />
                  <el-option label="每周" value="weekly" />
                  <el-option label="每月" value="monthly" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="导出文件默认格式">
                <el-select v-model="settings.defaultExportFormat" placeholder="请选择默认格式">
                  <el-option label="Excel" value="excel" />
                  <el-option label="CSV" value="csv" />
                  <el-option label="JSON" value="json" />
                </el-select>
              </el-form-item>
              
              <el-form-item label="查询结果默认展示条数">
                <el-select v-model="settings.defaultPageSize" placeholder="请选择默认条数">
                  <el-option label="20条/页" value="20" />
                  <el-option label="50条/页" value="50" />
                  <el-option label="100条/页" value="100" />
                </el-select>
              </el-form-item>
              
              <el-form-item>
                <el-button type="primary" @click="saveSettings">保存设置</el-button>
              </el-form-item>
            </el-form>
          </div>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'SystemManagement',
  data() {
    return {
      activeTab: 'user',
      currentPage: 1,
      pageSize: 20,
      
      // 用户管理数据
      users: [
        { id: 1, username: 'admin', role: 'admin', status: true, createdAt: '2025-11-01 10:00:00' },
        { id: 2, username: 'user1', role: 'user', status: true, createdAt: '2025-11-02 14:30:00' },
        { id: 3, username: 'user2', role: 'user', status: false, createdAt: '2025-11-03 09:15:00' }
      ],
      totalUsers: 3,
      
      // 数据管理数据
      waterQualityData: [
        { id: 1, seaArea: '渤海', province: '辽宁', city: '大连', stationCode: 'BH001', monitoringTime: '2025-11-28 10:00:00', waterQualityCategory: 'Ⅰ类' },
        { id: 2, seaArea: '黄海', province: '山东', city: '青岛', stationCode: 'HH001', monitoringTime: '2025-11-28 11:00:00', waterQualityCategory: 'Ⅱ类' },
        { id: 3, seaArea: '东海', province: '浙江', city: '宁波', stationCode: 'DH001', monitoringTime: '2025-11-28 12:00:00', waterQualityCategory: 'Ⅲ类' }
      ],
      totalData: 3,
      
      // 日志管理数据
      systemLogs: [
        { id: 1, username: 'admin', operation: '登录系统', ipAddress: '192.168.1.1', result: 'success', timestamp: '2025-11-28 10:00:00' },
        { id: 2, username: 'user1', operation: '查询数据', ipAddress: '192.168.1.2', result: 'success', timestamp: '2025-11-28 10:30:00' },
        { id: 3, username: 'admin', operation: '导出数据', ipAddress: '192.168.1.1', result: 'success', timestamp: '2025-11-28 11:00:00' }
      ],
      totalLogs: 3,
      logSearch: {
        username: '',
        dateRange: []
      },
      
      // 基础设置
      settings: {
        dataUpdateCycle: 'daily',
        defaultExportFormat: 'excel',
        defaultPageSize: '20'
      }
    }
  },
  methods: {
    // 用户管理方法
    addUser() {
      // 打开新增用户对话框
      this.$message.info('新增用户')
    },
    importUsers() {
      // 打开批量导入对话框
      this.$message.info('批量导入用户')
    },
    editUser(user) {
      // 打开编辑用户对话框
      this.$message.info(`编辑用户: ${user.username}`)
    },
    deleteUser(id) {
      this.$confirm('确定要删除该用户吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 调用后端API删除用户
        this.$axios.delete(`/api/users/${id}`).then(() => {
          this.$message.success('删除成功')
          // 重新加载用户列表
          this.loadUsers()
        }).catch(error => {
          console.error('删除用户失败:', error)
          this.$message.error('删除失败，请稍后重试')
        })
      }).catch(() => {})
    },
    updateUserStatus(user) {
      // 调用后端API更新用户状态
      this.$axios.put(`/api/users/${user.id}/status`, { status: user.status }).then(() => {
        this.$message.success('更新成功')
      }).catch(error => {
        console.error('更新用户状态失败:', error)
        this.$message.error('更新失败，请稍后重试')
        // 恢复原状态
        user.status = !user.status
      })
    },
    loadUsers() {
      // 调用后端API加载用户列表
      this.$axios.get('/api/users', {
        params: {
          page: this.currentPage,
          size: this.pageSize
        }
      }).then(response => {
        this.users = response.data.content
        this.totalUsers = response.data.totalElements
      }).catch(error => {
        console.error('加载用户列表失败:', error)
      })
    },
    
    // 数据管理方法
    addData() {
      // 打开新增数据对话框
      this.$message.info('新增数据')
    },
    importData() {
      // 打开批量导入对话框
      this.$message.info('批量导入数据')
    },
    batchDeleteData() {
      // 实现批量删除功能
      this.$message.info('批量删除数据')
    },
    editData(data) {
      // 打开编辑数据对话框
      this.$message.info(`编辑数据: ${data.stationCode}`)
    },
    deleteData(id) {
      this.$confirm('确定要删除该数据吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        // 调用后端API删除数据
        this.$axios.delete(`/api/water-quality/${id}`).then(() => {
          this.$message.success('删除成功')
          // 重新加载数据列表
          this.loadWaterQualityData()
        }).catch(error => {
          console.error('删除数据失败:', error)
          this.$message.error('删除失败，请稍后重试')
        })
      }).catch(() => {})
    },
    loadWaterQualityData() {
      // 调用后端API加载水质数据列表
      this.$axios.get('/api/water-quality', {
        params: {
          page: this.currentPage,
          size: this.pageSize
        }
      }).then(response => {
        this.waterQualityData = response.data.content
        this.totalData = response.data.totalElements
      }).catch(error => {
        console.error('加载水质数据失败:', error)
      })
    },
    
    // 日志管理方法
    searchLogs() {
      // 调用后端API查询日志
      this.$axios.get('/api/system-logs', {
        params: {
          username: this.logSearch.username,
          startDate: this.logSearch.dateRange[0],
          endDate: this.logSearch.dateRange[1],
          page: this.currentPage,
          size: this.pageSize
        }
      }).then(response => {
        this.systemLogs = response.data.content
        this.totalLogs = response.data.totalElements
      }).catch(error => {
        console.error('查询日志失败:', error)
      })
    },
    
    // 基础设置方法
    saveSettings() {
      // 调用后端API保存设置
      this.$axios.post('/api/settings', this.settings).then(() => {
        this.$message.success('保存设置成功')
      }).catch(error => {
        console.error('保存设置失败:', error)
        this.$message.error('保存失败，请稍后重试')
      })
    },
    
    // 分页方法
    handleSizeChange(size) {
      this.pageSize = size
      // 根据当前标签页重新加载数据
      this.loadCurrentTabData()
    },
    handleCurrentChange(current) {
      this.currentPage = current
      // 根据当前标签页重新加载数据
      this.loadCurrentTabData()
    },
    
    // 根据当前标签页加载对应数据
    loadCurrentTabData() {
      switch (this.activeTab) {
        case 'user':
          this.loadUsers()
          break
        case 'data':
          this.loadWaterQualityData()
          break
        case 'log':
          this.searchLogs()
          break
      }
    }
  },
  mounted() {
    // 初始加载数据
    this.loadCurrentTabData()
  },
  watch: {
    // 监听标签页切换，加载对应数据
    activeTab() {
      this.currentPage = 1
      this.loadCurrentTabData()
    }
  }
}
</script>

<style scoped>
.system-management-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.user-actions,
.data-actions {
  margin-bottom: 20px;
}

.log-search-form {
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.settings-management {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}
</style>