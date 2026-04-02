<template>
  <div>
    <h1>测试页面</h1>
    <button @click="testQuery">测试查询数据</button>
    <div>
      <p>数据条数: {{ count }}</p>
    </div>
  </div>
</template>

<script>
import { ref } from 'vue'
import axios from 'axios'

export default {
  name: 'TestPage',
  setup() {
    const count = ref(0)

    const testQuery = async () => {
      try {
        const response = await axios.post('/api/water-quality/list', {})
        if (response.data.code === 200) {
          count.value = response.data.data.total
          console.log('数据总数:', count.value)
        }
      } catch (error) {
        console.error('查询失败:', error)
      }
    }

    return {
      count,
      testQuery
    }
  }
}
</script>