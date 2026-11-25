<template>
  <!-- 角色管理页面 -->
  <div class="role-manage">
    <el-card shadow="hover">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :inline="true" :model="queryParams" class="search-form">
          <!-- 角色名称搜索 -->
          <el-form-item label="角色名称">
            <el-input
              v-model="queryParams.roleName"
              placeholder="请输入角色名称"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            />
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
          <el-icon><Plus /></el-icon>新增角色
        </el-button>
      </div>

      <!-- 角色数据表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="ID" min-width="60" />
        <el-table-column prop="roleName" label="角色名称" min-width="120" />
        <el-table-column prop="roleKey" label="角色标识" min-width="120" />
        <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip />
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
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <el-button type="primary" link @click="handleEdit(row)">编辑</el-button>
            <el-button type="success" link @click="handleAssignMenus(row)">分配菜单</el-button>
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

    <!-- 新增/编辑角色对话框 -->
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
        label-width="85px"
      >
        <!-- 角色名称 -->
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="formData.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <!-- 角色标识 -->
        <el-form-item label="角色标识" prop="roleKey">
          <el-input v-model="formData.roleKey" placeholder="请输入角色标识" />
        </el-form-item>
        <!-- 描述 -->
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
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

    <!-- 分配菜单对话框 -->
    <el-dialog
      v-model="menuDialogVisible"
      title="分配菜单"
      width="500px"
    >
      <!-- 菜单树组件 -->
      <el-tree
        ref="menuTreeRef"
        :data="menuTreeData"
        :props="{ children: 'children', label: 'menuName' }"
        show-checkbox
        node-key="id"
        :default-checked-keys="checkedMenuIds"
        :default-expand-all="true"
      />
      <template #footer>
        <el-button @click="menuDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmitMenus">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 角色管理页面
 * 功能：角色列表查询、新增、编辑、删除、分配菜单权限
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { getRoleList, addRole, updateRole, deleteRole, assignMenus, getRoleMenus } from '@/api/role'
import { getMenuTree } from '@/api/menu'
import { formatDate } from '@/utils/date'

/* ==================== 查询参数 ==================== */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: ''
})
const total = ref(0)
const loading = ref(false)
const tableData = ref([])

/* ==================== 角色对话框相关 ==================== */
const dialogVisible = ref(false)
const dialogTitle = ref('新增角色')
const formRef = ref(null)
const formData = reactive({
  id: null,
  roleName: '',
  roleKey: '',
  description: '',
  status: 1
})

/* 表单校验规则 */
const formRules = {
  roleName: [{ required: true, message: '请输入角色名称', trigger: 'blur' }],
  roleKey: [{ required: true, message: '请输入角色标识', trigger: 'blur' }]
}

/* ==================== 菜单分配相关 ==================== */
const menuDialogVisible = ref(false)
const menuTreeRef = ref(null)
const menuTreeData = ref([])
const checkedMenuIds = ref([])
const currentRoleId = ref(null)

/* ==================== 页面初始化 ==================== */
onMounted(() => {
  loadData()
})

/** 加载角色列表数据 */
async function loadData() {
  loading.value = true
  try {
    const res = await getRoleList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('加载角色列表失败:', error)
    ElMessage.error('加载角色列表失败')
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
  queryParams.roleName = ''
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
  dialogTitle.value = '新增角色'
  resetFormData()
  dialogVisible.value = true
}

function handleEdit(row) {
  dialogTitle.value = '编辑角色'
  Object.assign(formData, {
    id: row.id,
    roleName: row.roleName,
    roleKey: row.roleKey,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  await formRef.value.validate()
  try {
    if (formData.id) {
      await updateRole({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await addRole({ ...formData })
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
  ElMessageBox.confirm(`确定要删除角色 "${row.roleName}" 吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error('删除角色失败:', error)
      ElMessage.error('删除失败')
    }
  }).catch(() => {})
}

/* ==================== 分配菜单 ==================== */
/**
 * 过滤菜单树，移除"菜单管理"节点
 * @param {Array} menus - 原始菜单树
 * @returns {Array} 过滤后的菜单树
 */
function filterMenuTree(menus) {
  return menus
    .filter(menu => menu.menuName !== '菜单管理')
    .map(menu => ({
      ...menu,
      children: menu.children ? filterMenuTree(menu.children) : []
    }))
}

/** 打开分配菜单对话框 */
async function handleAssignMenus(row) {
  currentRoleId.value = row.id
  try {
    /* 获取完整菜单树 */
    const treeRes = await getMenuTree()
    menuTreeData.value = filterMenuTree(treeRes.data || [])

    /* 获取该角色已有的菜单ID列表 */
    const menuRes = await getRoleMenus(row.id)
    const menuIds = menuRes.data || []

    /**
     * 只勾选叶子节点，避免父节点被全选时自动勾选所有子节点
     * Element Plus 的 Tree 组件在设置 default-checked-keys 时，
     * 如果勾选了父节点，会自动勾选所有子节点
     */
    const leafIds = getLeafNodeIds(menuTreeData.value, menuIds)
    checkedMenuIds.value = leafIds

    menuDialogVisible.value = true
  } catch (error) {
    console.error('加载菜单数据失败:', error)
    ElMessage.error('加载菜单数据失败')
  }
}

/**
 * 获取叶子节点ID（仅保留在menuIds中存在的叶子节点）
 * 这样父节点不会被直接勾选，而是根据子节点状态自动计算半选/全选状态
 */
function getLeafNodeIds(treeData, menuIds) {
  const leafIds = []
  function traverse(nodes) {
    for (const node of nodes) {
      if (node.children && node.children.length > 0) {
        traverse(node.children)
      } else {
        if (menuIds.includes(node.id)) {
          leafIds.push(node.id)
        }
      }
    }
  }
  traverse(treeData)
  return leafIds
}

/** 提交菜单分配 */
async function handleSubmitMenus() {
  try {
    /* 获取选中的菜单ID（包含半选的父节点） */
    const checkedKeys = menuTreeRef.value.getCheckedKeys()
    const halfCheckedKeys = menuTreeRef.value.getHalfCheckedKeys()
    const allMenuIds = [...checkedKeys, ...halfCheckedKeys]

    await assignMenus({
      roleId: currentRoleId.value,
      menuIds: allMenuIds
    })
    ElMessage.success('菜单分配成功')
    menuDialogVisible.value = false
  } catch (error) {
    console.error('分配菜单失败:', error)
    ElMessage.error('分配菜单失败')
  }
}

/* ==================== 辅助方法 ==================== */
function resetFormData() {
  Object.assign(formData, {
    id: null,
    roleName: '',
    roleKey: '',
    description: '',
    status: 1
  })
}

function resetForm() {
  formRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.role-manage {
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
