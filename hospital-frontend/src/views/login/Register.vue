<template>
  <div class="register-page">
    <div class="bg-layer"></div>
    <div class="content-layer">
      <div class="left-area">
        <div class="hospital-brand">
          <div class="logo-row">
            <svg class="logo-svg" viewBox="0 0 40 40" xmlns="http://www.w3.org/2000/svg">
              <rect x="16" y="4" width="8" height="32" rx="1.5" fill="#fff"/>
              <rect x="4" y="16" width="32" height="8" rx="1.5" fill="#fff"/>
            </svg>
            <span class="system-name">智能医院门诊管理系统</span>
          </div>
          <p class="system-slogan">高效便捷的一站式门诊服务平台</p>
        </div>
      </div>
      <div class="right-area">
        <div class="form-box">
          <h2 class="form-title">用户注册</h2>
          <el-form
            ref="registerFormRef"
            :model="registerForm"
            :rules="registerRules"
            size="large"
            label-width="0"
            @keyup.enter="handleRegister"
          >
            <el-form-item prop="username">
              <el-input v-model="registerForm.username" placeholder="用户名" :prefix-icon="User" clearable />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="registerForm.password"
                :type="showPwd ? 'text' : 'password'"
                placeholder="密码（至少6位）"
                :prefix-icon="Lock"
              >
                <template #suffix>
                  <el-icon class="toggle-pwd" @click="showPwd = !showPwd">
                    <View v-if="showPwd" /><Hide v-else />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item prop="confirmPassword">
              <el-input
                v-model="registerForm.confirmPassword"
                :type="showConfirmPwd ? 'text' : 'password'"
                placeholder="确认密码"
                :prefix-icon="Lock"
              >
                <template #suffix>
                  <el-icon class="toggle-pwd" @click="showConfirmPwd = !showConfirmPwd">
                    <View v-if="showConfirmPwd" /><Hide v-else />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
            <el-row :gutter="12">
              <el-col :span="12">
                <el-form-item prop="realName">
                  <el-input v-model="registerForm.realName" placeholder="真实姓名" :prefix-icon="Postcard" clearable />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item prop="phone">
                  <el-input v-model="registerForm.phone" placeholder="手机号" :prefix-icon="Phone" clearable />
                </el-form-item>
              </el-col>
            </el-row>
            <el-form-item prop="gender" class="gender-item">
              <div class="gender-row">
                <span class="gender-label">性别</span>
                <el-radio-group v-model="registerForm.gender">
                  <el-radio :value="1">男</el-radio>
                  <el-radio :value="2">女</el-radio>
                </el-radio-group>
              </div>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" class="submit-btn" :loading="loading" @click="handleRegister">
                注 册
              </el-button>
            </el-form-item>
          </el-form>
          <div class="switch-tip">已有账号？<router-link to="/login">返回登录</router-link></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, View, Hide, Phone, Postcard } from '@element-plus/icons-vue'
import { register } from '@/api/auth'

const router = useRouter()
const registerFormRef = ref(null)
const showPwd = ref(false)
const showConfirmPwd = ref(false)
const loading = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  phone: '',
  gender: 1
})

const validateConfirmPwd = (rule, value, callback) => {
  if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const registerRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    { validator: validateConfirmPwd, trigger: 'blur' }
  ],
  realName: [{ required: true, message: '请输入真实姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入手机号', trigger: 'blur' }],
  gender: [{ required: true, message: '请选择性别', trigger: 'change' }]
}

async function handleRegister() {
  const valid = await registerFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const { confirmPassword, ...submitData } = registerForm
    await register(submitData)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (err) {
    ElMessage.error(err.message || '注册失败，请检查网络')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.register-page {
  position: relative;
  width: 100vw;
  height: 100vh;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
}

.bg-layer {
  position: absolute;
  inset: 0;
  background: url("/hospital-bg.jpg") center/cover no-repeat;
}

.content-layer {
  position: relative;
  z-index: 1;
  display: flex;
  height: 100%;
}

.left-area {
  flex: 1;
  display: flex;
  align-items: flex-end;
  padding: 0 0 60px 64px;
}

.hospital-brand {
  background: rgba(0, 0, 0, 0.35);
  backdrop-filter: blur(6px);
  border-radius: 10px;
  padding: 24px 32px;
}

.logo-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-svg {
  width: 32px;
  height: 32px;
  flex-shrink: 0;
}

.system-name {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  letter-spacing: 1px;
}

.system-slogan {
  margin: 8px 0 0;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.75);
  letter-spacing: 0.5px;
}

.right-area {
  width: 420px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.92);
  backdrop-filter: blur(16px);
}

.form-box {
  width: 320px;
}

.form-title {
  font-size: 22px;
  font-weight: 600;
  color: #222;
  margin: 0 0 28px;
}

.gender-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
}

.gender-label {
  font-size: 13px;
  color: #666;
  flex-shrink: 0;
}

.submit-btn {
  width: 100%;
  height: 42px;
  font-size: 15px;
  font-weight: 500;
  letter-spacing: 4px;
  border-radius: 6px;
}

.toggle-pwd {
  cursor: pointer;
  color: #999;
}
.toggle-pwd:hover {
  color: #409eff;
}

.switch-tip {
  text-align: center;
  font-size: 13px;
  color: #999;
  margin-top: 16px;
}
.switch-tip a {
  color: #409eff;
  text-decoration: none;
}
.switch-tip a:hover {
  text-decoration: underline;
}

:deep(.el-input__wrapper) {
  border-radius: 6px;
  padding: 2px 11px;
}

:deep(.el-form-item) {
  margin-bottom: 18px;
}

.gender-item :deep(.el-form-item__content) {
  line-height: 40px;
}

@media (max-width: 800px) {
  .left-area { display: none; }
  .right-area {
    width: 100%;
    background: rgba(255,255,255,0.88);
  }
}
</style>
