<template>
  <div class="space-y-5">
    <!-- Search -->
    <div class="bg-white rounded-xl border border-gray-100 p-5 shadow-sm">
      <div class="flex flex-wrap gap-4 items-end">
        <div class="w-56">
          <el-input v-model="searchKeyword" placeholder="书名/用户名" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
        </div>
        <div class="w-40">
          <el-select v-model="searchStatus" placeholder="全部状态" clearable>
            <el-option label="借阅中" value="BORROWED" />
            <el-option label="已归还" value="RETURNED" />
          </el-select>
        </div>
        <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
        <el-button @click="resetSearch">重置</el-button>
      </div>
    </div>

    <!-- Table -->
    <div class="bg-white rounded-xl border border-gray-100 shadow-sm">
      <el-table :data="records" v-loading="loading" stripe class="w-full" row-class-name="text-sm">
        <el-table-column prop="id" label="ID" width="60" align="center" />
        <el-table-column label="借阅人" width="120">
          <template #default="{ row }">
            <span>{{ row.nickname || row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="bookTitle" label="图书名称" min-width="180" show-overflow-tooltip />
        <el-table-column prop="bookIsbn" label="ISBN" width="140" show-overflow-tooltip />
        <el-table-column label="借阅日期" width="170">
          <template #default="{ row }">{{ formatDate(row.borrowDate) }}</template>
        </el-table-column>
        <el-table-column label="应还日期" width="170">
          <template #default="{ row }">
            <span :class="isOverdue(row) ? 'text-red-500 font-medium' : ''">
              {{ formatDate(row.dueDate) }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="归还日期" width="170">
          <template #default="{ row }">{{ row.returnDate ? formatDate(row.returnDate) : '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row)" size="small">{{ getStatusText(row) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" fixed="right" align="center">
          <template #default="{ row }">
            <el-button v-if="row.status === 'BORROWED'" size="small" type="primary" text @click="handleReturn(row)">
              归还
            </el-button>
            <span v-else class="text-gray-400 text-sm">-</span>
          </template>
        </el-table-column>
      </el-table>
      <div class="flex justify-center p-4" v-if="total > 0">
        <el-pagination background layout="prev, pager, next, total" :total="total"
          :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadRecords" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const loading = ref(false)
const records = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchStatus = ref('')

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  return new Date(dateStr).toLocaleString('zh-CN')
}

const isOverdue = (row) => {
  return row.status === 'BORROWED' && new Date(row.dueDate) < new Date()
}

const getStatusType = (row) => {
  if (row.status === 'RETURNED') return 'success'
  if (isOverdue(row)) return 'danger'
  return 'warning'
}

const getStatusText = (row) => {
  if (row.status === 'RETURNED') return '已归还'
  if (isOverdue(row)) return '已逾期'
  return '借阅中'
}

const loadRecords = async () => {
  loading.value = true
  try {
    const res = await request.get('/borrows', {
      params: {
        page: currentPage.value, size: pageSize.value,
        status: searchStatus.value || undefined,
        keyword: searchKeyword.value || undefined
      }
    })
    records.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {} finally { loading.value = false }
}

const handleSearch = () => { currentPage.value = 1; loadRecords() }
const resetSearch = () => { searchKeyword.value = ''; searchStatus.value = ''; handleSearch() }

const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要归还「${row.nickname || row.username}」借阅的《${row.bookTitle}》吗？`,
      '确认归还', { type: 'info' }
    )
    await request.put(`/borrows/${row.id}/return`)
    ElMessage.success('归还成功')
    loadRecords()
  } catch (e) { if (e === 'cancel') return }
}

onMounted(() => loadRecords())
</script>
