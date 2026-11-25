<template>
  <!-- 个人中心页面 - 头像管理、基本信息修改、密码修改 -->
  <div class="profile-manage">
    <el-row :gutter="20">
      <!-- 左侧：头像区域 -->
      <el-col :span="8">
        <el-card shadow="hover" class="avatar-card">
          <div class="avatar-section">
            <!-- 头像展示 -->
            <el-avatar
              :size="120"
              :src="avatarUrl"
              class="user-avatar"
            >
              <el-icon :size="50"><UserFilled /></el-icon>
            </el-avatar>
            <div class="user-name">{{ profileData.realName || profileData.username || '用户' }}</div>
            <div class="user-role">{{ profileData.roleName || '普通用户' }}</div>
            <!-- 头像上传按钮 -->
            <el-upload
              :action="'/api/file/upload'"
              :headers="uploadHeaders"
              :on-success="handleAvatarUpload"
              :show-file-list="false"
              accept="image/*"
              class="avatar-upload"
            >
              <el-button type="primary" size="small">
                <el-icon><Upload /></el-icon>更换头像
              </el-button>
            </el-upload>
          </div>
        </el-card>
      </el-col>

      <!-- 右侧：信息和密码修改 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <el-tabs v-model="activeTab">
            <!-- Tab1：基本信息 -->
            <el-tab-pane label="基本信息" name="info">
              <el-form
                ref="infoFormRef"
                :model="infoForm"
                :rules="infoRules"
                label-width="100px"
                class="info-form"
              >
                <el-form-item label="用户名">
                  <el-input v-model="infoForm.username" disabled />
                </el-form-item>
                <el-form-item label="角色">
                  <el-input :model-value="profileData.roleName || ''" disabled />
                </el-form-item>
                <el-form-item label="真实姓名" prop="realName">
                  <el-input v-model="infoForm.realName" placeholder="请输入真实姓名" />
                </el-form-item>
                <el-form-item label="手机号" prop="phone">
                  <el-input v-model="infoForm.phone" placeholder="请输入手机号" />
                </el-form-item>
                <el-form-item label="邮箱" prop="email">
                  <el-input v-model="infoForm.email" placeholder="请输入邮箱" />
                </el-form-item>
                <el-form-item label="性别" prop="gender">
                  <el-select v-model="infoForm.gender" placeholder="请选择性别" style="width: 100%">
                    <el-option label="男" :value="1" />
                    <el-option label="女" :value="2" />
                  </el-select>
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="infoLoading" @click="submitInfoForm">
                    保存修改
                  </el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>

            <!-- Tab2：修改密码 -->
            <el-tab-pane label="修改密码" name="password">
              <el-form
                ref="pwdFormRef"
                :model="pwdForm"
                :rules="pwdRules"
                label-width="100px"
                class="pwd-form"
              >
                <el-form-item label="原密码" prop="oldPassword">
                  <el-input
                    v-model="pwdForm.oldPassword"
                    type="password"
                    show-password
                    placeholder="请输入原密码"
                  />
                </el-form-item>
                <el-form-item label="新密码" prop="newPassword">
                  <el-input
                    v-model="pwdForm.newPassword"
                    type="password"
                    show-password
                    placeholder="请输入新密码"
                  />
                </el-form-item>
                <el-form-item label="确认密码" prop="confirmPassword">
                  <el-input
                    v-model="pwdForm.confirmPassword"
                    type="password"
                    show-password
                    placeholder="请再次输入新密码"
                  />
                </el-form-item>
                <el-form-item>
                  <el-button type="primary" :loading="pwdLoading" @click="submitPwdForm">
                    确认修改
                  </el-button>
                  <el-button @click="resetPwdForm">重置</el-button>
                </el-form-item>
              </el-form>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 个人中心页面
 * 左侧展示头像及上传，右侧通过标签页切换基本信息编辑和密码修改
 */
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Upload, UserFilled } from '@element-plus/icons-vue'
import { getProfile, updateProfile, changePassword } from '@/api/profile'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

