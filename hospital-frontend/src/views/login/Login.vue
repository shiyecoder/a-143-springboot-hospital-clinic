<template>
  <div class="login-page">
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
          <h2 class="form-title">账号登录</h2>
          <el-form
            ref="loginFormRef"
            :model="loginForm"
            :rules="loginRules"
            size="large"
            @keyup.enter="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="loginForm.username"
                placeholder="用户名"
                :prefix-icon="User"
                clearable
              />
            </el-form-item>
            <el-form-item prop="password">
              <el-input
                v-model="loginForm.password"
                :type="showPwd ? 'text' : 'password'"
                placeholder="密码"
                :prefix-icon="Lock"
              >
                <template #suffix>
                  <el-icon class="toggle-pwd" @click="showPwd = !showPwd">
                    <View v-if="showPwd" /><Hide v-else />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
            <div class="remember-row">
              <el-checkbox v-model="rememberMe">记住密码</el-checkbox>
            </div>
            <el-form-item>
              <el-button type="primary" class="submit-btn" :loading="loading" @click="handleLogin">
                登 录
              </el-button>
            </el-form-item>
          </el-form>
          <div class="switch-tip">还没有账号？<router-link to="/register">立即注册</router-link></div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { User, Lock, View, Hide } from '@element-plus/icons-vue'
import { login } from '@/api/auth'
import { useUserStore } from '@/store/user'

const router = useRouter()
const userStore = useUserStore()
const loginFormRef = ref(null)
const showPwd = ref(false)
const loading = ref(false)
const rememberMe = ref(false)

const loginForm = reactive({ username: '', password: '' })

const loginRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

async function handleLogin() {
  const valid = await loginFormRef.value.validate().catch(() => false)
  if (!valid) return
  loading.value = true
  try {
    const res = await login(loginForm)
    userStore.setToken(res.data.token)
    userStore.setUserInfo(res.data.user)
    ElMessage.success('登录成功')
    router.push('/')
  } catch {
    ElMessage.error('登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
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
  margin: 0 0 32px;
}

.remember-row {
  margin-bottom: 20px;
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
  margin-top: 20px;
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
  margin-bottom: 22px;
}

:deep(.el-checkbox__label) {
  font-size: 13px;
  color: #666;
}

@media (max-width: 800px) {
  .left-area { display: none; }
  .right-area {
    width: 100%;
    background: rgba(255,255,255,0.88);
  }
}
</style>
