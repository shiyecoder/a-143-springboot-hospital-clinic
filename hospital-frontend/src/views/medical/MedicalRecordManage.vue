<template>
  <!-- 就诊记录管理页面 - 查看、新增、编辑就诊记录及开处方 -->
  <div class="medical-record-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">就诊记录管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增记录
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <!-- 患者筛选 -->
        <el-input
          v-model="queryParams.patientName"
          placeholder="请输入患者姓名"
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
        <!-- 医生筛选 -->
        <el-select
          v-model="queryParams.doctorId"
          placeholder="请选择医生"
          clearable
          filterable
          style="width: 200px"
        >
          <el-option
            v-for="doc in doctorList"
            :key="doc.id"
            :label="doc.name"
            :value="doc.id"
          />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </div>

      <!-- 数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="记录编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="医生姓名" />
        <el-table-column prop="deptName" label="科室" />
        <el-table-column prop="chiefComplaint" label="主诉" show-overflow-tooltip />
        <el-table-column prop="diagnosis" label="诊断结果" show-overflow-tooltip />
        <el-table-column label="就诊日期">
          <template #default="{ row }">
            {{ formatDate(row.visitDate || row.createTime, 'YYYY-MM-DD') }}
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '正常' : '作废' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="260">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">查看</el-button>
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
            <el-button type="success" link @click="handlePrescription(row)">开处方</el-button>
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

    <!-- 查看详情弹窗 -->
    <el-dialog v-model="viewVisible" title="就诊记录详情" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="记录编号">{{ currentRow.id }}</el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ currentRow.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生姓名">{{ currentRow.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="科室">{{ currentRow.deptName }}</el-descriptions-item>
        <el-descriptions-item label="主诉">{{ currentRow.chiefComplaint }}</el-descriptions-item>
        <el-descriptions-item label="诊断结果">{{ currentRow.diagnosis }}</el-descriptions-item>
        <el-descriptions-item label="治疗方案">{{ currentRow.treatmentPlan }}</el-descriptions-item>
        <el-descriptions-item label="医嘱">{{ currentRow.doctorAdvice }}</el-descriptions-item>
        <el-descriptions-item label="就诊日期">
          {{ formatDate(currentRow.visitDate || currentRow.createTime, 'YYYY-MM-DD') }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEdit ? '编辑就诊记录' : '新增就诊记录'"
      width="650px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="患者" prop="patientId">
          <el-select
            v-model="formData.patientId"
            placeholder="请选择患者"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="p in patientList"
              :key="p.id"
              :label="p.realName || p.username"
              :value="p.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="科室" prop="deptId">
          <el-select
            v-model="formData.deptId"
            placeholder="请选择科室"
            style="width: 100%"
            @change="onDeptChange"
          >
            <el-option
              v-for="dept in departmentList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="医生" prop="doctorId">
          <el-select
            v-model="formData.doctorId"
            placeholder="请选择医生"
            filterable
            style="width: 100%"
          >
            <el-option
              v-for="doc in formDoctorList"
              :key="doc.id"
            :label="doc.name"
            :value="doc.id"
          />
        </el-select>
        </el-form-item>
        <el-form-item label="主诉" prop="chiefComplaint">
          <el-input
            v-model="formData.chiefComplaint"
            type="textarea"
            :rows="3"
            placeholder="请输入患者主诉"
          />
        </el-form-item>
        <el-form-item label="诊断结果" prop="diagnosis">
          <el-input
            v-model="formData.diagnosis"
            type="textarea"
            :rows="3"
            placeholder="请输入诊断结果"
          />
        </el-form-item>
        <el-form-item label="治疗方案" prop="treatmentPlan">
          <el-input
            v-model="formData.treatmentPlan"
            type="textarea"
            :rows="3"
            placeholder="请输入治疗方案"
          />
        </el-form-item>
        <el-form-item label="医嘱" prop="doctorAdvice">
          <el-input
            v-model="formData.doctorAdvice"
            type="textarea"
            :rows="3"
            placeholder="请输入医嘱建议"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="formVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitForm">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 就诊记录管理页面
 * 提供就诊记录的增删改查，并可跳转到处方管理开处方
 */
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import {
  getMedicalRecordList,
  addMedicalRecord,
  updateMedicalRecord,
  deleteMedicalRecord
} from '@/api/medicalRecord'
import { getAllDepartments } from '@/api/department'
import { getAllDoctors, getDoctorsByDept } from '@/api/doctor'
import { getUserList } from '@/api/user'

const router = useRouter()

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  patientName: '',
  deptId: '',
  doctorId: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/* 下拉选项数据 */
const departmentList = ref([])
const doctorList = ref([])
const patientList = ref([])
/* 表单中根据所选科室动态加载的医生列表 */
const formDoctorList = ref([])

/* 弹窗控制 */
const viewVisible = ref(false)
const formVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const currentRow = ref({})

/* 表单数据 */
const formRef = ref(null)
const formData = reactive({
  id: null,
  patientId: '',
  deptId: '',
  doctorId: '',
  chiefComplaint: '',
  diagnosis: '',
  treatmentPlan: '',
  doctorAdvice: ''
})

/* 表单校验规则 */
const formRules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }],
  deptId: [{ required: true, message: '请选择科室', trigger: 'change' }],
  doctorId: [{ required: true, message: '请选择医生', trigger: 'change' }],
  chiefComplaint: [{ required: true, message: '请输入主诉', trigger: 'blur' }],
  diagnosis: [{ required: true, message: '请输入诊断结果', trigger: 'blur' }]
}

