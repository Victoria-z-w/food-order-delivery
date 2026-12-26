<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick, h } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import { Table, Tag, Spin } from '@kousum/semi-ui-vue'
import { getDashboardStats, getDashboardCharts } from '@/api/index'
import { ORDER_STATUS, resolveImage } from '@/utils/constants'
import { onAdminRefresh } from '@/utils/admin-events'

const router = useRouter()
const loading = ref(true)
const stats = ref({
  todayOrders: 0,
  todayRevenue: 0,
  todayUsers: 0,
  pendingOrders: 0,
})
const hotProducts = ref<any[]>([])
const recentOrders = ref<any[]>([])

const lineChartRef = ref<HTMLElement>()
const pieChartRef = ref<HTMLElement>()
let lineChart: echarts.ECharts | null = null
let pieChart: echarts.ECharts | null = null

const hotColumns = [
  { title: '排名', dataIndex: 'rank', width: 60 },
  {
    title: '商品',
    dataIndex: 'name',
    render: (_: any, record: any) =>
      h('div', { style: 'display:flex;align-items:center;gap:8px' }, [
        h('img', { src: resolveImage(record.image), style: 'width:36px;height:36px;border-radius:6px;object-fit:cover' }),
        h('span', record.name),
      ]),
  },
  { title: '下单数量', dataIndex: 'monthlySales', width: 100 },
  {
    title: '价格',
    dataIndex: 'price',
    width: 100,
    render: (val: number) => `¥${Number(val).toFixed(2)}`,
  },
]

const orderColumns = [
  { title: '订单号', dataIndex: 'orderNo' },
  {
    title: '金额',
    dataIndex: 'payAmount',
    width: 100,
    render: (val: number) => `¥${Number(val).toFixed(2)}`,
  },
  {
    title: '状态',
    dataIndex: 'status',
    width: 100,
    render: (val: string) => {
      const s = ORDER_STATUS[val]
      return h(Tag, { color: s?.color as any }, () => s?.label || val)
    },
  },
  { title: '时间', dataIndex: 'createdAt', width: 160 },
]

function initLineChart(dates: string[], revenues: number[]) {
  if (!lineChartRef.value) return
  lineChart = echarts.getInstanceByDom(lineChartRef.value) || echarts.init(lineChartRef.value)
  lineChart.setOption({
    tooltip: { trigger: 'axis' },
    grid: { left: 50, right: 20, top: 30, bottom: 30 },
    xAxis: { type: 'category', data: dates, boundaryGap: false },
    yAxis: { type: 'value', axisLabel: { formatter: '¥{value}' } },
    series: [{
      name: '营业额',
      type: 'line',
      smooth: true,
      data: revenues.map(Number),
      areaStyle: { color: 'rgba(255,87,34,0.1)' },
      lineStyle: { color: '#FF5722', width: 2 },
      itemStyle: { color: '#FF5722' },
    }],
  }, true)
}

function initPieChart(distribution: Record<string, number>) {
  if (!pieChartRef.value) return
  pieChart = echarts.getInstanceByDom(pieChartRef.value) || echarts.init(pieChartRef.value)
  const data = Object.entries(distribution).map(([key, val]) => ({
    name: ORDER_STATUS[key]?.label || key,
    value: val,
  }))
  pieChart.setOption({
    tooltip: { trigger: 'item' },
    legend: { bottom: 0, type: 'scroll' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data,
      emphasis: { itemStyle: { shadowBlur: 10, shadowOffsetX: 0, shadowColor: 'rgba(0,0,0,0.2)' } },
    }],
  }, true)
}

function handleResize() {
  lineChart?.resize()
  pieChart?.resize()
}

async function loadData(silent = false) {
  if (!silent)
    loading.value = true
  try {
    const statsData = await getDashboardStats()
    stats.value = {
      todayOrders: Number(statsData.todayOrders) || 0,
      todayRevenue: Number(statsData.todayRevenue) || 0,
      todayUsers: Number(statsData.todayUsers) || 0,
      pendingOrders: Number(statsData.pendingOrders) || 0,
    }
  } catch (e) {
    console.error('加载统计数据失败', e)
  }
  try {
    const chartData = await getDashboardCharts(7)
    hotProducts.value = (chartData.hotProducts || []).map((p: any, i: number) => ({
      ...p,
      rank: i + 1,
      key: p.id,
    }))
    recentOrders.value = (chartData.recentOrders || []).map((o: any) => ({
      ...o,
      key: o.id,
    }))
    await nextTick()
    initLineChart(chartData.dates || [], chartData.revenues || [])
    initPieChart(chartData.orderStatusDistribution || {})
  } catch (e) {
    console.error('加载图表数据失败', e)
  } finally {
    if (!silent)
      loading.value = false
  }
}

let stopRefresh = () => {}

onMounted(() => {
  loadData()
  stopRefresh = onAdminRefresh(() => loadData(true))
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  stopRefresh()
  window.removeEventListener('resize', handleResize)
  lineChart?.dispose()
  pieChart?.dispose()
})
</script>

<template>
  <Spin :spinning="loading">
    <div class="dashboard">
      <div class="stat-grid">
        <div class="stat-card clickable" @click="router.push('/orders')">
          <div class="label">今日订单</div>
          <div class="value">{{ stats.todayOrders }}</div>
        </div>
        <div class="stat-card">
          <div class="label">今日营业额</div>
          <div class="value">¥{{ stats.todayRevenue.toLocaleString('zh-CN', { minimumFractionDigits: 2 }) }}</div>
        </div>
        <div class="stat-card clickable" @click="router.push('/users')">
          <div class="label">今日用户</div>
          <div class="value">{{ stats.todayUsers }}</div>
        </div>
        <div class="stat-card clickable" @click="router.push({ path: '/orders', query: { status: 'PENDING' } })">
          <div class="label">待处理订单</div>
          <div class="value" style="color: #FF5722">{{ stats.pendingOrders }}</div>
        </div>
      </div>

      <div class="chart-row">
        <div class="page-card chart-card">
          <h3>近7日营业额趋势</h3>
          <div ref="lineChartRef" class="chart-box" />
        </div>
        <div class="page-card chart-card">
          <h3>订单状态分布</h3>
          <div ref="pieChartRef" class="chart-box" />
        </div>
      </div>

      <div class="table-row">
        <div class="page-card">
          <div class="page-header">
            <h2>热销商品 TOP5</h2>
          </div>
          <Table :columns="hotColumns" :data-source="hotProducts" :pagination="false" size="small" />
        </div>
        <div class="page-card">
          <div class="page-header">
            <h2>最新订单</h2>
          </div>
          <Table
            :columns="orderColumns"
            :data-source="recentOrders"
            :pagination="false"
            size="small"
            @row-click="(record: any) => router.push(`/orders/${record.id}`)"
          />
        </div>
      </div>
    </div>
  </Spin>
</template>

<style scoped lang="scss">
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.stat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card.clickable {
  cursor: pointer;

  &:hover {
    box-shadow: 0 4px 14px rgba(255, 87, 34, 0.16);
  }
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.chart-card {
  h3 {
    font-size: 15px;
    font-weight: 600;
    margin-bottom: 12px;
  }
}

.chart-box {
  height: 300px;
}

.table-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}
</style>
