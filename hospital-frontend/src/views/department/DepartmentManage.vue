<template>
  <!-- 科室管理页面 -->
  <div class="department-manage">
    <el-card shadow="hover">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams" class="search-form">
          <!-- 科室名称搜索 -->
          <el-form-item label="科室名称">
            <el-input
              v-model="queryParams.deptName"
              placeholder="请输入科室名称"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
          <!-- 状态筛选 -->
          <el-form-item label="状态">
            <el-select
              v-model="queryParams.status"
              placeholder="请选择状态"
              clearable
              style="width: 200px"
            >
              <el-option label="正常" :value="1" />
              <el-option label="禁用" :value="0" />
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
          <el-icon><Plus /></el-icon>新增科室
        </el-button>
      </div>

      <!-- 科室数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column prop="deptName" label="科室名称" min-width="120" />
        <el-table-column prop="deptCode" label="科室编码" min-width="100" />
        <el-table-column prop="location" label="位置" min-width="120" show-overflow-tooltip />
        <el-table-column prop="leader" label="负责人" min-width="100" />
        <el-table-column prop="phone" label="联系电话" min-width="120" />
        <!-- 状态标签 -->
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 创建时间 -->
        <el-table-column label="创建时间" min-width="160">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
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

    <!-- 新增/编辑科室对话框 -->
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
        <!-- 科室名称 -->
        <el-form-item label="科室名称" prop="deptName">
          <el-input v-model="formData.deptName" placeholder="请输入科室名称" />
        </el-form-item>
        <!-- 科室编码 -->
        <el-form-item label="科室编码" prop="deptCode">
          <el-input v-model="formData.deptCode" placeholder="请输入科室编码" />
        </el-form-item>
        <!-- 描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入科室描述"
          />
        </el-form-item>
        <!-- 位置 -->
        <el-form-item label="位置" prop="location">
          <el-input v-model="formData.location" placeholder="请输入科室位置" />
        </el-form-item>
        <!-- 负责人 -->
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="formData.leader" placeholder="请输入负责人姓名" />
        </el-form-item>
        <!-- 联系电话 -->
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="formData.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <!-- 科室图片上传 -->
        <el-form-item label="科室图片" prop="image">
          <el-upload
            :action="'/api/file/upload'"
            :headers="{ Authorization: token }"
            :on-success="handleUploadSuccess"
            :show-file-list="false"
          >
            <img v-if="formData.image" :src="getImageUrl(formData.image)" class="upload-preview" />
            <el-button v-else type="primary" plain>
              <el-icon><Upload /></el-icon>上传图片
            </el-button>
          </el-upload>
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
 * 科室管理页面
 * 功能：科室列表查询、新增、编辑、删除、图片上传
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Upload } from '@element-plus/icons-vue'
import { getDepartmentList, addDepartment, updateDepartment, deleteDepartment } from '@/api/department'
import { formatDate } from '@/utils/date'

/* ==================== 鉴权Token（用于文件上传） ==================== */
const token = localStorage.getItem('token')

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  deptName: '',
  status: ''
})
const total = ref(0)
const loading = ref(false)
const tableData = ref([])

/* ==================== 对话框相关 ==================== */
const dialogVisible = ref(false)
const dialogTitle = ref('新增科室')
const formRef = ref(null)
const formData = reactive({
  id: null,
  deptName: '',
  deptCode: '',
  description: '',
  location: '',
  leader: '',
  phone: '',
  image: '',
  status: 1
})

/* 表单校验规则 */
const formRules = {
  deptName: [{ required: true, message: '请输入科室名称', trigger: 'blur' }],
  deptCode: [{ required: true, message: '请输入科室编码', trigger: 'blur' }]
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})

/** 加载科室列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getDepartmentList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载科室列表失败:', error)
    ElMessage.error('加载科室列表失败')
  } finally {
    loading.value = false
  }
}

/* ==================== 搜索与分页 ==================== */
function handleSearch() {
  queryParams.pageNum = 1
  loadData()
}

function handleReset() {
  queryParams.deptName = ''
  queryParams.status = ''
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
  dialogTitle.value = '新增科室'
  resetFormData()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑科室'
  Object.assign(formData, {
    id: row.id,
    deptName: row.deptName,
    deptCode: row.deptCode,
    description: row.description,
    location: row.location,
    leader: row.leader,
    phone: row.phone,
    image: row.image,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateDepartment({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addDepartment({ ...formData })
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
  ElMessageBox.confirm(`确定要删除科室 "${row.deptName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteDepartment(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除科室失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/* ==================== 文件上传 ==================== */
/** 上传成功回调，将返回的文件路径保存到表单 */
function handleUploadSuccess(response) {
  if (response.code === 200) {
    formData.image = response.data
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
    deptName: '',
    deptCode: '',
    description: '',
    location: '',
    leader: '',
    phone: '',
    image: '',
    status: 1
  })
}

function resetForm() {
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.department-manage {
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
