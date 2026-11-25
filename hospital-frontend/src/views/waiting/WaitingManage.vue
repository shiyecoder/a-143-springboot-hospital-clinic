<template>
  <!-- 候诊管理页面 - 管理候诊队列，支持叫号和完成操作 -->
  <div class="waiting-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">候诊管理</span>
          <span class="sub-title">（自动刷新中 · 每30秒更新）</span>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="queryParams.patientName"
          placeholder="请输入患者姓名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="queryParams.deptId"
          placeholder="请选择科室"
          clearable
          style="width: 200px"
        >
          <el-option
            v-for="dept in departmentList"
            :key="dept.id"
            :label="dept.deptName"
            :value="dept.id"
          />
        </el-select>
        <el-date-picker
          v-model="queryParams.appointmentDate"
          type="date"
          placeholder="按预约日期筛选"
          value-format="YYYY-MM-DD"
          clearable
          style="width: 200px"
        />
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
        <el-button type="success" @click="fetchData">
          <el-icon><Refresh /></el-icon>手动刷新
        </el-button>
      </div>

      <!-- 候诊数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="queueNumber" label="排队号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="医生姓名" />
        <el-table-column prop="deptName" label="科室" />
        <el-table-column prop="appointmentDate" label="预约日期" />
        <el-table-column label="时段">
          <template #default="{ row }">
            {{ periodMap[row.timePeriod] || '未知' }}
          </template>
        </el-table-column>
        <!-- 状态列 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType[row.status]">{{ statusMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <!-- 待就诊 -> 叫号（变为就诊中） -->
            <el-button
              v-if="row.status === 1"
              type="primary"
              link
              @click="handleCallNumber(row)"
            >
              叫号
            </el-button>
            <!-- 就诊中 -> 完成就诊（变为已完成） -->
            <el-button
              v-if="row.status === 2"
              type="success"
              link
              @click="handleFinish(row)"
            >
              完成就诊
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrap">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="fetchData"
          @current-change="fetchData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 候诊管理页面
 * 展示今日候诊列表，支持叫号和完成就诊操作
 * 每30秒自动刷新候诊队列数据
 */
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { getAppointmentList, updateAppointmentStatus } from '@/api/appointment'
import { getAllDepartments } from '@/api/department'

/* 时段映射 */
const periodMap = { 1: '上午', 2: '下午', 3: '全天' }

/* 状态映射及标签颜色 */
const statusMap = { 0: '已取消', 1: '待就诊', 2: '就诊中', 3: '已完成' }
const statusTagType = { 0: 'info', 1: 'warning', 2: '', 3: 'success' }

/* 查询参数：显示所有待就诊和就诊中的记录（不限日期，避免遗漏历史挂号） */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 20,
  patientName: '',
  deptId: '',
  appointmentDate: '',
  status: null
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const departmentList = ref([])

/* 自动刷新定时器 */
let refreshTimer = null

onMounted(() => {
  fetchDepartments()
  fetchData()
  /* 每30秒自动刷新 */
  refreshTimer = setInterval(fetchData, 30000)
})

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer)
    refreshTimer = null
  }
})

/* 获取科室列表 */
const fetchDepartments = async () => {
  try {
    const res = await getAllDepartments()
    departmentList.value = res.data || []
  } catch (e) {
    console.error('获取科室列表失败', e)
  }
}

/* 获取候诊列表数据 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAppointmentList(queryParams)
    /* 前端过滤只显示待就诊和就诊中的记录 */
    const allRecords = res.data.list || []
    tableData.value = allRecords.filter(r => r.status === 1 || r.status === 2)
    total.value = res.data.total || 0
  } catch (e) {
    console.error('获取候诊列表失败', e)
  } finally {
    loading.value = false
  }
}

/* 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  fetchData()
}

/* 重置搜索条件 */
const resetSearch = () => {
  queryParams.patientName = ''
  queryParams.deptId = ''
  queryParams.appointmentDate = ''
  queryParams.pageNum = 1
  fetchData()
}

/* 叫号操作：将状态改为就诊中(2) */
const handleCallNumber = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认叫号：排队号 ${row.queueNumber}，患者 ${row.patientName}？`,
      '叫号确认',
      { confirmButtonText: '确认叫号', cancelButtonText: '取消', type: 'info' }
    )
    await updateAppointmentStatus({ id: row.id, status: 2 })
    ElMessage.success(`叫号成功：${row.patientName}（排队号 ${row.queueNumber}）`)
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('叫号操作失败', e)
    }
  }
}

/* 完成就诊操作：将状态改为已完成(3) */
const handleFinish = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认完成就诊：患者 ${row.patientName}？`,
      '完成确认',
      { confirmButtonText: '确认完成', cancelButtonText: '取消', type: 'success' }
    )
    await updateAppointmentStatus({ id: row.id, status: 3 })
    ElMessage.success('就诊已完成')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('完成就诊操作失败', e)
    }
  }
}
</script>

<style scoped>
/* 页面容器 */
.waiting-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-header .title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.card-header .sub-title {
  font-size: 13px;
  color: #909399;
}

/* 搜索栏 */
.search-bar {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 20px;
  align-items: center;
}

/* 分页容器 */
.pagination-wrap {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
