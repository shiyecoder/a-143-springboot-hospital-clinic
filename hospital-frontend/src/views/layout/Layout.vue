<template>
  <PatientLayout v-if="isPatient" />
  <div v-else class="layout-container">
    <!-- Left Sidebar -->
    <div class="sidebar" :class="{ 'is-collapsed': isCollapsed }">
      <!-- Logo -->
      <div class="logo-area" @click="$router.push('/')">
        <el-icon :size="28" color="#1a73e8"><HomeFilled /></el-icon>
        <span v-show="!isCollapsed" class="logo-text">智能医院门诊管理系统</span>
      </div>

      <!-- Navigation Menu -->
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        class="sidebar-menu"
        router
        @select="handleMenuSelect"
      >
        <template v-for="menu in menuList" :key="menu.id">
          <!-- Parent menu with children -->
          <el-sub-menu v-if="menu.children && menu.children.length" :index="menu.path">
            <template #title>
              <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
              <span>{{ menu.menuName }}</span>
            </template>
            <el-menu-item
              v-for="child in menu.children"
              :key="child.id"
              :index="child.path"
            >
              <el-icon><component :is="getIcon(child.icon)" /></el-icon>
              <span>{{ child.menuName }}</span>
            </el-menu-item>
          </el-sub-menu>

          <!-- Leaf menu -->
          <el-menu-item v-else :index="menu.path">
            <el-icon><component :is="getIcon(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </el-menu-item>
        </template>
      </el-menu>

      <!-- Collapse Toggle -->
      <div class="collapse-btn" @click="toggleCollapse">
        <el-icon :size="18">
          <Fold v-if="!isCollapsed" />
          <Expand v-else />
        </el-icon>
      </div>
    </div>

    <!-- Right Area -->
    <div class="main-area" :class="{ 'is-collapsed': isCollapsed }">
      <!-- Top Header -->
      <div class="header">
        <div class="header-left">
          <el-icon class="collapse-toggle" :size="20" @click="toggleCollapse">
            <Fold v-if="!isCollapsed" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item v-for="item in breadcrumbItems" :key="item.path">
              {{ item.meta?.title || item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-dropdown trigger="click" @command="handleDropdown">
            <div class="user-info">
              <img
                v-if="userStore.userInfo.avatar"
                :src="avatarUrl"
                class="user-avatar"
                alt="avatar"
              />
              <el-icon v-else :size="36" class="default-avatar"><Avatar /></el-icon>
              <span class="username">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
              <el-icon :size="14"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- Main Content -->
      <div class="content-wrapper">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled,
  Setting,
  User,
  UserFilled,
  Menu,
  OfficeBuilding,
  Avatar,
  Calendar,
  Tickets,
  Ticket,
  Plus,
  CirclePlus,
  List,
  FirstAidKit,
  Clock,
  Document,
  Memo,
  Notebook,
  Box,
  Money,
  Stamp,
  Fold,
  Expand,
  ArrowDown,
  SwitchButton,
} from '@element-plus/icons-vue'
import { getMenuTreeByRole } from '@/api/menu'
import { useUserStore } from '@/store/user'
import PatientLayout from './PatientLayout.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isPatient = computed(() => userStore.userInfo?.roleKey === 'patient')

const isCollapsed = ref(false)
const menuList = ref([])

const iconMap = {
  HomeFilled,
  Setting,
  User,
  UserFilled,
  Menu,
  OfficeBuilding,
  Avatar,
  Calendar,
  Tickets,
  Ticket,
  Plus,
  CirclePlus,
  List,
  FirstAidKit,
  Clock,
  Document,
  Memo,
  Notebook,
  Box,
  Money,
  Stamp,
}

const activeMenu = computed(() => route.path)

const avatarUrl = computed(() => {
  if (!userStore.userInfo.avatar) return ''
  return `http://localhost:8083/files/${userStore.userInfo.avatar}`
})

const breadcrumbItems = computed(() => {
  return route.matched.filter(item => item.meta?.title || item.name)
})

function getIcon(iconName) {
  return iconMap[iconName] || Document
}

function toggleCollapse() {
  isCollapsed.value = !isCollapsed.value
}

function handleMenuSelect(index) {
  router.push(index)
}

function handleDropdown(command) {
  if (command === 'profile') {
    router.push('/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(() => {
      userStore.logout()
      router.push('/login')
      ElMessage.success('已退出登录')
    }).catch(() => {})
  }
}

async function loadMenus() {
  if (isPatient.value) return
  try {
    const res = await getMenuTreeByRole()
    menuList.value = res.data || []
  } catch (err) {
    console.error('加载菜单失败:', err)
  }
}

onMounted(() => {
  loadMenus()
})
</script>

<style scoped>
.layout-container {
  display: flex;
  min-height: 100vh;
  background: #f5f7fa;
}

/* ===== Sidebar ===== */
.sidebar {
  width: 220px;
  height: 100vh;
  position: fixed;
  left: 0;
  top: 0;
  z-index: 1000;
  background: linear-gradient(180deg, #2c3e50, #1a252f);
  color: #fff;
  display: flex;
  flex-direction: column;
  transition: width 0.3s ease;
  overflow: hidden;
}

.sidebar.is-collapsed {
  width: 64px;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 18px;
  cursor: pointer;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  flex-shrink: 0;
  gap: 10px;
  overflow: hidden;
  white-space: nowrap;
}

.logo-text {
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 1px;
  color: #e8edf3;
}

/* Menu */
.sidebar-menu {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  border-right: none !important;
}

.sidebar-menu::-webkit-scrollbar {
  width: 4px;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 2px;
}

.sidebar .el-menu {
  background: transparent !important;
  border-right: none !important;
}

.sidebar .el-menu-item,
.sidebar .el-sub-menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.75) !important;
  height: 48px;
  line-height: 48px;
  transition: all 0.2s;
}

.sidebar .el-menu-item:hover,
.sidebar .el-sub-menu :deep(.el-sub-menu__title):hover {
  background: rgba(255, 255, 255, 0.06) !important;
  color: #fff !important;
}

.sidebar .el-menu-item.is-active {
  background: rgba(26, 115, 232, 0.3) !important;
  color: #fff !important;
  border-right: 3px solid #1a73e8;
}

.sidebar .el-sub-menu :deep(.el-menu) {
  background: rgba(0, 0, 0, 0.15) !important;
}

.sidebar .el-sub-menu :deep(.el-sub-menu__icon-arrow) {
  color: rgba(255, 255, 255, 0.5);
}

/* Collapse Button */
.collapse-btn {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.6);
  flex-shrink: 0;
  transition: background 0.2s;
}

.collapse-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}

/* ===== Main Area ===== */
.main-area {
  margin-left: 220px;
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left 0.3s ease;
}

.main-area.is-collapsed {
  margin-left: 64px;
}

/* Header */
.header {
  height: 60px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  position: sticky;
  top: 0;
  z-index: 900;
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.collapse-toggle {
  cursor: pointer;
  color: #606266;
  transition: color 0.2s;
}

.collapse-toggle:hover {
  color: #1a73e8;
}

.breadcrumb {
  font-size: 14px;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
  gap: 8px;
}

.user-info:hover {
  background: #f5f7fa;
}

.user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e8edf3;
}

.default-avatar {
  color: #909399;
  background: #e8edf3;
  border-radius: 50%;
  padding: 4px;
}

.username {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* Content */
.content-wrapper {
  flex: 1;
  padding: 20px;
  background: #f5f7fa;
}
</style>
