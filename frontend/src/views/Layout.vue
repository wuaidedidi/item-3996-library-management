<template>
  <div class="h-screen flex bg-gray-50">
    <!-- Sidebar -->
    <aside class="w-56 bg-white border-r border-gray-200 flex flex-col shadow-sm flex-shrink-0">
      <div class="h-16 flex items-center px-5 border-b border-gray-100">
        <el-icon :size="24" color="#2563eb" class="mr-2"><Collection /></el-icon>
        <span class="font-bold text-lg text-gray-800 truncate">图书馆管理</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        router
        class="flex-1 border-r-0"
        :collapse="false"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>仪表盘</span>
        </el-menu-item>
        <el-menu-item index="/books">
          <el-icon><Search /></el-icon>
          <span>图书检索</span>
        </el-menu-item>

        <el-sub-menu index="admin" v-if="userStore.isAdmin">
          <template #title>
            <el-icon><Setting /></el-icon>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/admin/books">
            <el-icon><Notebook /></el-icon>
            <span>图书管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <el-icon><UserFilled /></el-icon>
            <span>用户管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/borrows">
            <el-icon><List /></el-icon>
            <span>借阅管理</span>
          </el-menu-item>
        </el-sub-menu>

        <el-menu-item index="/my/borrows">
          <el-icon><Reading /></el-icon>
          <span>我的借阅</span>
        </el-menu-item>
        <el-menu-item index="/my/profile">
          <el-icon><Avatar /></el-icon>
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>
    </aside>

    <!-- Main Content -->
    <div class="flex-1 flex flex-col overflow-hidden">
      <!-- Header -->
      <header class="h-16 bg-white border-b border-gray-200 flex items-center justify-between px-6 shadow-sm flex-shrink-0">
        <div class="flex items-center">
          <h2 class="text-lg font-semibold text-gray-700">{{ currentTitle }}</h2>
        </div>
        <div class="flex items-center gap-4">
          <el-dropdown trigger="click" @command="handleCommand">
            <div class="flex items-center cursor-pointer hover:bg-gray-50 rounded-lg px-3 py-1.5 transition-colors">
              <el-avatar :size="32" class="bg-blue-500 mr-2">
                {{ userStore.nickname?.charAt(0) || 'U' }}
              </el-avatar>
              <span class="text-gray-700 font-medium mr-1">{{ userStore.nickname }}</span>
              <el-tag :type="userStore.isAdmin ? 'danger' : 'info'" size="small" class="ml-1">
                {{ userStore.isAdmin ? '管理员' : '读者' }}
              </el-tag>
              <el-icon class="ml-1"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><Avatar /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </header>

      <!-- Page Content -->
      <main class="flex-1 overflow-auto p-6">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessageBox } from 'element-plus'
import {
  Collection, DataBoard, Search, Setting, Notebook,
  UserFilled, List, Reading, Avatar, ArrowDown, SwitchButton
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const currentTitle = computed(() => route.meta?.title || '仪表盘')

const handleCommand = (command) => {
  if (command === 'profile') {
    router.push('/my/profile')
  } else if (command === 'logout') {
    ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      userStore.logout()
      router.push('/login')
    }).catch(() => {})
  }
}
</script>

<style scoped>
.el-menu {
  border-right: none;
}
.el-menu-item.is-active {
  background-color: #eff6ff;
  color: #2563eb;
}
.el-menu-item:hover {
  background-color: #f8fafc;
}
</style>
