<template>
  <!-- 患者首页 -->
  <div v-if="isPatient" class="patient-home">
    <!-- 欢迎区域 -->
    <div class="welcome-banner">
      <div class="welcome-text">
        <h2>{{ greetText }}，{{ userStore.userInfo.realName || userStore.userInfo.username }}</h2>
        <p>欢迎使用智能医院门诊管理系统，祝您身体健康</p>
      </div>
      <img src="/hospital-bg.jpg" alt="" class="welcome-bg" />
    </div>

    <!-- 快捷入口 -->
    <div class="section-title">快捷服务</div>
    <div class="quick-grid">
      <div class="quick-card" @click="$router.push('/appointment/online')">
        <div class="quick-icon" style="background:#e8f0fe;color:#1a73e8">
          <el-icon :size="28"><Calendar /></el-icon>
        </div>
        <span class="quick-label">在线预约挂号</span>
        <span class="quick-desc">选择科室和医生，快速预约</span>
      </div>
      <div class="quick-card" @click="$router.push('/appointment/record')">
        <div class="quick-icon" style="background:#e8faf0;color:#16a34a">
          <el-icon :size="28"><Tickets /></el-icon>
        </div>
        <span class="quick-label">我的挂号记录</span>
        <span class="quick-desc">查看预约状态和排队信息</span>
      </div>
      <div class="quick-card" @click="$router.push('/visit/record')">
        <div class="quick-icon" style="background:#fef4e8;color:#d97706">
          <el-icon :size="28"><Document /></el-icon>
        </div>
        <span class="quick-label">就诊记录查询</span>
        <span class="quick-desc">查看历次就诊和诊断信息</span>
      </div>
      <div class="quick-card" @click="$router.push('/charge')">
        <div class="quick-icon" style="background:#fde8e8;color:#dc2626">
          <el-icon :size="28"><Money /></el-icon>
        </div>
        <span class="quick-label">费用缴纳</span>
        <span class="quick-desc">查看待缴费用并在线支付</span>
      </div>
    </div>

    <!-- 最近预约 + 待缴费 -->
    <el-row :gutter="20">
      <el-col :span="14">
        <div class="section-title">最近预约</div>
        <el-card shadow="never" class="list-card">
          <el-table :data="recentAppointments" style="width:100%" empty-text="暂无预约记录">
            <el-table-column prop="doctorName" label="医生" />
            <el-table-column prop="deptName" label="科室" />
            <el-table-column prop="appointmentDate" label="预约日期" />
            <el-table-column prop="timePeriod" label="时段">
              <template #default="{ row }">
                <el-tag size="small" :type="row.timePeriod === '上午' ? '' : 'warning'">
                  {{ row.timePeriod }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态">
              <template #default="{ row }">
                <el-tag size="small" :type="apptStatusType(row.status)">
                  {{ apptStatusText(row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="10">
        <div class="section-title">待缴费用</div>
        <el-card shadow="never" class="list-card">
          <el-table :data="pendingCharges" style="width:100%" empty-text="暂无待缴费用">
            <el-table-column prop="chargeType" label="类型" />
            <el-table-column prop="amount" label="金额">
              <template #default="{ row }">
                <span style="color:#dc2626;font-weight:500">¥{{ Number(row.amount).toFixed(2) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="时间" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 就医须知 -->
    <div class="section-title">就医须知</div>
    <el-card shadow="never" class="notice-card">
      <el-row :gutter="24">
        <el-col :span="8">
          <div class="notice-item">
            <div class="notice-num">1</div>
            <div class="notice-content">
              <strong>预约挂号</strong>
              <p>选择科室和医生，确认排班时间后提交预约</p>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="notice-item">
            <div class="notice-num">2</div>
            <div class="notice-content">
              <strong>按时就诊</strong>
              <p>请在预约时段前到达医院，凭排队号候诊</p>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="notice-item">
            <div class="notice-num">3</div>
            <div class="notice-content">
              <strong>缴费取药</strong>
              <p>就诊结束后在线缴费，凭处方到药房取药</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </el-card>
  </div>

  <!-- 管理端首页（原有图表） -->
  <div v-else class="dashboard">
    <el-row :gutter="16" class="stat-row">
      <el-col :span="6" v-for="card in statCards" :key="card.key">
        <div class="stat-card" :style="{ background: card.bg }">
          <div class="stat-icon" :style="{ background: card.iconBg, color: card.iconColor }">
            <el-icon :size="24"><component :is="card.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <span class="stat-value">{{ card.value }}</span>
            <span class="stat-label">{{ card.label }}</span>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="16">
        <div class="chart-card">
          <div class="chart-title">近7天门诊量趋势</div>
          <v-chart class="chart" :option="weekTrendOption" autoresize />
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">科室就诊分布</div>
          <v-chart class="chart" :option="deptPieOption" autoresize />
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" class="chart-row">
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">挂号状态分布</div>
          <v-chart class="chart" :option="statusPieOption" autoresize />
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">近7天收入趋势</div>
          <v-chart class="chart" :option="incomeBarOption" autoresize />
        </div>
      </el-col>
      <el-col :span="8">
        <div class="chart-card">
          <div class="chart-title">医生接诊排行</div>
          <v-chart class="chart" :option="doctorRankOption" autoresize />
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, markRaw } from 'vue'
import { Tickets, CircleCheck, Money, UserFilled, Calendar, Document } from '@element-plus/icons-vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, BarChart, PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent, GridComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { getDashboardData } from '@/api/statistics'
import { getAppointmentList } from '@/api/appointment'
import { getChargeList } from '@/api/charge'
import { useUserStore } from '@/store/user'

use([CanvasRenderer, LineChart, BarChart, PieChart, TitleComponent, TooltipComponent, LegendComponent, GridComponent])

const userStore = useUserStore()
const isPatient = computed(() => userStore.userInfo?.roleKey === 'patient')

const greetText = computed(() => {
  const h = new Date().getHours()
  if (h < 6) return '夜深了'
  if (h < 12) return '上午好'
  if (h < 14) return '中午好'
  if (h < 18) return '下午好'
  return '晚上好'
})

// ========== 患者首页数据 ==========
const recentAppointments = ref([])
const pendingCharges = ref([])

function apptStatusText(s) {
  return { 0: '待就诊', 1: '就诊中', 2: '已完成', 3: '已取消' }[s] || '未知'
}
function apptStatusType(s) {
  return { 0: 'warning', 1: '', 2: 'success', 3: 'info' }[s] || 'info'
}

async function loadPatientData() {
  try {
    const [apptRes, chargeRes] = await Promise.all([
      getAppointmentList({ pageNum: 1, pageSize: 5 }),
      getChargeList({ pageNum: 1, pageSize: 5, status: 0 })
    ])
    recentAppointments.value = apptRes.data?.list || []
    pendingCharges.value = chargeRes.data?.list || []
  } catch (e) {
    console.error('加载患者首页数据失败:', e)
  }
}

// ========== 管理端图表数据 ==========
const PALETTE = ['#1a73e8', '#36cfc9', '#409EFF', '#67C23A', '#5B8FF9', '#61DDAA', '#7262FD']
const STATUS_MAP = { 0: '待就诊', 1: '就诊中', 2: '已完成', 3: '已取消' }

const dashboardData = ref({
  todayAppointments: 0, todayCompleted: 0, todayIncome: 0, totalDoctors: 0,
  weekTrend: [], deptDistribution: [], incomeTrend: [], appointmentStatusCount: [], doctorRanking: []
})

const statCards = computed(() => [
  { key: 'appointments', label: '今日挂号', value: dashboardData.value.todayAppointments, icon: markRaw(Tickets), bg: '#eff6ff', iconBg: '#dbeafe', iconColor: '#1a73e8' },
  { key: 'completed', label: '今日就诊', value: dashboardData.value.todayCompleted, icon: markRaw(CircleCheck), bg: '#f0fdf4', iconBg: '#dcfce7', iconColor: '#16a34a' },
  { key: 'income', label: '今日收入', value: '¥' + Number(dashboardData.value.todayIncome).toLocaleString('zh-CN', { minimumFractionDigits: 2 }), icon: markRaw(Money), bg: '#fef2f2', iconBg: '#fecaca', iconColor: '#dc2626' },
  { key: 'doctors', label: '总医生数', value: dashboardData.value.totalDoctors, icon: markRaw(UserFilled), bg: '#f0fdfa', iconBg: '#ccfbf1', iconColor: '#0d9488' }
])

const weekTrendOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 48, right: 20, top: 16, bottom: 28 },
  xAxis: { type: 'category', data: dashboardData.value.weekTrend.map(i => i.date.slice(5)), axisLine: { lineStyle: { color: '#e0e0e0' } }, axisLabel: { color: '#666' } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0' } }, axisLabel: { color: '#999' } },
  series: [{ type: 'line', data: dashboardData.value.weekTrend.map(i => i.count), smooth: true, symbol: 'circle', symbolSize: 8, lineStyle: { width: 3, color: '#1a73e8' }, itemStyle: { color: '#1a73e8', borderWidth: 2, borderColor: '#fff' }, areaStyle: { color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: 'rgba(26,115,232,0.25)' }, { offset: 1, color: 'rgba(26,115,232,0.02)' }] } } }]
}))

const deptPieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'horizontal', bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11, color: '#666' } },
  series: [{ type: 'pie', radius: ['0%', '65%'], center: ['50%', '44%'], data: dashboardData.value.deptDistribution.map(i => ({ name: i.deptName || i.name, value: i.count || i.value })), label: { show: false }, emphasis: { label: { show: true, fontSize: 13, fontWeight: 600 } }, itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }, color: PALETTE }]
}))

const statusPieOption = computed(() => ({
  tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
  legend: { orient: 'horizontal', bottom: 0, itemWidth: 10, itemHeight: 10, textStyle: { fontSize: 11, color: '#666' } },
  series: [{ type: 'pie', radius: ['40%', '65%'], center: ['50%', '44%'], data: dashboardData.value.appointmentStatusCount.map(i => ({ name: i.statusName || STATUS_MAP[i.status] || ('状态' + i.status), value: i.count })), label: { show: false }, emphasis: { label: { show: true, fontSize: 13, fontWeight: 600 } }, itemStyle: { borderRadius: 4, borderColor: '#fff', borderWidth: 2 }, color: ['#409EFF', '#36cfc9', '#67C23A', '#909399'] }]
}))

const incomeBarOption = computed(() => ({
  tooltip: { trigger: 'axis' },
  grid: { left: 56, right: 12, top: 16, bottom: 28 },
  xAxis: { type: 'category', data: dashboardData.value.incomeTrend.map(i => i.date.slice(5)), axisLine: { lineStyle: { color: '#e0e0e0' } }, axisLabel: { color: '#666', fontSize: 11 } },
  yAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0' } }, axisLabel: { color: '#999', fontSize: 11 } },
  series: [{ type: 'bar', data: dashboardData.value.incomeTrend.map(i => i.income || i.amount || 0), barWidth: '45%', itemStyle: { borderRadius: [4, 4, 0, 0], color: { type: 'linear', x: 0, y: 0, x2: 0, y2: 1, colorStops: [{ offset: 0, color: '#36cfc9' }, { offset: 1, color: '#1a73e8' }] } } }]
}))

