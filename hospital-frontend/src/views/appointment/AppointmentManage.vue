<template>
  <!-- 在线预约页面 - 患者通过步骤引导完成预约挂号 -->
  <div class="appointment-manage">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span class="title">在线预约挂号</span>
        </div>
      </template>

      <!-- 步骤指示器 -->
      <el-steps :active="currentStep" finish-status="success" align-center class="step-bar">
        <el-step title="选择科室" />
        <el-step title="选择医生" />
        <el-step title="选择时间" />
        <el-step title="确认预约" />
      </el-steps>

      <!-- 步骤一：选择科室 -->
      <div v-if="currentStep === 0" class="step-content">
        <div class="dept-grid">
          <el-card
            v-for="dept in departmentList"
            :key="dept.id"
            shadow="hover"
            class="dept-card"
            :class="{ 'is-selected': selectedDept?.id === dept.id }"
            @click="selectDepartment(dept)"
          >
            <div class="dept-card-body">
              <el-icon :size="36" color="#409EFF"><OfficeBuilding /></el-icon>
              <div class="dept-info">
                <span class="dept-name">{{ dept.deptName }}</span>
                <span class="dept-desc">{{ dept.description || '暂无描述' }}</span>
              </div>
            </div>
          </el-card>
        </div>
        <!-- 无数据提示 -->
        <el-empty v-if="departmentList.length === 0" description="暂无可预约科室" />
      </div>

      <!-- 步骤二：选择医生 -->
      <div v-if="currentStep === 1" class="step-content">
        <div class="section-title">
          <span>{{ selectedDept?.deptName }} - 出诊医生</span>
        </div>
        <div class="doctor-list">
          <el-card
            v-for="doctor in doctorList"
            :key="doctor.id"
            shadow="hover"
            class="doctor-card"
            :class="{ 'is-selected': selectedDoctor?.id === doctor.id }"
            @click="selectDoctor(doctor)"
          >
            <div class="doctor-card-body">
              <!-- 医生头像 -->
              <el-avatar :size="64" :src="doctor.photo ? fileBaseUrl + doctor.photo : ''">
                <el-icon :size="30"><UserFilled /></el-icon>
              </el-avatar>
              <div class="doctor-info">
                <div class="doctor-name">{{ doctor.name }}</div>
                <div class="doctor-title">{{ doctor.title || '医师' }}</div>
                <div class="doctor-specialty">
                  <el-tag size="small" type="info">{{ doctor.specialty || '全科' }}</el-tag>
                </div>
                <div class="doctor-fee">
                  挂号费：<span class="fee-text">¥{{ doctor.consultationFee || 0 }}</span>
                </div>
              </div>
            </div>
          </el-card>
        </div>
        <!-- 无数据提示 -->
        <el-empty v-if="doctorList.length === 0" description="该科室暂无出诊医生" />
      </div>

      <!-- 步骤三：选择排班时间 -->
      <div v-if="currentStep === 2" class="step-content">
        <div class="section-title">
          <span>{{ selectedDoctor?.name }} - 可预约时段</span>
        </div>
        <div class="schedule-list">
          <el-card
            v-for="schedule in scheduleList"
            :key="schedule.id"
            shadow="hover"
            class="schedule-card"
            :class="{ 'is-selected': selectedSchedule?.id === schedule.id }"
            @click="selectSchedule(schedule)"
          >
            <div class="schedule-card-body">
              <div class="schedule-date">
                <el-icon><Calendar /></el-icon>
                <span>{{ schedule.scheduleDate }}</span>
              </div>
              <div class="schedule-period">
                <el-tag :type="schedule.timePeriod === 1 ? '' : schedule.timePeriod === 2 ? 'success' : 'warning'">
                  {{ periodMap[schedule.timePeriod] || '未知' }}
                </el-tag>
              </div>
              <div class="schedule-slots">
                剩余号源：
                <span class="slots-count" :class="{ 'slots-low': (schedule.maxPatients - schedule.currentPatients) <= 3 }">
                  {{ schedule.maxPatients - schedule.currentPatients }}
                </span>
                / {{ schedule.maxPatients }}
              </div>
            </div>
          </el-card>
        </div>
        <!-- 无数据提示 -->
        <el-empty v-if="scheduleList.length === 0" description="暂无可预约时段" />
      </div>

      <!-- 步骤四：确认预约信息 -->
      <div v-if="currentStep === 3" class="step-content">
        <div class="confirm-panel">
          <el-descriptions title="预约信息确认" :column="1" border>
            <el-descriptions-item label="预约科室">{{ selectedDept?.deptName }}</el-descriptions-item>
            <el-descriptions-item label="预约医生">{{ selectedDoctor?.name }}</el-descriptions-item>
            <el-descriptions-item label="医生职称">{{ selectedDoctor?.title || '医师' }}</el-descriptions-item>
            <el-descriptions-item label="预约日期">{{ selectedSchedule?.scheduleDate }}</el-descriptions-item>
            <el-descriptions-item label="预约时段">{{ periodMap[selectedSchedule?.timePeriod] }}</el-descriptions-item>
            <el-descriptions-item label="挂号费用">
              <span class="fee-text">¥{{ selectedDoctor?.consultationFee || 0 }}</span>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </div>

      <!-- 步骤操作按钮 -->
      <div class="step-actions">
        <el-button v-if="currentStep > 0" @click="prevStep">上一步</el-button>
        <el-button
          v-if="currentStep < 3"
          type="primary"
          :disabled="!canNext"
          @click="nextStep"
        >
          下一步
        </el-button>
        <el-button
          v-if="currentStep === 3"
          type="primary"
          :loading="submitLoading"
          @click="submitAppointment"
        >
          确认预约
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 在线预约挂号页面
 * 采用步骤引导方式，患者依次选择科室、医生、时段后提交预约
 */
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { OfficeBuilding, UserFilled, Calendar } from '@element-plus/icons-vue'
import { getAllDepartments } from '@/api/department'
import { getDoctorsByDept } from '@/api/doctor'
import { getScheduleList } from '@/api/schedule'
import { addAppointment } from '@/api/appointment'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
/* 文件访问基础路径 */
const fileBaseUrl = 'http://localhost:8083/files/'

