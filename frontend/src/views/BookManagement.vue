<template>
  <div class="space-y-5">
    <!-- Search & Actions -->
    <div class="bg-white rounded-xl border border-gray-100 p-5 shadow-sm">
      <div class="flex flex-wrap gap-4 items-end justify-between">
        <div class="flex flex-wrap gap-4 items-end">
          <div class="w-56">
            <el-input v-model="searchKeyword" placeholder="书名/作者/ISBN" clearable :prefix-icon="Search" @keyup.enter="handleSearch" />
          </div>
          <div class="w-40">
            <el-select v-model="searchCategory" placeholder="全部分类" clearable>
              <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
            </el-select>
          </div>
          <el-button type="primary" @click="handleSearch" :icon="Search">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>
        <el-button type="primary" @click="openDialog(null)" :icon="Plus">添加图书</el-button>
      </div>
    </div>

    <!-- Table -->
    <div class="bg-white rounded-xl border border-gray-100 shadow-sm">
      <el-table :data="books" v-loading="loading" stripe class="w-full" row-class-name="text-sm">
        <el-table-column prop="isbn" label="ISBN" width="140" show-overflow-tooltip />
        <el-table-column prop="title" label="书名" min-width="160" show-overflow-tooltip />
        <el-table-column prop="author" label="作者" width="120" show-overflow-tooltip />
        <el-table-column prop="category" label="分类" width="100" />
        <el-table-column prop="publisher" label="出版社" width="130" show-overflow-tooltip />
        <el-table-column label="库存" width="100" align="center">
          <template #default="{ row }">
            <span :class="row.availableCount > 0 ? 'text-green-600' : 'text-red-500'">
              {{ row.availableCount }} / {{ row.totalCount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="位置" width="120" show-overflow-tooltip />
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '上架' : '下架' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right" align="center">
          <template #default="{ row }">
            <el-button size="small" text type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button size="small" text type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="flex justify-center p-4" v-if="total > 0">
        <el-pagination background layout="prev, pager, next, total" :total="total"
          :page-size="pageSize" v-model:current-page="currentPage" @current-change="loadBooks" />
      </div>
    </div>

    <!-- Add/Edit Dialog -->
    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑图书' : '添加图书'" width="640px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px" label-position="right">
        <div class="grid grid-cols-2 gap-x-4">
          <el-form-item label="书名" prop="title">
            <el-input v-model="form.title" placeholder="请输入书名" />
          </el-form-item>
          <el-form-item label="ISBN" prop="isbn">
            <el-input v-model="form.isbn" placeholder="请输入ISBN" />
          </el-form-item>
          <el-form-item label="作者" prop="author">
            <el-input v-model="form.author" placeholder="请输入作者" />
          </el-form-item>
          <el-form-item label="出版社">
            <el-input v-model="form.publisher" placeholder="请输入出版社" />
          </el-form-item>
          <el-form-item label="出版日期">
            <el-date-picker v-model="form.publishDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" class="w-full" />
          </el-form-item>
          <el-form-item label="分类" prop="category">
            <el-select v-model="form.category" placeholder="选择分类" filterable allow-create class="w-full">
              <el-option v-for="cat in categories" :key="cat" :label="cat" :value="cat" />
            </el-select>
          </el-form-item>
          <el-form-item label="总数量" prop="totalCount">
            <el-input-number v-model="form.totalCount" :min="1" :max="9999" class="w-full" />
          </el-form-item>
          <el-form-item label="馆藏位置">
            <el-input v-model="form.location" placeholder="如：A区-1层-01架" />
          </el-form-item>
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :label="1">上架</el-radio>
              <el-radio :label="0">下架</el-radio>
            </el-radio-group>
          </el-form-item>
        </div>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入图书简介" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Plus } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '../utils/request'

const loading = ref(false)
const submitting = ref(false)
const books = ref([])
const categories = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')
const searchCategory = ref('')
const dialogVisible = ref(false)
const isEdit = ref(false)
const editId = ref(null)
const formRef = ref(null)

const defaultForm = {
  title: '', isbn: '', author: '', publisher: '', publishDate: '',
  category: '', description: '', totalCount: 1, location: '', status: 1
}
const form = reactive({ ...defaultForm })

const rules = {
  title: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  category: [{ required: true, message: '请选择分类', trigger: 'change' }],
  totalCount: [{ required: true, message: '请输入总数量', trigger: 'blur' }]
}

const loadBooks = async () => {
  loading.value = true
  try {
    const res = await request.get('/books', {
      params: { page: currentPage.value, size: pageSize.value, keyword: searchKeyword.value || undefined, category: searchCategory.value || undefined }
    })
    books.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {} finally { loading.value = false }
}

const loadCategories = async () => {
  try {
    const res = await request.get('/books/categories')
    categories.value = res.data || []
  } catch (e) {}
}

const handleSearch = () => { currentPage.value = 1; loadBooks() }
const resetSearch = () => { searchKeyword.value = ''; searchCategory.value = ''; handleSearch() }

const openDialog = (row) => {
  isEdit.value = !!row
  editId.value = row?.id || null
  Object.assign(form, row ? { ...row } : { ...defaultForm })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid) return
  submitting.value = true
  try {
    if (isEdit.value) {
      await request.put(`/books/${editId.value}`, form)
    } else {
      await request.post('/books', form)
    }
    ElMessage.success(isEdit.value ? '更新成功' : '添加成功')
    dialogVisible.value = false
    loadBooks()
    loadCategories()
  } catch (e) {} finally { submitting.value = false }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除《${row.title}》吗？`, '确认删除', { type: 'warning' })
    await request.delete(`/books/${row.id}`)
    ElMessage.success('删除成功')
    loadBooks()
  } catch (e) { if (e === 'cancel') return }
}

onMounted(() => { loadBooks(); loadCategories() })
</script>
