<template>
  <div class="layout-container">
    <div class="sidebar-wrapper" :class="{ 'is-collapsed': isCollapse }">
      <div class="logo-area">
        <el-icon :size="24" color="#409EFF">
          <House />
        </el-icon>
        <span v-show="!isCollapse" class="logo-title">酒店管理系统</span>
      </div>

      <el-menu :default-active="$route.path" :collapse="isCollapse" :collapse-transition="false" class="side-menu"
        router>
        <template v-for="item in menuItems" :key="item.path">
          <el-sub-menu v-if="item.children && item.children.length > 0" :index="item.path">
            <template #title>
              <el-icon>
                <component :is="item.icon" />
              </el-icon>
              <span>{{ item.title }}</span>
            </template>
            <el-menu-item v-for="sub in item.children" :key="sub.path" :index="sub.path">
              <span>{{ sub.title }}</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item v-else :index="item.path">
            <el-icon>
              <component :is="item.icon" />
            </el-icon>
            <template #title>
              <span>{{ item.title }}</span>
              <el-badge v-if="item.path === '/user/messagecenter' && unreadMsgCount > 0" :value="unreadMsgCount"
                :max="99" class="menu-badge" />
            </template>
          </el-menu-item>
        </template>
      </el-menu>

      <div class="collapse-btn" @click="toggleCollapse">
        <el-icon>
          <component :is="isCollapse ? 'Expand' : 'Fold'" />
        </el-icon>
      </div>
    </div>

    <div class="main-wrapper" :style="{ marginLeft: isCollapse ? '64px' : '200px' }">
      <div class="header-bar">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/home' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title || '当前页面' }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="header-right">
          <el-dropdown trigger="click">
            <div class="user-dropdown">
              <el-avatar :size="32" :src="userAvatar" />
              <span class="user-name">{{ userName }}</span>
              <el-icon>
                <ArrowDown />
              </el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goProfile">
                  <el-icon>
                    <User />
                  </el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout" class="logout-text">
                  <el-icon>
                    <SwitchButton />
                  </el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <div class="content-scroll">
        <router-view />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User, Money, House, Document, List,
  SwitchButton, ArrowDown, Expand, Fold, Ticket, Bell
} from '@element-plus/icons-vue'
import { useTokenStore } from '@/stores/token.js'
import { logoutService, getMenusService } from '@/api/user.js'
// 导入全局未读数
import { unreadMsgCount } from '@/api/useWebSocket'

const router = useRouter()
const tokenStore = useTokenStore()

/* ===== 状态定义 ===== */
const isCollapse = ref(false)
const userName = ref('')
const userAvatar = ref('https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png')
const menuItems = ref([])

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

// 基础菜单（普通用户）
const defaultMenuItems = [
  { title: '酒店详情', path: '/Hotel/Info', icon: House },
  { title: '个人首页', path: '/user/self', icon: User },
  { title: '订单管理', path: '/myself/order', icon: Ticket },
  { title: '评论管理', path: '/myself/review', icon: Document }
]



const appendCommonMenus = (menus) => {
  const userInfo = tokenStore.userInfo;
  const roles = userInfo?.roles || [];
  const isAdmin = roles.includes('ADMIN') || roles.includes('HOTEL_MANAGER');

  const hasMessageCenter = menus.some(m => m.path === '/user/messagecenter');
  if (!hasMessageCenter) {
    menus.push({
      title: '消息中心',
      path: '/user/messagecenter',
      icon: Bell
    });
  }

  if (!isAdmin) {
    menus.push({
      title: '酒店入驻',
      path: '/user/apply-hotel',
      icon: Money
    });
  }

  return menus;
};

const formatMenuItems = (menus) => {
  return menus.map(item => {
    const menuItem = {
      title: item.permissionName,
      path: item.url,
      icon: getIcon(item.permissionKey),
    }
    if (item.children && item.children.length > 0) {
      menuItem.children = formatMenuItems(item.children)
    }
    return menuItem
  })
}


const getIcon = (key) => {
  if (key?.includes('hotel')) return House
  if (key?.includes('user')) return User
  if (key?.includes('order')) return List
  return Document
}

const handleLogout = async () => {
  const userId = tokenStore.userInfo?.id
  const res = await logoutService(userId)
  if (res.code === 200) {
    localStorage.clear()
    tokenStore.clearToken()
    ElMessage.success('已退出登录')
    router.replace('/login')
  }
}

const goProfile = () => router.push('/user/self')

onMounted(async () => {
  const userInfo = tokenStore.userInfo
  if (userInfo) {
    userName.value = userInfo.username
    if (userInfo.avatar) userAvatar.value = userInfo.avatar
  }

  const roles = userInfo?.roles || []
  const isAdmin = roles.includes('ADMIN') || roles.includes('HOTEL_MANAGER')

  let baseMenus = []
  if (isAdmin) {
    try {
      const res = await getMenusService()
      baseMenus = res.code === 200 ? formatMenuItems(res.data) : [...defaultMenuItems]

      console.log("menus:", baseMenus);

    } catch (e) {
      baseMenus = [...defaultMenuItems]
    }
  } else {
    baseMenus = [...defaultMenuItems]
  }

  menuItems.value = appendCommonMenus(baseMenus)
})
</script>

<style scoped>
.layout-container {
  display: flex;
  width: 100%;
  min-height: 100vh;
  background-color: #f0f2f5;
}

.sidebar-wrapper {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: 200px;
  background-color: #ffffff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.05);
  transition: width 0.3s;
  z-index: 1001;
  display: flex;
  flex-direction: column;
}

.sidebar-wrapper.is-collapsed {
  width: 64px;
}

.logo-area {
  height: 60px;
  display: flex;
  align-items: center;
  padding: 0 20px;
  gap: 12px;
  border-bottom: 1px solid #f0f0f0;
}

.logo-title {
  font-weight: bold;
  font-size: 16px;
  color: #409EFF;
}

.side-menu {
  border-right: none;
  flex: 1;
}

.main-wrapper {
  flex: 1;
  transition: margin-left 0.3s;
  display: flex;
  flex-direction: column;
}

.header-bar {
  height: 60px;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, .08);
}

.user-dropdown {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.menu-badge {
  margin-left: 10px;
}

/* 关键：折叠时隐藏红点文字，避免样式错乱 */
:deep(.el-menu--collapse) .menu-badge {
  display: none;
}

.content-scroll {
  padding: 20px;
  flex: 1;
}

.collapse-btn {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  border-top: 1px solid #f0f0f0;
}
</style>