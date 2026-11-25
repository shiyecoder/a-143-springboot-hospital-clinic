<template>
  <!-- 处方管理页面 - 处方列表查看、新增处方、审核/发药操作 -->
  <div class="prescription-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">处方管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增处方
          </el-button>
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
        <el-input
          v-model="queryParams.doctorName"
          placeholder="请输入医生姓名"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
          clearable
          style="width: 200px"
        >
          <el-option label="待审核" :value="0" />
          <el-option label="已审核" :value="1" />
          <el-option label="已发药" :value="2" />
          <el-option label="已取消" :value="3" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </div>

      <!-- 处方列表表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="处方编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column prop="doctorName" label="医生姓名" />
        <el-table-column label="总金额">
          <template #default="{ row }">
            ¥{{ row.totalAmount || 0 }}
          </template>
        </el-table-column>
        <!-- 状态列 -->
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
        <el-table-column label="操作" min-width="260">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleView(row)">详情</el-button>
            <!-- 待审核时可审核 -->
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handleChangeStatus(row, 1, '审核')"
            >
              审核
            </el-button>
            <!-- 已审核时可发药 -->
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleChangeStatus(row, 2, '发药')"
            >
              发药
            </el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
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

    <!-- 处方详情弹窗 -->
    <el-dialog v-model="viewVisible" title="处方详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="处方编号">{{ detailData.id }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="statusTagType[detailData.status]">{{ statusMap[detailData.status] }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="患者姓名">{{ detailData.patientName }}</el-descriptions-item>
        <el-descriptions-item label="医生姓名">{{ detailData.doctorName }}</el-descriptions-item>
        <el-descriptions-item label="总金额" :span="2">
          <span class="fee-text">¥{{ detailData.totalAmount || 0 }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ formatDate(detailData.createTime) }}
        </el-descriptions-item>
      </el-descriptions>
      <!-- 处方明细列表 -->
      <div class="detail-title">处方药品明细</div>
      <el-table :data="detailData.details || detailData.items || []" border stripe style="width: 100%">
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="dosage" label="用法用量" />
        <el-table-column prop="quantity" label="数量" />
        <el-table-column label="单价">
          <template #default="{ row }">¥{{ row.unitPrice || 0 }}</template>
        </el-table-column>
        <el-table-column label="小计">
          <template #default="{ row }">¥{{ row.subtotal || (row.quantity * row.unitPrice) || 0 }}</template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 新增处方弹窗 -->
    <el-dialog
      v-model="addVisible"
      title="新增处方"
      width="850px"
      @closed="resetAddForm"
    >
      <el-form ref="addFormRef" :model="addForm" :rules="addFormRules" label-width="100px">
        <el-form-item label="患者" prop="patientId">
          <el-select
            v-model="addForm.patientId"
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
        <el-form-item label="就诊记录ID" prop="recordId">
          <el-input v-model="addForm.recordId" placeholder="关联就诊记录ID（可选）" />
        </el-form-item>
      </el-form>

      <!-- 药品明细动态行 -->
      <div class="medicine-section">
        <div class="medicine-header">
          <span class="medicine-title">处方药品</span>
          <el-button type="primary" size="small" @click="addMedicineRow">
            <el-icon><Plus /></el-icon>添加药品
          </el-button>
        </div>
        <el-table :data="medicineItems" border stripe style="width: 100%">
          <el-table-column label="药品" min-width="200">
            <template #default="{ row, $index }">
              <el-select
                v-model="row.medicineId"
                placeholder="请选择药品"
                filterable
                style="width: 100%"
                @change="(val) => onMedicineChange(val, $index)"
              >
                <el-option
                  v-for="m in allMedicineList"
                  :key="m.id"
                  :label="`${m.medicineName}（${m.specification || ''}）`"
                  :value="m.id"
                />
              </el-select>
            </template>
          </el-table-column>
          <el-table-column label="单价" width="100">
            <template #default="{ row }">¥{{ row.unitPrice || 0 }}</template>
          </el-table-column>
          <el-table-column label="数量" width="120">
            <template #default="{ row, $index }">
              <el-input-number
                v-model="row.quantity"
                :min="1"
                size="small"
                @change="calcSubtotal($index)"
              />
            </template>
          </el-table-column>
          <el-table-column label="用法用量" min-width="160">
            <template #default="{ row }">
              <el-input v-model="row.dosage" placeholder="如：每日3次，每次1片" size="small" />
            </template>
          </el-table-column>
          <el-table-column label="小计" width="100">
            <template #default="{ row }">¥{{ row.subtotal || 0 }}</template>
          </el-table-column>
          <el-table-column label="操作" width="80">
            <template #default="{ $index }">
              <el-button type="danger" link @click="removeMedicineRow($index)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <!-- 合计金额 -->
        <div class="total-amount">
          合计金额：<span class="fee-text">¥{{ totalAmount }}</span>
        </div>
      </div>

      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="submitAddForm">提交处方</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 处方管理页面
 * 支持处方列表查看、新增处方（含动态药品明细）、审核/发药状态流转
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import {
  getPrescriptionList,
  getPrescriptionById,
  addPrescription,
  updatePrescriptionStatus,
  deletePrescription
} from '@/api/prescription'
import { getAllMedicines } from '@/api/medicine'
import { getUserList } from '@/api/user'

const route = useRoute()

