<template>
  <div class="page-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>资产统计报表</span>
          <div class="header-actions">
            <el-button type="primary" @click="refreshData">
              <el-icon><Refresh /></el-icon>
              刷新数据
            </el-button>
            
          </div>
        </div>
      </template>
      
      <!-- 统计概览卡片 -->
      <div class="statistics-overview">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
              <div class="stat-item">
                <div class="stat-icon total-assets">
                  <el-icon><Box /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-value">{{ overviewData.totalAssets }}</div>
                  <div class="stat-label">总资产数量</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
              <div class="stat-item">
                <div class="stat-icon total-value">
                  <el-icon><Money /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-value">¥{{ formatCurrency(overviewData.totalValue) }}</div>
                  <div class="stat-label">资产总价值</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
              <div class="stat-item">
                <div class="stat-icon in-use">
                  <el-icon><User /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-value">{{ overviewData.inUseAssets }}</div>
                  <div class="stat-label">使用中资产</div>
                </div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="6">
            <el-card shadow="hover" class="stat-card">
              <div class="stat-item">
                <div class="stat-icon borrow-records">
                  <el-icon><Document /></el-icon>
                </div>
                <div class="stat-content">
                  <div class="stat-value">{{ overviewData.totalBorrowRecords }}</div>
                  <div class="stat-label">领用记录数</div>
                </div>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 图表区域 -->
      <div class="charts-container">
        <!-- 第一行：资产分布和状态统计 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>资产类型分布</span>
              </template>
              <div ref="assetTypeChart" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>资产状态统计</span>
              </template>
              <div ref="assetStatusChart" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 第二行：价值分析和领用状态 -->
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>资产价值分析</span>
              </template>
              <div ref="assetValueChart" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>领用记录状态统计</span>
              </template>
              <div ref="borrowStatusChart" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>

        <!-- 第三行：月度趋势和部门分布 -->
        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>月度资产领用趋势</span>
              </template>
              <div ref="monthlyTrendChart" style="height: 300px;"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card>
              <template #header>
                <span>部门资产分布</span>
              </template>
              <div ref="departmentChart" style="height: 300px;"></div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { 
  Refresh, Download, Box, Money, User, Document 
} from '@element-plus/icons-vue'

// API基础路径
const API_BASE = '/api/admin'
const FIXED_ASSET_API = `${API_BASE}/fixed-asset`
const VEHICLE_ASSET_API = `${API_BASE}/vehicle-asset`
const BORROW_RECORD_API = `${API_BASE}/asset-borrow`

// 响应式数据
const overviewData = ref({
  totalAssets: 0,
  totalValue: 0,
  inUseAssets: 0,
  totalBorrowRecords: 0
})

// 图表引用
const assetTypeChart = ref(null)
const assetStatusChart = ref(null)
const assetValueChart = ref(null)
const borrowStatusChart = ref(null)
const monthlyTrendChart = ref(null)
const departmentChart = ref(null)

// 图表实例
let assetTypeChartInstance = null
let assetStatusChartInstance = null
let assetValueChartInstance = null
let borrowStatusChartInstance = null
let monthlyTrendChartInstance = null
let departmentChartInstance = null

// 格式化货币
const formatCurrency = (amount) => {
  if (!amount) return '0'
  return Number(amount).toLocaleString()
}

// 获取统计数据
const fetchStatisticsData = async () => {
  try {
    // 获取固定资产数据
    const fixedAssetsResponse = await axios.get(`${FIXED_ASSET_API}/list`)
    const fixedAssets = fixedAssetsResponse.data.data || []
    
    // 获取车辆资产数据
    const vehicleAssetsResponse = await axios.get(`${VEHICLE_ASSET_API}/list`)
    const vehicleAssets = vehicleAssetsResponse.data.data || []
    
    // 获取领用记录数据
    const borrowRecordsResponse = await axios.get(`${BORROW_RECORD_API}/list`)
    const borrowRecords = borrowRecordsResponse.data.data || []
    
    // 计算概览数据
    calculateOverviewData(fixedAssets, vehicleAssets, borrowRecords)
    
    // 渲染图表
    renderCharts(fixedAssets, vehicleAssets, borrowRecords)
    
  } catch (error) {
    console.error('获取统计数据失败:', error)
    ElMessage.error('获取统计数据失败')
  }
}