onMounted(() => {
  fetchDepartments()
  fetchDoctors()
  fetchPatients()
  fetchData()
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

/* 获取所有医生 */
const fetchDoctors = async () => {
  try {
    const res = await getAllDoctors()
    doctorList.value = res.data.list || res.data || []
  } catch (e) {
    console.error('获取医生列表失败', e)
  }
}

/* 获取患者列表 */
const fetchPatients = async () => {
  try {
    const res = await getUserList({ roleKey: 'patient', pageSize: 1000 })
    patientList.value = res.data.list || res.data || []
  } catch (e) {
    console.error('获取患者列表失败', e)
  }
}

/* 表单中科室变更时加载对应医生 */
const onDeptChange = async (deptId) => {
  formData.doctorId = ''
  if (!deptId) {
    formDoctorList.value = []
    return
  }
  try {
    const res = await getDoctorsByDept(deptId)
    formDoctorList.value = res.data || []
  } catch (e) {
    console.error('获取科室医生失败', e)
  }
}

/* 获取就诊记录数据 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMedicalRecordList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('获取就诊记录失败', e)
  } finally {
    loading.value = false
  }
}

/* 搜索 */
const handleSearch = () => {
  queryParams.pageNum = 1
  fetchData()
}

/* 重置搜索 */
const resetSearch = () => {
  queryParams.patientName = ''
  queryParams.deptId = ''
  queryParams.doctorId = ''
  queryParams.pageNum = 1
  fetchData()
}

/* 查看详情 */
const handleView = (row) => {
  currentRow.value = row
  viewVisible.value = true
}

/* 新增 */
const handleAdd = () => {
  isEdit.value = false
  formVisible.value = true
}

/* 编辑 */
const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    patientId: row.patientId,
    deptId: row.deptId,
    doctorId: row.doctorId,
    chiefComplaint: row.chiefComplaint,
    diagnosis: row.diagnosis,
    treatmentPlan: row.treatmentPlan,
    doctorAdvice: row.doctorAdvice
  })
  /* 加载对应科室的医生 */
  if (row.deptId) {
    onDeptChange(row.deptId)
  }
  formVisible.value = true
}

/* 删除 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该就诊记录？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMedicalRecord(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}

/* 开处方 - 跳转到处方管理页面 */
const handlePrescription = (row) => {
  router.push({
    path: '/prescription',
    query: {
      medicalRecordId: row.id,
      patientId: row.patientId,
      patientName: row.patientName,
      doctorId: row.doctorId
    }
  })
}

/* 提交表单 */
const submitForm = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    if (isEdit.value) {
      await updateMedicalRecord(formData)
      ElMessage.success('更新成功')
    } else {
      await addMedicalRecord(formData)
      ElMessage.success('新增成功')
    }
    formVisible.value = false
    fetchData()
  } catch (e) {
    if (e !== false) {
      console.error('提交失败', e)
    }
  } finally {
    submitLoading.value = false
  }
}

/* 重置表单 */
const resetForm = () => {
  formData.id = null
  formData.patientId = ''
  formData.deptId = ''
  formData.doctorId = ''
  formData.chiefComplaint = ''
  formData.diagnosis = ''
  formData.treatmentPlan = ''
  formData.doctorAdvice = ''
  formDoctorList.value = []
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.medical-record-manage {
  padding: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
