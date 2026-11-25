<template>
  <!-- 药品管理页面 - 药品信息的增删改查及图片上传 -->
  <div class="medicine-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">药品管理</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增药品
          </el-button>
        </div>
      </template>

      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="queryParams.medicineName"
          placeholder="请输入药品名称"
          clearable
          style="width: 200px"
          @keyup.enter="handleSearch"
        />
        <el-select
          v-model="queryParams.category"
          placeholder="请选择分类"
          clearable
          style="width: 200px"
        >
          <el-option label="西药" value="西药" />
          <el-option label="中药" value="中药" />
          <el-option label="中成药" value="中成药" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </div>

      <!-- 药品表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" />
        <el-table-column prop="medicineName" label="药品名称" />
        <el-table-column prop="category" label="分类" />
        <el-table-column prop="specification" label="规格" />
        <el-table-column prop="unit" label="单位" />
        <el-table-column label="单价">
          <template #default="{ row }">¥{{ row.price || 0 }}</template>
        </el-table-column>
        <el-table-column prop="stock" label="库存">
          <template #default="{ row }">
            <span :class="{ 'stock-low': row.stock <= 10 }">{{ row.stock }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="manufacturer" label="生产厂家" show-overflow-tooltip />
        <el-table-column label="状态">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '正常' : '停用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="150">
          <template #default="{ row }">
            <el-button type="warning" link @click="handleEdit(row)">编辑</el-button>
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

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="formVisible"
      :title="isEdit ? '编辑药品' : '新增药品'"
      width="650px"
      @closed="resetForm"
    >
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="药品名称" prop="medicineName">
          <el-input v-model="formData.medicineName" placeholder="请输入药品名称" />
        </el-form-item>
        <el-form-item label="分类" prop="category">
          <el-select v-model="formData.category" placeholder="请选择分类" style="width: 100%">
            <el-option label="西药" value="西药" />
            <el-option label="中药" value="中药" />
            <el-option label="中成药" value="中成药" />
          </el-select>
        </el-form-item>
        <el-form-item label="规格" prop="specification">
          <el-input v-model="formData.specification" placeholder="如：500mg*30片/盒" />
        </el-form-item>
        <el-form-item label="单位" prop="unit">
          <el-input v-model="formData.unit" placeholder="如：盒、瓶、支" />
        </el-form-item>
        <el-form-item label="单价" prop="price">
          <el-input-number v-model="formData.price" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number v-model="formData.stock" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="生产厂家" prop="manufacturer">
          <el-input v-model="formData.manufacturer" placeholder="请输入生产厂家" />
        </el-form-item>
        <!-- 图片上传 -->
        <el-form-item label="药品图片">
          <el-upload
            :action="'/api/file/upload'"
            :headers="uploadHeaders"
            :on-success="handleUploadSuccess"
            :show-file-list="false"
          >
            <el-button size="small" type="primary">点击上传</el-button>
          </el-upload>
          <!-- 图片预览 -->
          <el-image
            v-if="formData.image"
            :src="fileBaseUrl + formData.image"
            style="width: 100px; height: 100px; margin-top: 8px"
            fit="cover"
          />
        </el-form-item>
        <el-form-item label="药品描述">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入药品描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" style="width: 100%">
            <el-option label="正常" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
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
 * 药品管理页面
 * 提供药品的增删改查，支持图片上传和分类筛选
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import {
  getMedicineList,
  addMedicine,
  updateMedicine,
  deleteMedicine
} from '@/api/medicine'

/* 文件访问基础路径 */
const fileBaseUrl = 'http://localhost:8083/files/'

/* 上传请求头 - 携带鉴权token */
const uploadHeaders = { Authorization: localStorage.getItem('token') }

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  medicineName: '',
  category: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/* 弹窗控制 */
const formVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

/* 表单数据 */
const formData = reactive({
  id: null,
  medicineName: '',
  category: '',
  specification: '',
  unit: '',
  price: 0,
  stock: 0,
  manufacturer: '',
  image: '',
  description: '',
  status: 1
})

/* 表单校验规则 */
const formRules = {
  medicineName: [{ required: true, message: '请输入药品名称', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  price: [{ required: true, message: '请输入单价', trigger: 'blur' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

onMounted(() => {
  fetchData()
})

/* 获取药品列表 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getMedicineList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('获取药品列表失败', e)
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
  queryParams.medicineName = ''
  queryParams.category = ''
  queryParams.pageNum = 1
  fetchData()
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
    medicineName: row.medicineName,
    category: row.category,
    specification: row.specification,
    unit: row.unit,
    price: row.price,
    stock: row.stock,
    manufacturer: row.manufacturer,
    image: row.image || '',
    description: row.description,
    status: row.status
  })
  formVisible.value = true
}

/* 删除 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该药品？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteMedicine(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除药品失败', e)
    }
  }
}

/* 图片上传成功回调 */
const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    formData.image = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.msg || '图片上传失败')
  }
}

/* 提交表单 */
const submitForm = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true
    if (isEdit.value) {
      await updateMedicine(formData)
      ElMessage.success('更新成功')
    } else {
      await addMedicine(formData)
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
  formData.medicineName = ''
  formData.category = ''
  formData.specification = ''
  formData.unit = ''
  formData.price = 0
  formData.stock = 0
  formData.manufacturer = ''
  formData.image = ''
  formData.description = ''
  formData.status = 1
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.medicine-manage {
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

/* 低库存高亮 */
.stock-low {
  color: #f56c6c;
  font-weight: bold;
}
</style>