// 计算概览数据
const calculateOverviewData = (fixedAssets, vehicleAssets, borrowRecords) => {
  const totalFixedAssets = fixedAssets.length
  const totalVehicleAssets = vehicleAssets.length
  const totalAssets = totalFixedAssets + totalVehicleAssets
  
  const totalFixedValue = fixedAssets.reduce((sum, asset) => sum + (asset.currentValue || 0), 0)
  const totalVehicleValue = vehicleAssets.reduce((sum, asset) => sum + (asset.currentValue || 0), 0)
  const totalValue = totalFixedValue + totalVehicleValue
  
  const inUseFixedAssets = fixedAssets.filter(asset => asset.status === '使用中').length
  const inUseVehicleAssets = vehicleAssets.filter(asset => asset.status === '使用中').length
  const inUseAssets = inUseFixedAssets + inUseVehicleAssets
  
  overviewData.value = {
    totalAssets,
    totalValue,
    inUseAssets,
    totalBorrowRecords: borrowRecords.length
  }
}

// 渲染所有图表
const renderCharts = (fixedAssets, vehicleAssets, borrowRecords) => {
  renderAssetTypeChart(fixedAssets, vehicleAssets)
  renderAssetStatusChart(fixedAssets, vehicleAssets)
  renderAssetValueChart(fixedAssets, vehicleAssets)
  renderBorrowStatusChart(borrowRecords)
  renderMonthlyTrendChart(borrowRecords)
  renderDepartmentChart(fixedAssets, vehicleAssets)
}

// 渲染资产类型分布图
const renderAssetTypeChart = (fixedAssets, vehicleAssets) => {
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        name: '资产类型',
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 10,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: {
          show: false,
          position: 'center'
        },
        emphasis: {
          label: {
            show: true,
            fontSize: 18,
            fontWeight: 'bold'
          }
        },
        labelLine: {
          show: false
        },
        data: [
          { value: fixedAssets.length, name: '固定资产' ,itemStyle:{color: '#5B8FF9'}},
          { value: vehicleAssets.length, name: '车辆资产',itemStyle:{color: '#5AD8A6'} }
        ]
      }
    ]
  }
  
  assetTypeChartInstance.setOption(option)
}

// 渲染资产状态统计图
const renderAssetStatusChart = (fixedAssets, vehicleAssets) => {
  const allAssets = [...fixedAssets, ...vehicleAssets]
  const statusCount = {}
  
  allAssets.forEach(asset => {
    statusCount[asset.status] = (statusCount[asset.status] || 0) + 1
  })
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'category',
      data: Object.keys(statusCount)
    },
    yAxis: {
      type: 'value'
    },
    series: [
      {
        data: Object.values(statusCount),
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
  { offset: 0, color: '#e0f7fa' },
  { offset: 0.5, color: '#b2ebf2' },
  { offset: 1, color: '#80deea' }
])
        }
      }
    ]
  }
  
  assetStatusChartInstance.setOption(option)
}

// 渲染资产价值分析图
const renderAssetValueChart = (fixedAssets, vehicleAssets) => {
  // 按购买年份分组计算平均价值
  const yearData = {}
  
  const processAssets = (assets) => {
    assets.forEach(asset => {
      if (asset.purchaseDate) {
        const year = new Date(asset.purchaseDate).getFullYear()
        if (!yearData[year]) {
          yearData[year] = { totalValue: 0, count: 0 }
        }
        yearData[year].totalValue += (asset.currentValue || 0)
        yearData[year].count += 1
      }
    })
  }
  
  processAssets(fixedAssets)
  processAssets(vehicleAssets)
  
  const years = Object.keys(yearData).sort()
  const avgValues = years.map(year => 
    (yearData[year].totalValue / yearData[year].count).toFixed(2)
  )
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: years
    },
    yAxis: {
      type: 'value',
      name: '平均价值(元)'
    },
    color: [
  '#5B8FF9',  // 柔和蓝色
  
],
    series: [
      {
        data: avgValues,
        type: 'line',
        smooth: true,
        lineStyle: {
          width: 3
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(58,77,233,0.8)' },
            { offset: 1, color: 'rgba(58,77,233,0.1)' }
          ])
        }
      }
    ]
  }
  
  assetValueChartInstance.setOption(option)
}

