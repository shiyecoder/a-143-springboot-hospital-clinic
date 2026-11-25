<template>
  <!-- 菜单管理页面（树形表格，无分页） -->
  <div class="menu-manage">
    <el-card shadow="hover">
      <!-- 操作栏 -->
      <div class="search-bar">
        <div></div>
        <!-- 新增顶级菜单按钮 -->
        <el-button type="primary" @click="handleAdd(null)">
          <el-icon><Plus /></el-icon>新增菜单
        </el-button>
      </div>

      <!-- 菜单树形表格 -->
      <el-table
        :data="tableData"
        v-loading="loading"
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        border
        default-expand-all
        style="width: 100%"
      >
        <el-table-column prop="menuName" label="菜单名称" min-width="160" />
        <!-- 图标列 -->
        <el-table-column prop="icon" label="图标" min-width="80">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" label="排序" min-width="60" />
        <el-table-column prop="path" label="路由路径" min-width="140" show-overflow-tooltip />
        <el-table-column prop="component" label="组件路径" min-width="180" show-overflow-tooltip />
        <!-- 菜单类型列 -->
        <el-table-column label="类型" min-width="80">
          <template #default="{ row }">
            <el-tag v-if="row.menuType === 'M'" type="primary">目录</el-tag>
            <el-tag v-else-if="row.menuType === 'C'" type="success">菜单</el-tag>
            <el-tag v-else-if="row.menuType === 'F'" type="warning">按钮</el-tag>
          </template>
        </el-table-column>
        <!-- 状态列 -->
        <el-table-column label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '正常' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <!-- 操作列 -->
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleAdd(row)">添加子菜单</el-button>
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" link @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 新增/编辑菜单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="550px"
      @close="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="85px"
      >
        <!-- 菜单名称 -->
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="formData.menuName" placeholder="请输入菜单名称" />
        </el-form-item>
        <!-- 上级菜单（树形选择） -->
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuOptions"
            :props="{ children: 'children', label: 'menuName', value: 'id' }"
            check-strictly
            :render-after-expand="false"
            placeholder="请选择上级菜单（不选则为顶级）"
            clearable
            style="width: 100%"
          />
        </el-form-item>
        <!-- 菜单类型 -->
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="formData.menuType">
            <el-radio label="M">目录</el-radio>
            <el-radio label="C">菜单</el-radio>
            <el-radio label="F">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <!-- 图标 -->
        <el-form-item label="图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="请输入图标名称" />
        </el-form-item>
        <!-- 排序 -->
        <el-form-item label="排序" prop="orderNum">
          <el-input-number v-model="formData.orderNum" :min="0" />
        </el-form-item>
        <!-- 路由路径 -->
        <el-form-item label="路由路径" prop="path">
          <el-input v-model="formData.path" placeholder="请输入路由路径" />
        </el-form-item>
        <!-- 组件路径 -->
        <el-form-item label="组件路径" prop="component">
          <el-input v-model="formData.component" placeholder="请输入组件路径" />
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
        <!-- 是否可见 -->
        <el-form-item label="是否可见" prop="visible">
          <el-switch
            v-model="formData.visible"
            :active-value="1"
            :inactive-value="0"
            active-text="显示"
            inactive-text="隐藏"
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
 * 菜单管理页面
 * 功能：菜单树形表格展示、新增、编辑、删除
 * 使用树形表格展示菜单层级关系，无需分页
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { getMenuList, addMenu, updateMenu, deleteMenu } from '@/api/menu'

/* ==================== 表格数据 ==================== */
const loading = ref(false)
const tableData = ref([])
const menuOptions = ref([])

/* ==================== 对话框相关 ==================== */
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref(null)
const formData = reactive({
  id: null,
  menuName: '',
  parentId: null,
  menuType: 'M',
  icon: '',
  orderNum: 0,
  path: '',
  component: '',
  status: 1,
  visible: 1
})

/* 表单校验规则 */
const formRules = {
  menuName: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  menuType: [{ required: true, message: '请选择菜单类型', trigger: 'change' }]
}

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})

/** 加载菜单列表并构建树结构 */
async function loadData() {
  loading.value = true
  try {
    const res = await getMenuList()
    const data = res.data || []

    /* 将平铺的菜单数据构建为树形结构 */
    if (Array.isArray(data) && data.length > 0 && !data[0].children) {
      tableData.value = buildTree(data)
    } else {
      tableData.value = data
    }
    /* 构建上级菜单选择器数据（顶级选项） */
    menuOptions.value = [{ id: 0, menuName: '顶级菜单', children: tableData.value }]
  } catch (error) {
    console.error('加载菜单列表失败:', error)
    ElMessage.error('加载菜单列表失败')
  } finally {
    loading.value = false
  }
}

/**
 * 将平铺数据构建为树形结构
 * @param {Array} list - 平铺的菜单列表
 * @returns {Array} 树形菜单数据
 */
function buildTree(list) {
  const map = {}
  const roots = []
  list.forEach(item => {
    map[item.id] = { ...item, children: [] }
  })
  list.forEach(item => {
    if (item.parentId && item.parentId !== 0 && map[item.parentId]) {
      map[item.parentId].children.push(map[item.id])
    } else {
      roots.push(map[item.id])
    }
  })
  return roots
}

/* ==================== 新增/编辑/删除 ==================== */
/**
 * 打开新增对话框
 * @param {Object|null} parentRow - 父菜单行数据，null表示新增顶级菜单
 */
function handleAdd(parentRow) {
  dialogTitle.value = '新增菜单'
  resetFormData()
  if (parentRow) {
    formData.parentId = parentRow.id
  }
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑菜单'
  Object.assign(formData, {
    id: row.id,
    menuName: row.menuName,
    parentId: row.parentId,
    menuType: row.menuType,
    icon: row.icon,
    orderNum: row.orderNum,
    path: row.path,
    component: row.component,
    status: row.status,
    visible: row.visible
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateMenu({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addMenu({ ...formData })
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
  ElMessageBox.confirm(`确定要删除菜单 "${row.menuName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteMenu(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除菜单失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/* ==================== 辅助方法 ==================== */
function resetFormData() {
  Object.assign(formData, {
    id: null,
    menuName: '',
    parentId: null,
    menuType: 'M',
    icon: '',
    orderNum: 0,
    path: '',
    component: '',
    status: 1,
    visible: 1
  })
}

function resetForm() {
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.menu-manage {
  padding: 0;
}

/* 搜索栏样式 */
.search-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}
</style>
