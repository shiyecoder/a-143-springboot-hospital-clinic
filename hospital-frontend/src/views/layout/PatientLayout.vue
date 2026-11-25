<template>
  <div class="patient-layout">
    <header class="top-nav">
      <div class="nav-inner">
        <div class="nav-left" @click="$router.push('/')">
          <svg class="nav-logo" viewBox="0 0 40 40" xmlns="http://www.w3.org/2000/svg">
            <rect x="16" y="4" width="8" height="32" rx="1.5" fill="#1a73e8"/>
            <rect x="4" y="16" width="32" height="8" rx="1.5" fill="#1a73e8"/>
          </svg>
          <span class="nav-title">智能医院门诊管理系统</span>
        </div>

        <nav class="nav-center">
          <div
            v-for="menu in flatMenus"
            :key="menu.id"
            class="nav-item"
            :class="{ active: isActive(menu.path) }"
            @click="$router.push(menu.path)"
          >
            <el-icon :size="16"><component :is="getIcon(menu.icon)" /></el-icon>
            <span>{{ menu.menuName }}</span>
          </div>
        </nav>

        <div class="nav-right">
          <el-dropdown trigger="click" @command="handleDropdown">
            <div class="user-block">
              <img v-if="userStore.userInfo.avatar" :src="avatarUrl" class="avatar" alt="" />
              <el-icon v-else :size="32" class="avatar-default"><Avatar /></el-icon>
              <span class="nick">{{ userStore.userInfo.realName || userStore.userInfo.username }}</span>
              <el-icon :size="12"><ArrowDown /></el-icon>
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
    </header>

    <main class="patient-main">
      <router-view />
    </main>

    <footer class="patient-footer">
      <span>智能医院门诊管理系统 &copy; {{ new Date().getFullYear() }}</span>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  HomeFilled, User, Avatar, ArrowDown, SwitchButton,
  Calendar, Tickets, Ticket, Document, Money, List,
  FirstAidKit, Clock, Memo, Notebook, Box, Stamp,
  Setting, UserFilled, Menu, OfficeBuilding, Plus, CirclePlus,
  Fold, Expand
} from '@element-plus/icons-vue'
import { getMenuTreeByRole } from '@/api/menu'
import { useUserStore } from '@/store/user'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const menuList = ref([])

const iconMap = {
  HomeFilled, Setting, User, UserFilled, Menu, OfficeBuilding,
  Avatar, Calendar, Tickets, Ticket, Plus, CirclePlus, List,
  FirstAidKit, Clock, Document, Memo, Notebook, Box, Money, Stamp,
  Fold, Expand
}

const avatarUrl = computed(() => {
  if (!userStore.userInfo.avatar) return ''
  return `http://localhost:8083/files/${userStore.userInfo.avatar}`
})

const flatMenus = computed(() => {
  const items = []
  for (const menu of menuList.value) {
    if (menu.children && menu.children.length) {
      items.push(...menu.children)
    } else {
      items.push(menu)
    }
  }
  return items
})

function getIcon(iconName) {
  return iconMap[iconName] || Document
}

function isActive(path) {
  return route.path === path || route.path.startsWith(path + '/')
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
.patient-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f0f2f5;
}

/* ===== Top Nav ===== */
.top-nav {
  height: 60px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.nav-inner {
  max-width: 1400px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  padding: 0 24px;
}

.nav-left {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  flex-shrink: 0;
  margin-right: 40px;
}

.nav-logo {
  width: 28px;
  height: 28px;
}

.nav-title {
  font-size: 16px;
  font-weight: 600;
  color: #1a1a2e;
  white-space: nowrap;
}

/* Center menu */
.nav-center {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 4px;
  overflow-x: auto;
}

.nav-center::-webkit-scrollbar {
  display: none;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  border-radius: 6px;
  font-size: 14px;
  color: #606266;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.2s;
}

.nav-item:hover {
  color: #1a73e8;
  background: #e8f0fe;
}

.nav-item.active {
  color: #1a73e8;
  background: #e8f0fe;
  font-weight: 500;
}

/* Right user area */
.nav-right {
  flex-shrink: 0;
  margin-left: 24px;
}

.user-block {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 6px;
  transition: background 0.2s;
}

.user-block:hover {
  background: #f5f7fa;
}

.avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #e8edf3;
}

.avatar-default {
  color: #909399;
  background: #e8edf3;
  border-radius: 50%;
  padding: 3px;
}

.nick {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* ===== Main Content ===== */
.patient-main {
  flex: 1;
  max-width: 1400px;
  width: 100%;
  margin: 0 auto;
  padding: 24px;
}

/* ===== Footer ===== */
.patient-footer {
  text-align: center;
  padding: 16px 0;
  font-size: 13px;
  color: #909399;
  border-top: 1px solid #e8e8e8;
  background: #fff;
}

@media (max-width: 900px) {
  .nav-title {
    display: none;
  }
  .nav-item span {
    display: none;
  }
  .nav-item {
    padding: 8px 12px;
  }
  .nick {
    display: none;
  }
}
</style>