// 渲染领用记录状态统计图
const renderBorrowStatusChart = (borrowRecords) => {
  const statusCount = {}
  
  borrowRecords.forEach(record => {
    statusCount[record.status] = (statusCount[record.status] || 0) + 1
  })
  
  const option = {
    color: [
  '#5B8FF9',  // 柔和蓝色
  '#5AD8A6',  // 薄荷绿
  '#F6BD16',  // 琥珀黄
  '#E86452',  // 珊瑚红
  '#6F5EF9',  // 薰衣草紫
  '#6DC8EC',  // 天蓝色
  '#945FB9'   // 紫红色
],
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c} ({d}%)'
    },
    series: [
      {
        name: '领用状态',
        type: 'pie',
        radius: '60%',
        data: Object.keys(statusCount).map(status => ({
          value: statusCount[status],
          name: status
        })),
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
  
  borrowStatusChartInstance.setOption(option)
}

// 渲染月度资产领用趋势图
const renderMonthlyTrendChart = (borrowRecords) => {
  const monthlyData = {}
  
  borrowRecords.forEach(record => {
    if (record.borrowDate) {
      const month = record.borrowDate.substring(0, 7) // YYYY-MM格式
      monthlyData[month] = (monthlyData[month] || 0) + 1
    }
  })
  
  const months = Object.keys(monthlyData).sort()
  const counts = months.map(month => monthlyData[month])
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    xAxis: {
      type: 'category',
      data: months
    },
    yAxis: {
      type: 'value',
      name: '领用次数'
    },
    series: [
      {
        data: counts,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 8,
        lineStyle: {
          width: 3
        },
        itemStyle: {
          color: '#ff6b6b'
        }
      }
    ]
  }
  
  monthlyTrendChartInstance.setOption(option)
}

// 渲染部门资产分布图
const renderDepartmentChart = (fixedAssets, vehicleAssets) => {
  const departmentData = {}
  
  const processAssets = (assets) => {
    assets.forEach(asset => {
      if (asset.department) {
        departmentData[asset.department] = (departmentData[asset.department] || 0) + 1
      }
    })
  }
  
  processAssets(fixedAssets)
  processAssets(vehicleAssets)
  
  const departments = Object.keys(departmentData)
  const counts = departments.map(dept => departmentData[dept])
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'shadow'
      }
    },
    xAxis: {
      type: 'value'
    },
    yAxis: {
      type: 'category',
      data: departments
    },
    series: [
      {
        data: counts,
        type: 'bar',
        itemStyle: {
          color: function(params) {
            const colorList = ['#FF9AA2', '#FFB7B2', '#FFDAC1', '#E2F0CB', '#B5EAD7', '#C7CEEA', '#F8B195', '#F67280', '#C06C84']
            return colorList[params.dataIndex % colorList.length]
          }
        }
      }
    ]
  }
  
  departmentChartInstance.setOption(option)
}

// 刷新数据
const refreshData = () => {
  fetchStatisticsData()
  ElMessage.success('数据已刷新')
}



// 初始化图表
const initCharts = () => {
  assetTypeChartInstance = echarts.init(assetTypeChart.value)
  assetStatusChartInstance = echarts.init(assetStatusChart.value)
  assetValueChartInstance = echarts.init(assetValueChart.value)
  borrowStatusChartInstance = echarts.init(borrowStatusChart.value)
  monthlyTrendChartInstance = echarts.init(monthlyTrendChart.value)
  departmentChartInstance = echarts.init(departmentChart.value)
}

// 响应式调整图表大小
const handleResize = () => {
  assetTypeChartInstance?.resize()
  assetStatusChartInstance?.resize()
  assetValueChartInstance?.resize()
  borrowStatusChartInstance?.resize()
  monthlyTrendChartInstance?.resize()
  departmentChartInstance?.resize()
}

onMounted(() => {
  initCharts()
  fetchStatisticsData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  assetTypeChartInstance?.dispose()
  assetStatusChartInstance?.dispose()
  assetValueChartInstance?.dispose()
  borrowStatusChartInstance?.dispose()
  monthlyTrendChartInstance?.dispose()
  departmentChartInstance?.dispose()
})
</script>

<style scoped>
.page-container {
  width: 100%;
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.statistics-overview {
  margin-bottom: 20px;
}

.stat-card {
  margin-bottom: 0;
}

.stat-item {
  display: flex;
  align-items: center;
  padding: 10px 0;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 15px;
  font-size: 24px;
  color: white;
}

.stat-icon.total-assets {
  background: linear-gradient(45deg, #409EFF, #64B5F6);
}

.stat-icon.total-value {
  background: linear-gradient(45deg, #67C23A, #85CE61);
}

.stat-icon.in-use {
  background: linear-gradient(45deg, #E6A23C, #EBC87E);
}

.stat-icon.borrow-records {
  background: linear-gradient(45deg, #F56C6C, #F89898);
}

.stat-content {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.charts-container {
  margin-top: 20px;
}

.charts-container .el-card {
  margin-bottom: 20px;
}
</style>