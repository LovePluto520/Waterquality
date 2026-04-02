<template>
  <div class="not-found">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>404 - 页面不存在</span>
        </div>
      </template>
      <div class="not-found-content">
        <el-image
          src="https://img.icons8.com/color/100/000000/error--v1.png"
          fit="cover"
          class="error-icon"
        />
        <h2>抱歉，您访问的页面不存在</h2>
        <p>请检查您的网址是否正确，或返回首页</p>
        <el-button type="primary" @click="goHome">返回首页</el-button>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'NotFound',
  methods: {
    goHome() {
      this.$router.push('/home')
    }
  }
}
</script>

<style scoped>
.not-found {
  padding: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.not-found-content {
  text-align: center;
  padding: 40px;
}

.error-icon {
  margin-bottom: 20px;
}

.not-found-content h2 {
  margin-bottom: 10px;
  color: #303133;
}

.not-found-content p {
  margin-bottom: 30px;
  color: #606266;
}
</style>