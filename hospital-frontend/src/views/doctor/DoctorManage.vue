<template>
  <!-- 医生管理页面 -->
  <div class="doctor-manage">
    <el-card shadow="hover">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams" class="search-form">
          <!-- 姓名搜索 -->
          <el-form-item label="姓名">
            <el-input
              v-model="queryParams.name"
              placeholder="请输入医生姓名"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <!-- 科室筛选 -->
          <el-form-item label="科室">
            <el-select
              v-model="queryParams.deptId"
              placeholder="请选择科室"
              clearable
              style="width: 200px"
            >
              <el-option
                v-for="dept in deptList"
                :key="dept.id"
                :label="dept.deptName"
                :value="dept.id"
              />
            </el-select>
          </el-form-item>
          <!-- 职称筛选 -->
          <el-form-item label="职称">
            <el-select
              v-model="queryParams.title"
              placeholder="请选择职称"
              clearable
              style="width: 200px"
            >
              <el-option label="主任医师" value="主任医师" />
              <el-option label="副主任医师" value="副主任医师" />
              <el-option label="主治医师" value="主治医师" />
              <el-option label="住院医师" value="住院医师" />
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
          <el-icon><Plus /></el-icon>新增医生
        </el-button>
      </div>

      <!-- 医生数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column prop="name" label="姓名" min-width="80" />
        <!-- 性别列 -->
        <el-table-column label="性别" min-width="60">
          <template #default="{ row }">
            {{ row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="科室" min-width="100" />
        <el-table-column prop="title" label="职称" min-width="100" />
        <el-table-column prop="specialty" label="专长" min-width="150" show-overflow-tooltip />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <!-- 出诊费列 -->
        <el-table-column label="出诊费" min-width="80">
          <template #default="{ row }">
            ¥{{ row.consultationFee }}
          </template>
        </el-table-column>
        <!-- 状态标签 -->
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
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

    <!-- 新增/编辑医生对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="85px"
      >
        <!-- 姓名 -->
        <el-form-item label="姓名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入医生姓名" />
        </el-form-item>
        <!-- 性别 -->
        <el-form-item label="性别" prop="gender">
          <el-radio-group v-model="formData.gender">
            <el-radio :label="1">男</el-radio>
            <el-radio :label="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 所属科室 -->
        <el-form-item label="所属科室" prop="deptId">
          <el-select v-model="formData.deptId" placeholder="请选择科室" style="width: 100%">
            <el-option
              v-for="dept in deptList"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </el-form-item>
        <!-- 职称 -->
        <el-form-item label="职称" prop="title">
          <el-select v-model="formData.title" placeholder="请选择职称" style="width: 100%">
            <el-option label="主任医师" value="主任医师" />
            <el-option label="副主任医师" value="副主任医师" />
            <el-option label="主治医师" value="主治医师" />
            <el-option label="住院医师" value="住院医师" />
          </el-select>
        </el-form-item>
        <!-- 专长 -->
        <el-form-item label="专长" prop="specialty">
          <el-input v-model="formData.specialty" placeholder="请输入医生专长" />
        </el-form-item>
        <!-- 个人简介 -->
        <el-form-item label="个人简介" prop="introduction">
          <el-input
            v-model="formData.introduction"
            type="textarea"
            :rows="3"
            placeholder="请输入个人简介"
          />
        </el-form-item>
        <!-- 照片上传 -->
        <el-form-item label="照片" prop="photo">
          <el-upload
            :action="'/api/file/upload'"
            :headers="{ Authorization: token }"
            :on-success="handleUploadSuccess"
            :show-file-list="false"
          >
            <img v-if="formData.photo" :src="getImageUrl(formData.photo)" class="upload-preview" />
            <el-button v-else type="primary" plain>
              <el-icon><Upload /></el-icon>上传照片
            </el-button>
          </el-upload>
        </el-form-item>
        <!-- 联系电话 -->
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <!-- 出诊费 -->
        <el-form-item label="出诊费" prop="consultationFee">
          <el-input-number v-model="formData.consultationFee" :min="0" :precision="2" />
        </el-form-item>
        <!-- 状态 -->
        <el-form-item label="状态" prop="status">
          <el-switch
            v-model="formData.status"
            :active-value="1"
            :inactive-value="0"
            active-text="正常"
            inactive-text="禁用"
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
 * 医生管理页面
 * 功能：医生列表查询、新增、编辑、删除、照片上传
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Upload } from '@element-plus/icons-vue'
import { getDoctorList, addDoctor, updateDoctor, deleteDoctor } from '@/api/doctor'
import { getAllDepartments } from '@/api/department'
import { formatDate } from '@/utils/date'

/* ==================== 鉴权Token（用于文件上传） ==================== */
const token = localStorage.getItem('token')

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  name: '',
  deptId: '',
  title: ''
})
const total = ref(0)
const loading = ref(false)
const tableData = ref([])

/* ==================== 科室列表（下拉选择用） ==================== */
const deptList = ref([])

/* ==================== 对话框相关 ==================== */
const dialogVisible = ref(false)
const dialogTitle = ref('新增医生')
const formRef = ref(null)
const formData = reactive({
  id: null,
  name: '',
  gender: 1,
  deptId: '',
  title: '',
  specialty: '',
  introduction: '',
  photo: '',
  phone: '',
  consultationFee: 0,
  status: 1
})

/* 表单校验规则 */
const formRules = {
  name: [{ required: true, message: '请输入医生姓名', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属科室', trigger: 'change' }],
  title: [{ required: true, message: '请选择职称', trigger: 'change' }]
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
  loadDepartments()
})

/** 加载医生列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getDoctorList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载医生列表失败:', error)
    ElMessage.error('加载医生列表失败')
  } finally {
    loading.value = false
  }
}

/** 加载所有科室（下拉选择用） */
async function loadDepartments() {
  try {
    const res = await getAllDepartments()
    deptList.value = res.data || []
  } catch (error) {
    console.error('加载科室列表失败:', error)
  }
}

/* ==================== 搜索与分页 ==================== */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

function handleReset() {
  queryParams.name = ''
  queryParams.deptId = ''
  queryParams.title = ''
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
  dialogTitle.value = '新增医生'
  resetFormData()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑医生'
  Object.assign(formData, {
    id: row.id,
    name: row.name,
    gender: row.gender,
    deptId: row.deptId,
    title: row.title,
    specialty: row.specialty,
    introduction: row.introduction,
    photo: row.photo,
    phone: row.phone,
    consultationFee: row.consultationFee,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateDoctor({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addDoctor({ ...formData })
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
  ElMessageBox.confirm(`确定要删除医生 "${row.name}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteDoctor(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除医生失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/* ==================== 文件上传 ==================== */
/** 上传成功回调 */
function handleUploadSuccess(response) {
  if (response.code === 200) {
    formData.photo = response.data
    ElMessage.success('上传成功')
  } else {
    ElMessage.error('上传失败')
  }
}

/** 拼接图片完整URL用于预览 */
function getImageUrl(path) {
  if (!path) return ''
  return `http://localhost:8083/files/${path}`
}

/* ==================== 辅助方法 ==================== */
function resetFormData() {
  Object.assign(formData, {
    id: null,
    name: '',
    gender: 1,
    deptId: '',
    title: '',
    specialty: '',
    introduction: '',
    photo: '',
    phone: '',
    consultationFee: 0,
    status: 1
  })
}

function resetForm() {
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.doctor-manage {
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

/* 上传图片预览 */
.upload-preview {
  width: 120px;
  height: 120px;
  object-fit: cover;
  border-radius: 6px;
  border: 1px solid #dcdfe6;
}
</style>