/* 当前步骤索引 */
const currentStep = ref(0)
/* 提交加载状态 */
const submitLoading = ref(false)

/* 时段映射：1=上午，2=下午，3=全天 */
const periodMap = { 1: '上午', 2: '下午', 3: '全天' }

/* ===== 数据列表 ===== */
const departmentList = ref([])
const doctorList = ref([])
const scheduleList = ref([])

/* ===== 已选数据 ===== */
const selectedDept = ref(null)
const selectedDoctor = ref(null)
const selectedSchedule = ref(null)

/* 是否可以进入下一步 */
const canNext = computed(() => {
  if (currentStep.value === 0) return !!selectedDept.value
  if (currentStep.value === 1) return !!selectedDoctor.value
  if (currentStep.value === 2) return !!selectedSchedule.value
  return false
})

/* 页面加载时获取科室列表 */
onMounted(() => {
  fetchDepartments()
})

/* 获取所有科室 */
const fetchDepartments = async () => {
  try {
    const res = await getAllDepartments()
    departmentList.value = res.data || []
  } catch (e) {
    console.error('获取科室列表失败', e)
  }
}

/* 选择科室 */
const selectDepartment = (dept) => {
  selectedDept.value = dept
}

/* 选择医生 */
const selectDoctor = (doctor) => {
  selectedDoctor.value = doctor
}

/* 选择排班时段 */
const selectSchedule = (schedule) => {
  /* 校验号源是否充足 */
  if (schedule.maxPatients - schedule.currentPatients <= 0) {
    ElMessage.warning('该时段号源已满，请选择其他时段')
    return
  }
  selectedSchedule.value = schedule
}

/* 根据科室获取医生列表 */
const fetchDoctorsByDept = async (deptId) => {
  try {
    const res = await getDoctorsByDept(deptId)
    doctorList.value = res.data || []
  } catch (e) {
    console.error('获取医生列表失败', e)
  }
}

