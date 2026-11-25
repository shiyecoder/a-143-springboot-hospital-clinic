<template>
  <!-- 排班管理页面 -->
  <div class="schedule-manage">
    <el-card shadow="hover">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams" class="search-form">
          <!-- 医生筛选 -->
          <el-form-item label="医生">
            <el-select
              v-model="queryParams.doctorId"
              placeholder="请选择医生"
              clearable
              filterable
              style="width: 200px"
            >
              <el-option
                v-for="doctor in doctorList"
                :key="doctor.id"
                :label="doctor.name"
                :value="doctor.id"
              />
            </el-select>
          </el-form-item>
          <!-- 排班日期筛选 -->
          <el-form-item label="排班日期">
            <el-date-picker
              v-model="queryParams.scheduleDate"
              type="date"
              placeholder="请选择日期"
              value-format="YYYY-MM-DD"
              style="width: 200px"
            />
          </el-form-item>
          <!-- 时段筛选 -->
          <el-form-item label="时段">
            <el-select
              v-model="queryParams.timePeriod"
              placeholder="请选择时段"
              clearable
              style="width: 200px"
            >
              <el-option label="上午" :value="1" />
              <el-option label="下午" :value="2" />
              <el-option label="全天" :value="3" />
            </el-select>
          </el-form-item>
          <!-- 搜索和重置按钮 -->
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>重置
            </el-button>
          </el-form-item>
        </el-form>
        <!-- 新增按钮 -->
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>新增排班
        </el-button>
      </div>

      <!-- 排班数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column prop="doctorName" label="医生姓名" min-width="100" />
        <el-table-column prop="deptName" label="科室" min-width="100" />
        <!-- 排班日期 -->
        <el-table-column label="排班日期" min-width="120">
          <template #default="{ row }">
            {{ formatDate(row.scheduleDate, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <!-- 时段列：数字转文字 -->
        <el-table-column label="时段" min-width="80">
          <template #default="{ row }">
            <el-tag :type="getTimePeriodType(row.timePeriod)">
              {{ getTimePeriodLabel(row.timePeriod) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="maxPatients" label="最大接诊数" min-width="100" />
        <el-table-column prop="currentPatients" label="已预约数" min-width="90" />
        <!-- 状态标签 -->
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '停诊' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页组件 -->
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑排班对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <!-- 医生选择 -->
        <el-form-item label="医生" prop="doctorId">
          <el-select
            v-model="formData.doctorId"
            placeholder="请选择医生"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="doctor in doctorList"
              :key="doctor.id"
              :label="doctor.name"
              :value="doctor.id"
            />
          </el-select>
        </el-form-item>
        <!-- 排班日期 -->
        <el-form-item label="排班日期" prop="scheduleDate">
          <el-date-picker
            v-model="formData.scheduleDate"
            type="date"
            placeholder="请选择排班日期"
            value-format="YYYY-MM-DD"
            style="width: 100%"
          />
        </el-form-item>
        <!-- 时段选择 -->
        <el-form-item label="时段" prop="timePeriod">
          <el-select v-model="formData.timePeriod" placeholder="请选择时段" style="width: 100%">
            <el-option label="上午" :value="1" />
            <el-option label="下午" :value="2" />
            <el-option label="全天" :value="3" />
          </el-select>
        </el-form-item>
        <!-- 最大接诊数 -->
        <el-form-item label="最大接诊数" prop="maxPatients">
          <el-input-number v-model="formData.maxPatients" :min="1" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="formData.status"
            :active-value="1"
            :inactive-value="0"
            active-text="正常"
            inactive-text="停诊"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 排班管理页面
 * 功能：排班列表查询、新增、编辑、删除
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getScheduleList, addSchedule, updateSchedule, deleteSchedule } from '@/api/schedule'
import { getAllDoctors } from '@/api/doctor'
import { formatDate } from '@/utils/date'

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  doctorId: '',
  scheduleDate: '',
  timePeriod: ''
})
const total = ref(0)
const loading = ref(false)
const tableData = ref([])

/* ==================== 医生列表（下拉选择用） ==================== */
const doctorList = ref([])

/* ==================== 对话框相关 ==================== */
const dialogVisible = ref(false)
const dialogTitle = ref('新增排班')
const formRef = ref(null)
const formData = reactive({
  id: null,
  doctorId: '',
  scheduleDate: '',
  timePeriod: '',
  maxPatients: 30,
  status: 1
})

/* 表单校验规则 */
const formRules = {
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  scheduleDate: [{ required: true, message: '请选择排班日期', trigger: 'change' }],
  timePeriod: [{ required: true, message: '请选择时段', trigger: 'change' }],
  maxPatients: [{ required: true, message: '请输入最大接诊数', trigger: 'blur' }]
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
  loadDoctors()
})

/** 加载排班列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getScheduleList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载排班列表失败:', error)
    ElMessage.error('加载排班列表失败')
  } finally {
    loading.value = false
  }
}

/** 加载所有医生（下拉选择用） */
async function loadDoctors() {
  try {
    const res = await getAllDoctors()
    doctorList.value = res.data.list || res.data || []
  } catch (error) {
    console.error('加载医生列表失败:', error)
  }
}

/* ==================== 搜索与分页 ==================== */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

function handleReset() {
  queryParams.doctorId = ''
  queryParams.scheduleDate = ''
  queryParams.timePeriod = ''
  queryParams.pageNum = 1
  loadData()
}

function handleSizeChange(size) {
  queryParams.pageSize = size
  queryParams.pageNum = 1
  loadData()
}

function handleCurrentChange(page) {
  queryParams.pageNum = page
  loadData()
}

/* ==================== 新增/编辑/删除 ==================== */
function handleAdd() {
  dialogTitle.value = '新增排班'
  resetFormData()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑排班'
  Object.assign(formData, {
    id: row.id,
    doctorId: row.doctorId,
    scheduleDate: row.scheduleDate,
    timePeriod: row.timePeriod,
    maxPatients: row.maxPatients,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateSchedule({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addSchedule({ ...formData })
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

function handleDelete(row) {
  ElMessageBox.confirm(`确定要删除该排班记录吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteSchedule(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除排班失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/* ==================== 辅助方法 ==================== */
/**
 * 获取时段显示文字
 * @param {number} timePeriod - 时段编号（1=上午 2=下午 3=全天）
 */
function getTimePeriodLabel(timePeriod) {
  const map = { 1: '上午', 2: '下午', 3: '全天' }
  return map[timePeriod] || '未知'
}

/** 获取时段标签类型（用于不同颜色显示） */
function getTimePeriodType(timePeriod) {
  const map = { 1: 'primary', 2: 'success', 3: 'warning' }
  return map[timePeriod] || 'info'
}

function resetFormData() {
  Object.assign(formData, {
    id: null,
    doctorId: '',
    scheduleDate: '',
    timePeriod: '',
    maxPatients: 30,
    status: 1
  })
}

function resetForm() {
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.schedule-manage {
  padding: 0;
}

/* 搜索栏样式 */
.search-bar {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 16px;
  flex-wrap: wrap;
  gap: 10px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 0;
}

/* 分页容器 */
.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>
