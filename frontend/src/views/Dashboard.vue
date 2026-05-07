<template>
  <div class="space-y-6">
    <!-- Stats Cards -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-5">
      <div v-for="item in statCards" :key="item.label"
        class="bg-white rounded-xl border border-gray-100 p-5 shadow-sm hover:shadow-md transition-shadow">
        <div class="flex items-center justify-between">
          <div>
            <p class="text-sm text-gray-500 mb-1">{{ item.label }}</p>
            <p class="text-3xl font-bold" :style="{ color: item.color }">{{ item.value }}</p>
          </div>
          <div class="w-12 h-12 rounded-xl flex items-center justify-center" :style="{ backgroundColor: item.bg }">
            <el-icon :size="24" :color="item.color"><component :is="item.icon" /></el-icon>
          </div>
        </div>
      </div>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-2 gap-6">
      <!-- Quick Actions -->
      <div class="bg-white rounded-xl border border-gray-100 p-6 shadow-sm">
        <h3 class="text-lg font-semibold text-gray-800 mb-4">快捷操作</h3>
        <div class="grid grid-cols-2 gap-3">
          <el-button class="h-14 rounded-xl" @click="$router.push('/books')">
            <el-icon :size="20" class="mr-2"><Search /></el-icon>
            <span class="text-sm">图书检索</span>
          </el-button>
          <el-button class="h-14 rounded-xl" @click="$router.push('/my/borrows')">
            <el-icon :size="20" class="mr-2"><Reading /></el-icon>
            <span class="text-sm">我的借阅</span>
          </el-button>
          <el-button class="h-14 rounded-xl" v-if="userStore.isAdmin" @click="$router.push('/admin/books')">
            <el-icon :size="20" class="mr-2"><Notebook /></el-icon>
            <span class="text-sm">图书管理</span>
          </el-button>
          <el-button class="h-14 rounded-xl" @click="$router.push('/my/profile')">
            <el-icon :size="20" class="mr-2"><Avatar /></el-icon>
            <span class="text-sm">个人中心</span>
          </el-button>
        </div>
      </div>

      <!-- Recent Borrows -->
      <div class="bg-white rounded-xl border border-gray-100 p-6 shadow-sm">
        <h3 class="text-lg font-semibold text-gray-800 mb-4">我的当前借阅</h3>
        <div v-if="myBorrows.length === 0" class="text-center py-8 text-gray-400">
          <el-icon :size="48" class="mb-2"><Reading /></el-icon>
          <p>暂无借阅记录</p>
        </div>
        <div v-else class="space-y-3">
          <div v-for="record in myBorrows" :key="record.id"
            class="flex items-center justify-between p-3 bg-gray-50 rounded-lg">
            <div class="flex-1 min-w-0 mr-3">
              <p class="text-sm font-medium text-gray-800 truncate">{{ record.bookTitle }}</p>
              <p class="text-xs text-gray-500">应还：{{ formatDate(record.dueDate) }}</p>
            </div>
            <el-tag :type="isOverdue(record.dueDate) ? 'danger' : 'success'" size="small">
              {{ isOverdue(record.dueDate) ? '已逾期' : '借阅中' }}
            </el-tag>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import { Search, Reading, Notebook, Avatar } from '@element-plus/icons-vue'
import request from '../utils/request'

const userStore = useUserStore()
const stats = ref({})
const myBorrows = ref([])

const statCards = computed(() => [
  { label: '图书总量', value: stats.value.totalBooks || 0, icon: 'Notebook', color: '#2563eb', bg: '#eff6ff' },
  { label: '在架图书', value: stats.value.availableBooks || 0, icon: 'Collection', color: '#059669', bg: '#ecfdf5' },
  { label: '借出数量', value: stats.value.borrowedCount || 0, icon: 'Reading', color: '#d97706', bg: '#fffbeb' },
  { label: '今日借阅', value: stats.value.todayBorrows || 0, icon: 'TrendCharts', color: '#7c3aed', bg: '#f5f3ff' }
])

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleDateString('zh-CN')
}

const isOverdue = (dueDate) => {
  return new Date(dueDate) < new Date()
}

onMounted(async () => {
  try {
    const [statsRes, borrowsRes] = await Promise.all([
      request.get('/borrows/stats'),
      request.get('/borrows/my', { params: { page: 1, size: 5, status: 'BORROWED' } })
    ])
    stats.value = statsRes.data
    myBorrows.value = borrowsRes.data?.records || []
  } catch (e) {
    // handled by interceptor
  }
})
</script>
