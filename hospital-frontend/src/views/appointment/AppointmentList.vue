<template>
  <!-- 挂号记录列表页面 - 查看和管理预约挂号记录 -->
  <div class="appointment-list">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">挂号记录列表</span>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <!-- 管理员可按患者信息搜索 -->
        <el-input
          v-if="isAdmin"
          v-model="queryParams.patientName"
          placeholder="请输入患者姓名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 医生姓名搜索 -->
        <el-input
          v-model="queryParams.doctorName"
          placeholder="请输入医生姓名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <!-- 科室筛选 -->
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
        <!-- 状态筛选 -->
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
          clearable
          style="width: 200px"
        >
          <el-option label="待就诊" :value="1" />
          <el-option label="就诊中" :value="2" />
          <el-option label="已完成" :value="3" />
          <el-option label="已取消" :value="0" />
        </el-select>
        <!-- 预约日期筛选 -->
        <el-date-picker
          v-model="queryParams.appointmentDate"
          type="date"
          placeholder="请选择预约日期"
          value-format="YYYY-MM-DD"
          style="width: 200px"
        />
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="预约编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="医生姓名" />
        <el-table-column prop="deptName" label="科室" />
        <el-table-column prop="appointmentDate" label="预约日期" />
        <el-table-column label="时段">
          <template #default="{ row }">
            {{ periodMap[row.timePeriod] || '未知' }}
          </template>
        </el-table-column>
        <el-table-column prop="queueNumber" label="排队号" />
        <el-table-column label="挂号费">
          <template #default="{ row }">
            ¥{{ row.registrationFee || 0 }}
          </template>
        </el-table-column>
        <!-- 状态列：使用不同颜色的标签 -->
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="statusTagType[row.status]">{{ statusMap[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="180">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <el-button
              v-if="row.status === 1"
              type="danger"
              link
              @click="handleCancel(row)"
            >
              取消预约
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

    <!-- 详情弹窗 -->
    <el-dialog v-model="detailVisible" title="预约详情" width="500px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="预约编号">{{ currentRow.id }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ currentRow.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生姓名">{{ currentRow.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ currentRow.deptName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ currentRow.appointmentDate }}</el-descriptions-item>
        <el-descriptions-item label="时段">{{ periodMap[currentRow.timePeriod] }}</el-descriptions-item>
        <el-descriptions-item label="排队号">{{ currentRow.queueNumber }}</el-descriptions-item>
        <el-descriptions-item label="挂号费">¥{{ currentRow.registrationFee || 0 }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType[currentRow.status]">{{ statusMap[currentRow.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(currentRow.createTime) }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 挂号记录列表页面
 * 支持多条件搜索、分页查看，患者角色自动过滤本人记录
 */
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { getAppointmentList, cancelAppointment } from '@/api/appointment'
import { getAllDepartments } from '@/api/department'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

/* 判断当前用户是否为管理员/非患者角色 */
const isAdmin = computed(() => {
  const roleKey = userStore.userInfo?.roleKey || ''
  return roleKey !== 'patient'
})

/* 时段映射 */
const periodMap = { 1: '上午', 2: '下午', 3: '全天' }

/* 状态映射及标签颜色 */
const statusMap = { 0: '已取消', 1: '待就诊', 2: '就诊中', 3: '已完成' }
const statusTagType = { 0: 'info', 1: 'warning', 2: '', 3: 'success' }

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  patientName: '',
  doctorName: '',
  deptId: '',
  status: '',
  appointmentDate: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)
const departmentList = ref([])

/* 详情弹窗 */
const detailVisible = ref(false)
const currentRow = ref({})

onMounted(() => {
  fetchDepartments()
  fetchData()
})

/* 获取科室列表用于下拉筛选 */
const fetchDepartments = async () => {
  try {
    const res = await getAllDepartments()
    departmentList.value = res.data || []
  } catch (e) {
    console.error('获取科室列表失败', e)
  }
}

/* 获取预约列表数据 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getAppointmentList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('获取挂号记录失败', e)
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
  queryParams.doctorName = ''
  queryParams.deptId = ''
  queryParams.status = ''
  queryParams.appointmentDate = ''
  queryParams.pageNum = 1
  fetchData()
}

/* 查看详情 */
const handleView = (row) => {
  currentRow.value = row
  detailVisible.value = true
}

/* 取消预约（仅待就诊状态可取消） */
const handleCancel = async (row) => {
  try {
    await ElMessageBox.confirm('确认取消该预约？取消后不可恢复。', '提示', {
      confirmButtonText: '确认取消',
      cancelButtonText: '返回',
      type: 'warning'
    })
    await cancelAppointment(row.id)
    ElMessage.success('预约已取消')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('取消预约失败', e)
    }
  }
}
</script>

<style scoped>
/* 页面容器 */
.appointment-list {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
}

.card-header .title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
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