/* 文件访问基础路径 */
const fileBaseUrl = 'http://localhost:8083/files/'

/* 上传请求头 - 携带鉴权token */
const uploadHeaders = { Authorization: localStorage.getItem('token') }

/* 当前激活的标签页 */
const activeTab = ref('info')

/* 用户信息（从接口获取的完整数据） */
const profileData = ref({})

/* 头像完整地址 */
const avatarUrl = computed(() => {
  const avatar = profileData.value.avatar
  if (!avatar) return ''
  return fileBaseUrl + avatar
})

/* ===== 基本信息表单 ===== */
const infoFormRef = ref(null)
const infoLoading = ref(false)
const infoForm = reactive({
  username: '',
  realName: '',
  phone: '',
  email: '',
  gender: ''
})

const infoRules = {
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ]
}

/* ===== 修改密码表单 ===== */
const pwdFormRef = ref(null)
const pwdLoading = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

/* 确认密码自定义校验 */
const validateConfirmPwd = (rule, value, callback) => {
  if (value !== pwdForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const pwdRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ]
}

onMounted(() => {
  fetchProfile()
})

/* 获取个人信息 */
const fetchProfile = async () => {
  try {
    const res = await getProfile()
    profileData.value = res.data || {}
    /* 填充基本信息表单 */
    infoForm.username = profileData.value.username || ''
    infoForm.realName = profileData.value.realName || ''
    infoForm.phone = profileData.value.phone || ''
    infoForm.email = profileData.value.email || ''
    infoForm.gender = profileData.value.gender || ''
  } catch (e) {
    console.error('获取个人信息失败', e)
  }
}

/* 头像上传成功回调 */
const handleAvatarUpload = async (response) => {
  if (response.code === 200) {
    const newAvatar = response.data
    profileData.value.avatar = newAvatar
    /* 同步更新store中的用户信息，使页面头部头像即时更新 */
    userStore.setUserInfo({ ...userStore.userInfo, avatar: newAvatar })
    ElMessage.success('头像更新成功')
  } else {
    ElMessage.error(response.msg || '头像上传失败')
  }
}

/* 提交基本信息修改 */
const submitInfoForm = async () => {
  try {
    await infoFormRef.value.validate()
    infoLoading.value = true
    await updateProfile({
      realName: infoForm.realName,
      phone: infoForm.phone,
      email: infoForm.email,
      gender: infoForm.gender
    })
    ElMessage.success('信息修改成功')
    /* 同步更新store */
    userStore.setUserInfo({
      ...userStore.userInfo,
      realName: infoForm.realName,
      phone: infoForm.phone,
      email: infoForm.email,
      gender: infoForm.gender
    })
    fetchProfile()
  } catch (e) {
    if (e !== false) {
      console.error('修改信息失败', e)
    }
  } finally {
    infoLoading.value = false
  }
}

/* 提交密码修改 */
const submitPwdForm = async () => {
  try {
    await pwdFormRef.value.validate()
    pwdLoading.value = true
    await changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功，请重新登录')
    resetPwdForm()
    /* 密码修改成功后退出登录 */
    setTimeout(() => {
      userStore.logout()
    }, 1500)
  } catch (e) {
    if (e !== false) {
      console.error('修改密码失败', e)
    }
  } finally {
    pwdLoading.value = false
  }
}

/* 重置密码表单 */
const resetPwdForm = () => {
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
  pwdFormRef.value?.resetFields()
}
</script>

<style scoped>
/* 页面容器 */
.profile-manage {
  padding: 20px;
}

/* 头像卡片 */
.avatar-card {
  text-align: center;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 20px 0;
}

.user-avatar {
  border: 3px solid #409EFF;
}

.user-name {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.user-role {
  font-size: 14px;
  color: #909399;
}

.avatar-upload {
  margin-top: 8px;
}

/* 信息表单最大宽度限制 */
.info-form,
.pwd-form {
  max-width: 500px;
  padding: 20px 0;
}
</style>
