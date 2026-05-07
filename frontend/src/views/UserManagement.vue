<template>
  <div class="space-y-5">
    <!-- Search -->
    <div class="bg-white rounded-xl border border-gray-100 p-5 shadow-sm">
      <div class="flex flex-wrap gap-4 items-end">
        <div class="w-56">
          <el-input v-model="searchKeyword" placeholder="用户名/昵称/邮箱" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
        </div>
        <div class="w-36">
          <el-select v-model="searchRole" placeholder="全部角色" clearable>
            <el-option label="管理员" value="ADMIN" />
            <el-option label="普通用户" value="USER" />
          </el-select>
        </div>
        <div class="w-36">
          <el-select v-model="searchStatus" placeholder="全部状态" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </div>
        <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </div>

    <!-- Table -->
    <div class="bg-white rounded-xl border border-gray-100 shadow-sm">
      <el-table :data="users" v-loading="loading" stripe class="w-full" row-class-name="text-sm">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="角色" width="110" align="center">
          <template #default="{ row }">
            <el-select v-model="row.role" size="small" :disabled="row.id === currentUserId"
              @change="handleRoleChange(row)" class="w-24">
              <el-option label="管理员" value="ADMIN" />
              <el-option label="普通用户" value="USER" />
            </el-select>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0"
              :disabled="row.id === currentUserId" @change="handleStatusChange(row)" />
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="170">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="80" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" text type="danger" :disabled="row.id === currentUserId"
              @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="flex justify-center p-4" v-if="total > 0">
        <el-pagination background layout="prev, pager, next, total" :total="total"
          :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadUsers" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../stores/user'
import request from '../utils/request'

const userStore = useUserStore()
const currentUserId = computed(() => userStore.user?.id)
const loading = ref(false)
const users = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchRole = ref('')
const searchStatus = ref('')

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const loadUsers = async () => {
  loading.value = true
  try {
    const res = await request.get('/users', {
      params: {
        page: currentPage.value, size: pageSize.value,
        keyword: searchKeyword.value || undefined,
        role: searchRole.value || undefined,
        status: searchStatus.value !== '' ? searchStatus.value : undefined
      }
    })
    users.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {} finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; loadUsers() }
const resetSearch = () => { searchKeyword.value = ''; searchRole.value = ''; searchStatus.value = ''; handleSearch() }

const handleRoleChange = async (row) => {
  try {
    await request.put(`/users/${row.id}/role`, { role: row.role })
    ElMessage.success('角色更新成功')
  } catch (e) { loadUsers() }
}

const handleStatusChange = async (row) => {
  try {
    await request.put(`/users/${row.id}/status`, { status: row.status })
    ElMessage.success('状态更新成功')
  } catch (e) { loadUsers() }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除用户「${row.username}」吗？此操作不可恢复。`, '确认删除', { type: 'warning' })
    await request.delete(`/users/${row.id}`)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (e) { if (e === 'cancel') return }
}

onMounted(() => loadUsers())
</script>