const doctorRankOption = computed(() => {
  const ranking = [...dashboardData.value.doctorRanking].reverse()
  return {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: 70, right: 30, top: 12, bottom: 12 },
    xAxis: { type: 'value', splitLine: { lineStyle: { color: '#f0f0f0' } }, axisLabel: { color: '#999', fontSize: 11 } },
    yAxis: { type: 'category', data: ranking.map(i => i.doctorName || i.name), axisLine: { show: false }, axisTick: { show: false }, axisLabel: { color: '#333', fontSize: 12 } },
    series: [{ type: 'bar', data: ranking.map(i => i.count), barWidth: '50%', itemStyle: { borderRadius: [0, 4, 4, 0], color: { type: 'linear', x: 0, y: 0, x2: 1, y2: 0, colorStops: [{ offset: 0, color: '#1a73e8' }, { offset: 1, color: '#5B8FF9' }] } }, label: { show: true, position: 'right', color: '#666', fontSize: 11 } }]
  }
})

onMounted(async () => {
  if (isPatient.value) {
    loadPatientData()
  } else {
    try {
      const res = await getDashboardData()
      if (res.data) dashboardData.value = { ...dashboardData.value, ...res.data }
    } catch (err) {
      console.error('Failed to load dashboard data:', err)
    }
  }
})
</script>

<style scoped>
/* ========== 患者首页样式 ========== */
.patient-home {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.welcome-banner {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  height: 160px;
  display: flex;
  align-items: center;
}

.welcome-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: brightness(0.45);
}

.welcome-text {
  position: relative;
  z-index: 1;
  padding: 0 36px;
  color: #fff;
}

.welcome-text h2 {
  font-size: 24px;
  font-weight: 600;
  margin: 0 0 8px;
}

.welcome-text p {
  font-size: 14px;
  margin: 0;
  opacity: 0.85;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  padding-left: 2px;
}

/* 快捷入口 */
.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.quick-card {
  background: #fff;
  border-radius: 12px;
  padding: 24px 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid #f0f0f0;
}

.quick-card:hover {
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.quick-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.quick-label {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.quick-desc {
  font-size: 12px;
  color: #909399;
  text-align: center;
}

/* 列表卡片 */
.list-card {
  border-radius: 10px;
}

.list-card :deep(.el-card__body) {
  padding: 12px 16px;
}

/* 就医须知 */
.notice-card {
  border-radius: 10px;
}

.notice-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
}

.notice-num {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #e8f0fe;
  color: #1a73e8;
  font-size: 15px;
  font-weight: 700;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.notice-content strong {
  font-size: 14px;
  color: #303133;
  display: block;
  margin-bottom: 4px;
}

.notice-content p {
  font-size: 13px;
  color: #909399;
  margin: 0;
  line-height: 1.5;
}

@media (max-width: 900px) {
  .quick-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

/* ========== 管理端图表样式 ========== */
.dashboard {
  height: calc(100vh - 100px);
  display: flex;
  flex-direction: column;
  gap: 16px;
  overflow: hidden;
}

.stat-row { flex-shrink: 0; }

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 18px 20px;
  border-radius: 12px;
  transition: box-shadow 0.2s;
}

.stat-card:hover { box-shadow: 0 4px 16px rgba(0, 0, 0, 0.06); }

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.stat-info { display: flex; flex-direction: column; gap: 4px; min-width: 0; }

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #1a1a2e;
  line-height: 1.2;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.stat-label { font-size: 13px; color: #8c8c8c; }

.chart-row { flex: 1; min-height: 0; }
.chart-row :deep(.el-col) { height: 100%; }

.chart-card {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  height: 100%;
  display: flex;
  flex-direction: column;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.chart-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  flex-shrink: 0;
  padding-bottom: 8px;
}

.chart { flex: 1; min-height: 0; width: 100%; }
</style>