/* 状态映射及颜色 */
const statusMap = { 0: '待审核', 1: '已审核', 2: '已发药', 3: '已取消' }
const statusTagType = { 0: 'warning', 1: '', 2: 'success', 3: 'info' }

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  patientName: '',
  doctorName: '',
  status: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/* 详情弹窗 */
const viewVisible = ref(false)
const detailData = ref({})

/* 新增弹窗 */
const addVisible = ref(false)
const submitLoading = ref(false)
const addFormRef = ref(null)

/* 下拉选项 */
const patientList = ref([])
const allMedicineList = ref([])

/* 新增表单基础数据 */
const addForm = reactive({
  patientId: '',
  recordId: ''
})

const addFormRules = {
  patientId: [{ required: true, message: '请选择患者', trigger: 'change' }]
}

/* 药品明细动态行 */
const medicineItems = ref([])

/* 自动计算合计金额 */
const totalAmount = computed(() => {
  return medicineItems.value.reduce((sum, item) => sum + (item.subtotal || 0), 0).toFixed(2)
})

onMounted(() => {
  fetchMedicines()
  fetchPatients()
  fetchData()
  /* 如果从就诊记录跳转过来带了参数，自动打开新增弹窗 */
  if (route.query.medicalRecordId) {
    addForm.recordId = route.query.medicalRecordId
    addForm.patientId = route.query.patientId ? Number(route.query.patientId) : ''
    addVisible.value = true
  }
})

/* 获取所有药品列表 */
const fetchMedicines = async () => {
  try {
    const res = await getAllMedicines()
    allMedicineList.value = res.data || []
  } catch (e) {
    console.error('获取药品列表失败', e)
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

/* 获取处方列表 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getPrescriptionList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('获取处方列表失败', e)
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
  queryParams.doctorName = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

/* 查看处方详情 */
const handleView = async (row) => {
  try {
    const res = await getPrescriptionById(row.id)
    detailData.value = res.data || row
    viewVisible.value = true
  } catch (e) {
    /* 获取详情失败时直接使用列表数据 */
    detailData.value = row
    viewVisible.value = true
  }
}

/* 修改处方状态（审核/发药） */
const handleChangeStatus = async (row, newStatus, actionLabel) => {
  try {
    await ElMessageBox.confirm(`确认${actionLabel}该处方？`, '操作确认', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    await updatePrescriptionStatus({ id: row.id, status: newStatus })
    ElMessage.success(`${actionLabel}成功`)
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error(`${actionLabel}操作失败`, e)
    }
  }
}

/* 删除处方 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该处方？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deletePrescription(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除处方失败', e)
    }
  }
}

/* 打开新增处方弹窗 */
const handleAdd = () => {
  addVisible.value = true
}

/* 添加药品行 */
const addMedicineRow = () => {
  medicineItems.value.push({
    medicineId: '',
    medicineName: '',
    unitPrice: 0,
    quantity: 1,
    dosage: '',
    subtotal: 0
  })
}

/* 移除药品行 */
const removeMedicineRow = (index) => {
  medicineItems.value.splice(index, 1)
}

/* 选择药品时自动填充单价并计算小计 */
const onMedicineChange = (medicineId, index) => {
  const medicine = allMedicineList.value.find(m => m.id === medicineId)
  if (medicine) {
    medicineItems.value[index].medicineName = medicine.medicineName
    medicineItems.value[index].unitPrice = medicine.price || 0
    calcSubtotal(index)
  }
}

/* 计算单行小计 */
const calcSubtotal = (index) => {
  const item = medicineItems.value[index]
  item.subtotal = Number(((item.unitPrice || 0) * (item.quantity || 0)).toFixed(2))
}

/* 提交新增处方 */
const submitAddForm = async () => {
  try {
    await addFormRef.value.validate()
    if (medicineItems.value.length === 0) {
      ElMessage.warning('请至少添加一种药品')
      return
    }
    /* 校验药品是否都已选择 */
    const hasEmpty = medicineItems.value.some(item => !item.medicineId)
    if (hasEmpty) {
      ElMessage.warning('请确保所有药品行都已选择药品')
      return
    }
    submitLoading.value = true
    const data = {
      patientId: addForm.patientId,
      recordId: addForm.recordId || null,
      totalAmount: Number(totalAmount.value),
      details: medicineItems.value.map(item => ({
        medicineId: item.medicineId,
        medicineName: item.medicineName,
        unitPrice: item.unitPrice,
        quantity: item.quantity,
        dosage: item.dosage,
        subtotal: item.subtotal
      }))
    }
    await addPrescription(data)
    ElMessage.success('处方提交成功')
    addVisible.value = false
    fetchData()
  } catch (e) {
    if (e !== false) {
      console.error('提交处方失败', e)
    }
  } finally {
    submitLoading.value = false
  }
}

/* 重置新增表单 */
const resetAddForm = () => {
  addForm.patientId = ''
  addForm.recordId = ''
  medicineItems.value = []
  addFormRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.prescription-manage {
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

/* 处方详情药品标题 */
.detail-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin: 16px 0 10px;
  padding-left: 10px;
  border-left: 3px solid #409EFF;
}

/* 药品明细区域 */
.medicine-section {
  margin-top: 16px;
  padding: 0 10px;
}

.medicine-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.medicine-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

/* 合计金额 */
.total-amount {
  text-align: right;
  padding: 12px 0;
  font-size: 15px;
  color: #303133;
}

.fee-text {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}
</style>
