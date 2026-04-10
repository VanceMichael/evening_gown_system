<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon purple">
            <el-icon><User /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-title">用户总数</div>
            <div class="stat-value">{{ stats.userCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon green">
            <el-icon><Goods /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-title">礼服数量</div>
            <div class="stat-value">{{ stats.dressCount || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon blue">
            <el-icon><List /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-title">今日订单</div>
            <div class="stat-value">{{ stats.todayOrders || 0 }}</div>
          </div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card">
          <div class="stat-icon orange">
            <el-icon><Money /></el-icon>
          </div>
          <div class="stat-content">
            <div class="stat-title">今日销售</div>
            <div class="stat-value">¥{{ formatMoney(stats.todaySales) }}</div>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 图表区域 -->
    <el-row :gutter="16" class="chart-row">
      <el-col :span="16">
        <div class="card chart-card">
          <div class="card-header">
            <h3>销售趋势</h3>
          </div>
          <div ref="salesChartRef" class="chart-container"></div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="card chart-card">
          <div class="card-header">
            <h3>订单状态分布</h3>
          </div>
          <div ref="orderChartRef" class="chart-container"></div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 待处理事项 -->
    <el-row :gutter="16">
      <el-col :span="24">
        <div class="card">
          <div class="card-header">
            <h3>待处理事项</h3>
          </div>
          <div class="todo-grid">
            <div class="todo-card warning" @click="$router.push('/order')">
              <div class="todo-icon">
                <el-icon><Box /></el-icon>
              </div>
              <div class="todo-info">
                <div class="todo-count">{{ stats.pendingOrders || 0 }}</div>
                <div class="todo-label">待发货订单</div>
              </div>
              <div class="todo-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
            <div class="todo-card info" @click="$router.push('/appointment')">
              <div class="todo-icon">
                <el-icon><Calendar /></el-icon>
              </div>
              <div class="todo-info">
                <div class="todo-count">0</div>
                <div class="todo-label">待确认预约</div>
              </div>
              <div class="todo-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
            <div class="todo-card primary" @click="$router.push('/review')">
              <div class="todo-icon">
                <el-icon><ChatDotRound /></el-icon>
              </div>
              <div class="todo-info">
                <div class="todo-count">0</div>
                <div class="todo-label">待审核评价</div>
              </div>
              <div class="todo-arrow">
                <el-icon><ArrowRight /></el-icon>
              </div>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import * as echarts from 'echarts'
import { getDashboard } from '@/api/statistics'

const stats = ref({})
const salesChartRef = ref()
const orderChartRef = ref()

let salesChart = null
let orderChart = null

const formatMoney = (value) => {
  if (!value) return '0.00'
  return Number(value).toFixed(2)
}

const initSalesChart = () => {
  if (!salesChartRef.value) return
  
  salesChart = echarts.init(salesChartRef.value)
  
  const salesTrend = stats.value.salesTrend || []
  const orderTrend = stats.value.orderTrend || []
  
  const dates = salesTrend.map(item => item.date)
  const sales = salesTrend.map(item => Number(item.amount || 0))
  const orders = orderTrend.map(item => Number(item.count || 0))
  
  // 检查是否有数据
  const hasData = dates.length > 0 && (sales.some(v => v > 0) || orders.some(v => v > 0))
  
  if (!hasData) {
    salesChart.setOption({
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#9CA3AF',
          fontSize: 16,
          fontWeight: 'normal'
        }
      }
    })
    return
  }
  
  salesChart.setOption({
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'cross' }
    },
    legend: {
      data: ['销售额', '订单数'],
      top: 10
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: true,  // 改为true，让柱状图居中显示
      data: dates
    },
    yAxis: [
      {
        type: 'value',
        name: '销售额',
        axisLabel: { formatter: '¥{value}' }
      },
      {
        type: 'value',
        name: '订单数',
        axisLabel: { formatter: '{value}' }
      }
    ],
    series: [
      {
        name: '销售额',
        type: 'line',
        smooth: true,
        data: sales,
        itemStyle: { color: '#3B82F6' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(59, 130, 246, 0.3)' },
            { offset: 1, color: 'rgba(59, 130, 246, 0.05)' }
          ])
        }
      },
      {
        name: '订单数',
        type: 'bar',
        yAxisIndex: 1,
        data: orders,
        barMaxWidth: 40,      // 限制柱状图最大宽度为40px
        barMinWidth: 8,       // 限制柱状图最小宽度为8px
        barGap: '30%',        // 柱子之间的间距
        itemStyle: { 
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#34D399' },
            { offset: 1, color: '#10B981' }
          ]),
          borderRadius: [4, 4, 0, 0]  // 顶部圆角
        }
      }
    ]
  })
}