/* 根据医生获取排班列表（仅查询未来可用排班） */
const fetchSchedules = async (doctorId) => {
  try {
    const res = await getScheduleList({ doctorId, status: 1 })
    const list = res.data?.list || res.data || []
    scheduleList.value = list.filter(
      (s) => s.maxPatients - s.currentPatients > 0
    )
  } catch (e) {
    console.error('获取排班列表失败', e)
  }
}

/* 下一步 */
const nextStep = () => {
  if (currentStep.value === 0 && selectedDept.value) {
    /* 进入步骤二前加载该科室的医生 */
    selectedDoctor.value = null
    selectedSchedule.value = null
    fetchDoctorsByDept(selectedDept.value.id)
  }
  if (currentStep.value === 1 && selectedDoctor.value) {
    /* 进入步骤三前加载该医生的排班 */
    selectedSchedule.value = null
    fetchSchedules(selectedDoctor.value.id)
  }
  currentStep.value++
}

/* 上一步 */
const prevStep = () => {
  currentStep.value--
}

/* 提交预约 */
const submitAppointment = async () => {
  try {
    await ElMessageBox.confirm('确认提交预约信息？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'info'
    })
    submitLoading.value = true
    const data = {
      deptId: selectedDept.value.id,
      doctorId: selectedDoctor.value.id,
      scheduleId: selectedSchedule.value.id,
      appointmentDate: selectedSchedule.value.scheduleDate,
      timePeriod: selectedSchedule.value.timePeriod,
      registrationFee: selectedDoctor.value.consultationFee || 0
    }
    await addAppointment(data)
    ElMessage.success('预约成功！')
    /* 重置页面 */
    resetForm()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('预约提交失败', e)
    }
  } finally {
    submitLoading.value = false
  }
}

/* 重置表单回到初始状态 */
const resetForm = () => {
  currentStep.value = 0
  selectedDept.value = null
  selectedDoctor.value = null
  selectedSchedule.value = null
  fetchDepartments()
}
</script>

<style scoped>
/* 页面整体容器 */
.appointment-manage {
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

/* 步骤指示器 */
.step-bar {
  margin-bottom: 30px;
}

/* 步骤内容区域 */
.step-content {
  min-height: 300px;
  padding: 10px 0;
}

.section-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-left: 10px;
  border-left: 3px solid #409EFF;
}

/* ===== 科室卡片网格 ===== */
.dept-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(220px, 1fr));
  gap: 16px;
}

.dept-card {
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.dept-card:hover {
  border-color: #409EFF;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.dept-card.is-selected {
  border-color: #409EFF;
  background-color: #ecf5ff;
}

.dept-card-body {
  display: flex;
  align-items: center;
  gap: 12px;
}

.dept-info {
  display: flex;
  flex-direction: column;
}

.dept-name {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.dept-desc {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

/* ===== 医生卡片列表 ===== */
.doctor-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.doctor-card {
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.doctor-card:hover {
  border-color: #409EFF;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
}

.doctor-card.is-selected {
  border-color: #409EFF;
  background-color: #ecf5ff;
}

.doctor-card-body {
  display: flex;
  align-items: center;
  gap: 16px;
}

.doctor-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.doctor-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.doctor-title {
  font-size: 13px;
  color: #606266;
}

.doctor-fee {
  font-size: 13px;
  color: #606266;
}

.fee-text {
  color: #f56c6c;
  font-weight: bold;
}

/* ===== 排班卡片 ===== */
.schedule-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(260px, 1fr));
  gap: 16px;
}

.schedule-card {
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;
}

.schedule-card:hover {
  border-color: #409EFF;
}

.schedule-card.is-selected {
  border-color: #409EFF;
  background-color: #ecf5ff;
}

.schedule-card-body {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.schedule-date {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.schedule-slots {
  font-size: 13px;
  color: #606266;
}

.slots-count {
  font-weight: bold;
  color: #409EFF;
}

.slots-count.slots-low {
  color: #f56c6c;
}

/* ===== 确认面板 ===== */
.confirm-panel {
  max-width: 600px;
  margin: 0 auto;
}

/* ===== 操作按钮区域 ===== */
.step-actions {
  display: flex;
  justify-content: center;
  gap: 12px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>
