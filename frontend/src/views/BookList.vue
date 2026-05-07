<template>
  <div class="space-y-5">
    <!-- Search Bar -->
    <div class="bg-white rounded-xl border border-gray-100 p-5 shadow-sm">
      <div class="flex flex-wrap gap-4 items-end">
        <div class="flex-1 min-w-[200px]">
          <label class="block text-sm font-medium text-gray-600 mb-1">关键词搜索</label>
          <el-input v-model="searchParams.keyword" placeholder="书名 / 作者 / ISBN" clearable
            :prefix-icon="Search" @keyup.enter="handleSearch" />
        </div>
        <div class="w-48">
          <label class="block text-sm font-medium text-gray-600 mb-1">分类</label>
          <el-select v-model="searchParams.category" placeholder="全部分类" clearable class="w-full">
            <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
          </el-select>
        </div>
        <div>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
      </div>
    </div>

    <!-- Book Cards -->
    <div v-loading="loading">
      <div v-if="books.length === 0 && !loading" class="bg-white rounded-xl border border-gray-100 p-16 text-center shadow-sm">
        <el-icon :size="64" class="text-gray-300 mb-4"><Notebook /></el-icon>
        <p class="text-gray-400 text-lg">暂无图书数据</p>
      </div>

      <div v-else class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-5">
        <div v-for="book in books" :key="book.id"
          class="bg-white rounded-xl border border-gray-100 p-5 shadow-sm hover:shadow-md transition-all group">
          <div class="flex gap-4">
            <div class="w-20 h-28 bg-gradient-to-br from-blue-100 to-blue-50 rounded-lg flex items-center justify-center flex-shrink-0">
              <el-icon :size="32" color="#3b82f6"><Notebook /></el-icon>
            </div>
            <div class="flex-1 min-w-0">
              <h3 class="font-semibold text-gray-800 truncate text-base mb-1">{{ book.title }}</h3>
              <p class="text-sm text-gray-500 mb-1">{{ book.author || '未知作者' }}</p>
              <p class="text-xs text-gray-400 mb-2">{{ book.publisher || '' }}</p>
              <div class="flex items-center gap-2 mb-2">
                <el-tag size="small" type="info">{{ book.category || '未分类' }}</el-tag>
                <el-tag size="small" :type="book.availableCount > 0 ? 'success' : 'danger'">
                  可借 {{ book.availableCount }} / {{ book.totalCount }}
                </el-tag>
              </div>
              <p class="text-xs text-gray-400" v-if="book.location">馆藏: {{ book.location }}</p>
            </div>
          </div>
          <div class="mt-4 pt-3 border-t border-gray-50 flex items-center justify-between">
            <el-button size="small" text type="primary" @click="showDetail(book)">详情</el-button>
            <el-button size="small" type="primary" :disabled="book.availableCount <= 0 || book.status === 0"
              @click="handleBorrow(book)">
              {{ book.availableCount > 0 ? '借阅' : '暂无库存' }}
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Pagination -->
    <div class="flex justify-center" v-if="total > 0">
      <el-pagination background layout="prev, pager, next, total" :total="total"
        :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadBooks" />
    </div>

    <!-- Book Detail Dialog -->
    <el-dialog v-model="detailVisible" :title="currentBook?.title" width="560px" destroy-on-close>
      <div class="space-y-3" v-if="currentBook">
        <div class="grid grid-cols-2 gap-3">
          <div><span class="text-gray-500">ISBN：</span>{{ currentBook.isbn || '-' }}</div>
          <div><span class="text-gray-500">作者：</span>{{ currentBook.author || '-' }}</div>
          <div><span class="text-gray-500">出版社：</span>{{ currentBook.publisher || '-' }}</div>
          <div><span class="text-gray-500">出版日期：</span>{{ currentBook.publishDate || '-' }}</div>
          <div><span class="text-gray-500">分类：</span>{{ currentBook.category || '-' }}</div>
          <div><span class="text-gray-500">馆藏位置：</span>{{ currentBook.location || '-' }}</div>
          <div><span class="text-gray-500">总数量：</span>{{ currentBook.totalCount }}</div>
          <div><span class="text-gray-500">可借数量：</span>{{ currentBook.availableCount }}</div>
        </div>
        <div v-if="currentBook.description">
          <span class="text-gray-500">简介：</span>
          <p class="text-gray-700 mt-1 leading-relaxed">{{ currentBook.description }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
        <el-button type="primary" v-if="currentBook?.availableCount > 0"
          @click="handleBorrow(currentBook); detailVisible = false">借阅</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Notebook } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const loading = ref(false)
const books = ref([])
const categories = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(9)
const detailVisible = ref(false)
const currentBook = ref(null)

const searchParams = reactive({
  keyword: '',
  category: ''
})

const loadBooks = async () => {
  loading.value = true
  try {
    const res = await request.get('/books', {
      params: {
        page: currentPage.value,
        size: pageSize.value,
        keyword: searchParams.keyword || undefined,
        category: searchParams.category || undefined,
        status: 1
      }
    })
    books.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    // handled
  } finally {
    loading.value = false
  }
}

const loadCategories = async () => {
  try {
    const res = await request.get('/books/categories')
    categories.value = res.data || []
  } catch (e) {
    // handled
  }
}

const handleSearch = () => {
  currentPage.value = 1
  loadBooks()
}

const resetSearch = () => {
  searchParams.keyword = ''
  searchParams.category = ''
  currentPage.value = 1
  loadBooks()
}

const showDetail = (book) => {
  currentBook.value = book
  detailVisible.value = true
}

const handleBorrow = async (book) => {
  try {
    await ElMessageBox.confirm(
      `确定要借阅《${book.title}》吗？借阅期限为30天。`,
      '确认借阅',
      { confirmButtonText: '确定', cancelButtonText: '取消', type: 'info' }
    )
    await request.post('/borrows', { bookId: book.id })
    ElMessage.success('借阅成功')
    loadBooks()
  } catch (e) {
    if (e === 'cancel' || e?.message === 'cancel') return
  }
}

onMounted(() => {
  loadBooks()
  loadCategories()
})
</script>