const initOrderChart = () => {
  if (!orderChartRef.value) return
  
  orderChart = echarts.init(orderChartRef.value)
  
  const todayOrders = stats.value.todayOrders || 0
  const monthOrders = stats.value.monthOrders || 0
  const pendingOrders = stats.value.pendingOrders || 0
  
  // 检查是否有数据
  const hasData = todayOrders > 0 || monthOrders > 0 || pendingOrders > 0
  
  if (!hasData) {
    orderChart.setOption({
      title: {
        text: '暂无数据',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#9CA3AF',
          fontSize: 16,
          fontWeight: 'normal'
        }
      }
    })
    return
  }
  
  orderChart.setOption({
    tooltip: {
      trigger: 'item',
      formatter: '{b}: {c} ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [
      {
        type: 'pie',
        radius: ['40%', '70%'],
        avoidLabelOverlap: false,
        itemStyle: {
          borderRadius: 8,
          borderColor: '#fff',
          borderWidth: 2
        },
        label: { show: false },
        emphasis: {
          label: {
            show: true,
            fontSize: 14,
            fontWeight: 'bold'
          }
        },
        data: [
          { value: todayOrders, name: '今日订单', itemStyle: { color: '#3B82F6' } },
          { value: monthOrders, name: '本月订单', itemStyle: { color: '#10B981' } },
          { value: pendingOrders, name: '待处理', itemStyle: { color: '#F59E0B' } }
        ]
      }
    ]
  })
}

const fetchData = async () => {
  try {
    const res = await getDashboard()
    stats.value = res.data || {}
    initSalesChart()
    initOrderChart()
  } catch (error) {
    console.error('获取数据失败:', error)
  }
}

const handleResize = () => {
  salesChart?.resize()
  orderChart?.resize()
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  salesChart?.dispose()
  orderChart?.dispose()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-row {
    margin-bottom: 16px;
    
    .stat-card {
      display: flex;
      align-items: center;
    }
  }
  
  .chart-row {
    margin-bottom: 16px;
  }
  
  .card {
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    padding: 20px;
    height: 100%;
  }
  
  .card-header {
    margin-bottom: 16px;
    
    h3 {
      font-size: 16px;
      font-weight: 600;
      color: #1F2937;
      margin: 0;
    }
  }
  
  .chart-card {
    .chart-container {
      height: 300px;
    }
  }
  
  .todo-grid {
    display: grid;
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    
    .todo-card {
      display: flex;
      align-items: center;
      gap: 16px;
      padding: 20px;
      border-radius: 12px;
      cursor: pointer;
      transition: all 0.3s ease;
      position: relative;
      overflow: hidden;
      
      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        opacity: 0;
        transition: opacity 0.3s ease;
      }
      
      &:hover {
        transform: translateY(-4px);
        
        &::before {
          opacity: 1;
        }
        
        .todo-arrow {
          opacity: 1;
          transform: translateX(0);
        }
      }
      
      &.warning {
        background: linear-gradient(135deg, #FEF3C7, #FDE68A);
        border: 1px solid #FCD34D;
        
        &::before {
          background: linear-gradient(135deg, rgba(251, 191, 36, 0.1), rgba(245, 158, 11, 0.1));
        }
        
        .todo-icon {
          background: linear-gradient(135deg, #F59E0B, #D97706);
          box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
        }
        
        .todo-count {
          color: #B45309;
        }
        
        .todo-arrow {
          color: #D97706;
        }
      }
      
      &.info {
        background: linear-gradient(135deg, #DBEAFE, #BFDBFE);
        border: 1px solid #93C5FD;
        
        &::before {
          background: linear-gradient(135deg, rgba(59, 130, 246, 0.1), rgba(37, 99, 235, 0.1));
        }
        
        .todo-icon {
          background: linear-gradient(135deg, #3B82F6, #2563EB);
          box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
        }
        
        .todo-count {
          color: #1D4ED8;
        }
        
        .todo-arrow {
          color: #2563EB;
        }
      }
      
      &.primary {
        background: linear-gradient(135deg, #EDE9FE, #DDD6FE);
        border: 1px solid #C4B5FD;
        
        &::before {
          background: linear-gradient(135deg, rgba(139, 92, 246, 0.1), rgba(124, 58, 237, 0.1));
        }
        
        .todo-icon {
          background: linear-gradient(135deg, #3B82F6, #2563EB);
          box-shadow: 0 4px 12px rgba(139, 92, 246, 0.3);
        }
        
        .todo-count {
          color: #6D28D9;
        }
        
        .todo-arrow {
          color: #2563EB;
        }
      }
      
      .todo-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
        font-size: 22px;
        flex-shrink: 0;
      }
      
      .todo-info {
        flex: 1;
        
        .todo-count {
          font-size: 28px;
          font-weight: 700;
          line-height: 1.2;
        }
        
        .todo-label {
          font-size: 14px;
          color: #6B7280;
          margin-top: 4px;
        }
      }
      
      .todo-arrow {
        font-size: 20px;
        opacity: 0;
        transform: translateX(-8px);
        transition: all 0.3s ease;
      }
    }
  }
  
  @media (max-width: 992px) {
    .todo-grid {
      grid-template-columns: 1fr;
    }
  }
}
</style>
