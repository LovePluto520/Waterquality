<template>
  <div class="visualization">
    <el-card shadow="hover" class="chart-card">
      <template #header>
        <div class="card-header">
          <span>水质类别分布</span>
        </div>
      </template>
      <div id="qualityChart" class="chart"></div>
    </el-card>

    <div class="chart-row">
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>水质参数平均值</span>
          </div>
        </template>
        <div id="parameterChart" class="chart"></div>
      </el-card>
      <el-card shadow="hover" class="chart-card">
        <template #header>
          <div class="card-header">
            <span>水质趋势变化</span>
          </div>
        </template>
        <div id="trendChart" class="chart"></div>
      </el-card>
    </div>

    <el-card shadow="hover" class="chart-card">
      <template #header>
        <div class="card-header">
          <span>监测点位空间分布</span>
        </div>
      </template>
      <div id="mapChart" class="chart map-chart"></div>
    </el-card>
  </div>
</template>

<script>
import { onMounted, onUnmounted, ref } from 'vue'
import * as echarts from 'echarts'
import AMapLoader from '@amap/amap-jsapi-loader'

export default {
  name: 'Visualization',
  setup() {
    let qualityChart = null
    let parameterChart = null
    let trendChart = null
    let mapChart = null

    const initQualityChart = () => {
      qualityChart = echarts.init(document.getElementById('qualityChart'))
      const option = {
        title: {
          text: '水质类别分布',
          left: 'center'
        },
        tooltip: {
          trigger: 'item'
        },
        legend: {
          orient: 'vertical',
          left: 'left'
        },
        series: [
          {
            name: '水质类别',
            type: 'pie',
            radius: '50%',
            data: [
              {value: 15000, name: '一类'},
              {value: 10000, name: '二类'},
              {value: 4000, name: '三类'},
              {value: 2000, name: '四类'},
              {value: 649, name: '劣四类'}
            ],
            emphasis: {
              itemStyle: {
                shadowBlur: 10,
                shadowOffsetX: 0,
                shadowColor: 'rgba(0, 0, 0, 0.5)'
              }
            }
          }
        ]
      }
      qualityChart.setOption(option)
    }

    const initParameterChart = () => {
      parameterChart = echarts.init(document.getElementById('parameterChart'))
      const option = {
        title: {
          text: '水质参数平均值',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis',
          axisPointer: {
            type: 'shadow'
          }
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '3%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          data: ['pH', '溶解氧', '化学需氧量', '无机氮', '活性磷酸盐', '石油类']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '平均值',
            type: 'bar',
            data: [8.1, 7.5, 1.2, 0.3, 0.02, 0.05],
            itemStyle: {
              color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                {offset: 0, color: '#83bff6'},
                {offset: 0.5, color: '#188df0'},
                {offset: 1, color: '#188df0'}
              ])
            }
          }
        ]
      }
      parameterChart.setOption(option)
    }

    const initTrendChart = () => {
      trendChart = echarts.init(document.getElementById('trendChart'))
      const option = {
        title: {
          text: '水质趋势变化',
          left: 'center'
        },
        tooltip: {
          trigger: 'axis'
        },
        legend: {
          data: ['pH', '溶解氧', '化学需氧量'],
          bottom: 0
        },
        grid: {
          left: '3%',
          right: '4%',
          bottom: '15%',
          containLabel: true
        },
        xAxis: {
          type: 'category',
          boundaryGap: false,
          data: ['2017', '2018', '2019', '2020', '2021', '2022', '2023', '2024', '2025']
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: 'pH',
            type: 'line',
            stack: 'Total',
            data: [8.0, 8.1, 8.0, 8.1, 8.2, 8.1, 8.0, 8.1, 8.0]
          },
          {
            name: '溶解氧',
            type: 'line',
            stack: 'Total',
            data: [7.2, 7.3, 7.4, 7.5, 7.6, 7.5, 7.4, 7.5, 7.6]
          },
          {
            name: '化学需氧量',
            type: 'line',
            stack: 'Total',
            data: [1.5, 1.4, 1.3, 1.2, 1.1, 1.2, 1.3, 1.2, 1.1]
          }
        ]
      }
      trendChart.setOption(option)
    }

    const initMapChart = () => {
      // 使用高德地图API
      AMapLoader.load({
        key: '您的高德地图API密钥', // 请替换为实际的API密钥
        version: '2.0',
        plugins: ['AMap.Marker', 'AMap.InfoWindow', 'AMap.ToolBar', 'AMap.Scale']
      }).then((AMap) => {
        const mapContainer = document.getElementById('mapChart')
        const map = new AMap.Map(mapContainer, {
          zoom: 5,
          center: [116.4074, 39.9042], // 北京
          viewMode: '3D'
        })

        // 添加工具栏和比例尺
        map.addControl(new AMap.ToolBar())
        map.addControl(new AMap.Scale())

        // 模拟监测点位数据
        const monitoringPoints = [
          {name: '渤海监测点1', lng: 121.5, lat: 38.5, category: 'Ⅰ类', params: {pH: 8.1, dissolvedOxygen: 7.8}},
          {name: '黄海监测点1', lng: 122.5, lat: 36.5, category: 'Ⅱ类', params: {pH: 8.0, dissolvedOxygen: 7.5}},
          {name: '东海监测点1', lng: 123.5, lat: 29.5, category: 'Ⅲ类', params: {pH: 7.9, dissolvedOxygen: 7.2}},
          {name: '南海监测点1', lng: 113.5, lat: 22.5, category: 'Ⅱ类', params: {pH: 8.1, dissolvedOxygen: 7.6}},
          {name: '渤海监测点2', lng: 119.5, lat: 39.5, category: 'Ⅰ类', params: {pH: 8.2, dissolvedOxygen: 7.9}},
          {name: '黄海监测点2', lng: 120.5, lat: 37.5, category: 'Ⅱ类', params: {pH: 8.0, dissolvedOxygen: 7.4}},
          {name: '东海监测点2', lng: 124.5, lat: 28.5, category: 'Ⅲ类', params: {pH: 7.8, dissolvedOxygen: 7.1}},
          {name: '南海监测点2', lng: 114.5, lat: 21.5, category: 'Ⅰ类', params: {pH: 8.3, dissolvedOxygen: 8.0}}
        ]

        // 根据水质类别设置标记颜色
        const categoryColors = {
          'Ⅰ类': '#52c41a',
          'Ⅱ类': '#1890ff',
          'Ⅲ类': '#faad14',
          'Ⅳ类': '#fa8c16',
          'Ⅴ类': '#f5222d'
        }

        // 添加监测点标记
        monitoringPoints.forEach(point => {
          const marker = new AMap.Marker({
            position: [point.lng, point.lat],
            title: point.name,
            icon: new AMap.Icon({
              size: new AMap.Size(30, 30),
              image: `https://a.amap.com/jsapi_demos/static/demo-center/icons/poi-marker-default.png`,
              imageSize: new AMap.Size(30, 30)
            }),
            label: {
              content: point.category,
              offset: new AMap.Pixel(0, -20),
              style: {
                backgroundColor: categoryColors[point.category] || '#999',
                color: '#fff',
                padding: '2px 6px',
                borderRadius: '3px',
                fontSize: '12px'
              }
            }
          })

          // 添加点击事件
          marker.on('click', () => {
            const infoWindow = new AMap.InfoWindow({
              content: `
                <div style="padding: 10px;">
                  <h3>${point.name}</h3>
                  <p>水质类别: <span style="color: ${categoryColors[point.category] || '#999'}">${point.category}</span></p>
                  <p>pH值: ${point.params.pH}</p>
                  <p>溶解氧: ${point.params.dissolvedOxygen} mg/L</p>
                </div>
              `,
              offset: new AMap.Pixel(0, -30)
            })
            infoWindow.open(map, [point.lng, point.lat])
          })

          map.add(marker)
        })

        // 适配窗口大小
        window.addEventListener('resize', () => {
          map.resize()
        })
      }).catch(e => {
        console.error('高德地图加载失败:', e)
        // 加载失败时使用ECharts地图作为备选
        mapChart = echarts.init(document.getElementById('mapChart'))
        const option = {
          title: {
            text: '监测点位空间分布',
            left: 'center'
          },
          tooltip: {
            trigger: 'item',
            formatter: function(params) {
              return params.name + '<br/>监测点位数量: ' + params.value
            }
          },
          visualMap: {
            min: 0,
            max: 1000,
            left: 'left',
            top: 'bottom',
            text: ['高', '低'],
            calculable: true
          },
          series: [
            {
              name: '监测点位数量',
              type: 'map',
              map: 'china',
              roam: true,
              label: {
                show: true
              },
              data: [
                {name: '北京', value: 50},
                {name: '天津', value: 45},
                {name: '河北', value: 80},
                {name: '辽宁', value: 120},
                {name: '山东', value: 150},
                {name: '上海', value: 60},
                {name: '江苏', value: 100},
                {name: '浙江', value: 110},
                {name: '福建', value: 90},
                {name: '广东', value: 130},
                {name: '海南', value: 70}
              ]
            }
          ]
        }
        mapChart.setOption(option)
      })
    }

    const handleResize = () => {
      qualityChart?.resize()
      parameterChart?.resize()
      trendChart?.resize()
      mapChart?.resize()
    }

    onMounted(() => {
      initQualityChart()
      initParameterChart()
      initTrendChart()
      initMapChart()
      window.addEventListener('resize', handleResize)
    })

    onUnmounted(() => {
      window.removeEventListener('resize', handleResize)
      qualityChart?.dispose()
      parameterChart?.dispose()
      trendChart?.dispose()
      mapChart?.dispose()
    })

    return {}
  }
}
</script>

<style scoped>
.visualization {
  padding: 20px;
}

.chart-card {
  margin-bottom: 20px;
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 20px;
}

.chart {
  width: 100%;
  height: 400px;
}

.map-chart {
  height: 500px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>