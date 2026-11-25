<template>
  <!-- 收费管理页面 - 收费记录查看、支付和退费操作 -->
  <div class="charge-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">收费管理</span>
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
        <!-- 收费类型筛选 -->
        <el-select
          v-model="queryParams.chargeType"
          placeholder="请选择收费类型"
          clearable
          style="width: 200px"
        >
          <el-option label="挂号费" :value="1" />
          <el-option label="诊疗费" :value="2" />
          <el-option label="药品费" :value="3" />
          <el-option label="检查费" :value="4" />
        </el-select>
        <!-- 支付状态筛选 -->
        <el-select
          v-model="queryParams.status"
          placeholder="请选择状态"
          clearable
          style="width: 200px"
        >
          <el-option label="待支付" :value="0" />
          <el-option label="已支付" :value="1" />
          <el-option label="已退费" :value="2" />
        </el-select>
        <el-button type="primary" @click="handleSearch">
          <el-icon><Search /></el-icon>搜索
        </el-button>
        <el-button @click="resetSearch">
          <el-icon><Refresh /></el-icon>重置
        </el-button>
      </div>

      <!-- 收费记录表格 -->
      <el-table :data="tableData" v-loading="loading" stripe border style="width: 100%">
        <el-table-column prop="id" label="收费编号" />
        <el-table-column prop="patientName" label="患者姓名" />
        <el-table-column label="收费类型">
          <template #default="{ row }">
            {{ chargeTypeMap[row.chargeType] || '未知' }}
          </template>
        </el-table-column>
        <el-table-column label="金额">
          <template #default="{ row }">
            ¥{{ row.amount || 0 }}
          </template>
        </el-table-column>
        <el-table-column label="支付方式">
          <template #default="{ row }">
            {{ payMethodMap[row.payMethod] || '-' }}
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
        <el-table-column label="操作" min-width="200">
          <template #default="{ row }">
            <!-- 待支付状态可支付 -->
            <el-button
              v-if="row.status === 0"
              type="success"
              link
              @click="handlePay(row)"
            >
              支付
            </el-button>
            <!-- 已支付状态可退费 -->
            <el-button
              v-if="row.status === 1"
              type="warning"
              link
              @click="handleRefund(row)"
            >
              退费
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

    <!-- 支付方式选择弹窗 -->
    <el-dialog v-model="payVisible" title="选择支付方式" width="400px">
      <el-form label-width="100px">
        <el-form-item label="收费编号">{{ payRow.id }}</el-form-item>
        <el-form-item label="应付金额">
          <span class="fee-text">¥{{ payRow.amount || 0 }}</span>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="payMethod" placeholder="请选择支付方式" style="width: 100%">
            <el-option label="现金" :value="1" />
            <el-option label="银行卡" :value="2" />
            <el-option label="微信" :value="3" />
            <el-option label="支付宝" :value="4" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" :loading="payLoading" @click="confirmPay">确认支付</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 收费管理页面
 * 支持收费记录查看、支付（选择支付方式）、退费及删除操作
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import { formatDate } from '@/utils/date'
import { getChargeList, payCharge, refundCharge, deleteCharge } from '@/api/charge'

/* 收费类型映射：1=挂号费, 2=诊疗费, 3=药品费, 4=检查费 */
const chargeTypeMap = { 1: '挂号费', 2: '诊疗费', 3: '药品费', 4: '检查费' }

/* 支付方式映射：1=现金, 2=银行卡, 3=微信, 4=支付宝 */
const payMethodMap = { 1: '现金', 2: '银行卡', 3: '微信', 4: '支付宝' }

/* 状态映射及标签颜色 */
const statusMap = { 0: '待支付', 1: '已支付', 2: '已退费' }
const statusTagType = { 0: 'warning', 1: 'success', 2: 'info' }

/* 查询参数 */
const queryParams = reactive({
  pageNum: 1,
  pageSize: 10,
  patientName: '',
  chargeType: '',
  status: ''
})

const tableData = ref([])
const total = ref(0)
const loading = ref(false)

/* 支付弹窗 */
const payVisible = ref(false)
const payLoading = ref(false)
const payRow = ref({})
const payMethod = ref('')

onMounted(() => {
  fetchData()
})

/* 获取收费记录列表 */
const fetchData = async () => {
  loading.value = true
  try {
    const res = await getChargeList(queryParams)
    tableData.value = res.data.list || []
    total.value = res.data.total || 0
  } catch (e) {
    console.error('获取收费记录失败', e)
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
  queryParams.chargeType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  fetchData()
}

/* 打开支付弹窗 */
const handlePay = (row) => {
  payRow.value = row
  payMethod.value = ''
  payVisible.value = true
}

/* 确认支付 */
const confirmPay = async () => {
  if (!payMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }
  try {
    payLoading.value = true
    await payCharge({ id: payRow.value.id, payMethod: payMethod.value })
    ElMessage.success('支付成功')
    payVisible.value = false
    fetchData()
  } catch (e) {
    console.error('支付失败', e)
  } finally {
    payLoading.value = false
  }
}

/* 退费操作 */
const handleRefund = async (row) => {
  try {
    await ElMessageBox.confirm('确认对该收费记录进行退费？', '退费确认', {
      confirmButtonText: '确认退费',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await refundCharge(row.id)
    ElMessage.success('退费成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('退费失败', e)
    }
  }
}

/* 删除收费记录 */
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该收费记录？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
    await deleteCharge(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败', e)
    }
  }
}
</script>

<style scoped>
/* 页面容器 */
.charge-manage {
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

/* 金额高亮 */
.fee-text {
  color: #f56c6c;
  font-weight: bold;
  font-size: 16px;
}
</style>
