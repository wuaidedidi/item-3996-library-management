<template>
  <div class="max-w-3xl mx-auto space-y-6">
    <!-- Profile Card -->
    <div class="bg-white rounded-xl border border-gray-100 shadow-sm overflow-hidden">
      <div class="bg-gradient-to-r from-blue-500 to-blue-600 h-28 relative">
        <div class="absolute -bottom-10 left-8">
          <div class="w-20 h-20 rounded-2xl bg-white shadow-lg flex items-center justify-center text-3xl font-bold text-blue-600 border-4 border-white">
            {{ user?.nickname?.charAt(0) || user?.username?.charAt(0) || 'U' }}
          </div>
        </div>
      </div>
      <div class="pt-14 px-8 pb-6">
        <div class="flex items-center gap-3 mb-1">
          <h2 class="text-xl font-bold text-gray-800">{{ user?.nickname || user?.username }}</h2>
          <el-tag :type="user?.role === 'ADMIN' ? 'danger' : 'info'" size="small">
            {{ user?.role === 'ADMIN' ? '管理员' : '普通用户' }}
          </el-tag>
        </div>
        <p class="text-gray-500 text-sm">@{{ user?.username }}</p>
      </div>
    </div>

    <!-- Edit Profile -->
    <div class="bg-white rounded-xl border border-gray-100 p-6 shadow-sm">
      <h3 class="text-lg font-semibold text-gray-800 mb-5">编辑个人资料</h3>
      <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-width="80px" label-position="right">
        <el-form-item label="用户名">
          <el-input :model-value="user?.username" disabled />
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="profileForm.nickname" placeholder="请输入昵称" clearable />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="profileForm.email" placeholder="选填" clearable />
        </el-form-item>
        <el-form-item label="手机号" prop="phone">
          <el-input v-model="profileForm.phone" placeholder="选填" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="profileLoading" @click="handleUpdateProfile">保存修改</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- Change Password -->
    <div class="bg-white rounded-xl border border-gray-100 p-6 shadow-sm">
      <h3 class="text-lg font-semibold text-gray-800 mb-5">修改密码</h3>
      <el-form ref="passwordFormRef" :model="passwordForm" :rules="passwordRules" label-width="80px" label-position="right">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="6-20个字符" />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="再次输入新密码" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="passwordLoading" @click="handleChangePassword">修改密码</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { useUserStore } from '../stores/user'
import { ElMessage } from 'element-plus'
import request from '../utils/request'

const userStore = useUserStore()
const user = computed(() => userStore.user)
const profileFormRef = ref(null)
const passwordFormRef = ref(null)
const profileLoading = ref(false)
const passwordLoading = ref(false)

const profileForm = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateEmail = (rule, value, callback) => {
  if (!value || value === '') { callback() }
  else if (!/^[\w.-]+@[\w.-]+\.\w{2,}$/.test(value)) { callback(new Error('邮箱格式不正确')) }
  else { callback() }
}

const validatePhone = (rule, value, callback) => {
  if (!value || value === '') { callback() }
  else if (!/^1[3-9]\d{9}$/.test(value)) { callback(new Error('手机号格式不正确')) }
  else { callback() }
}

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) { callback(new Error('两次输入的密码不一致')) }
  else { callback() }
}

const profileRules = {
  email: [{ validator: validateEmail, trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const initProfileForm = () => {
  if (user.value) {
    profileForm.nickname = user.value.nickname || ''
    profileForm.email = user.value.email || ''
    profileForm.phone = user.value.phone || ''
  }
}

watch(user, initProfileForm, { immediate: true })

const handleUpdateProfile = async () => {
  const valid = await profileFormRef.value?.validate().catch(() => false)
  if (!valid) return

  profileLoading.value = true
  try {
    const res = await request.put('/users/me', {
      nickname: profileForm.nickname || undefined,
      email: profileForm.email || undefined,
      phone: profileForm.phone || undefined
    })
    userStore.updateLocalUser(res.data)
    ElMessage.success('资料更新成功')
  } catch (e) {} finally { profileLoading.value = false }
}

const handleChangePassword = async () => {
  const valid = await passwordFormRef.value?.validate().catch(() => false)
  if (!valid) return

  passwordLoading.value = true
  try {
    await request.put('/users/password', {
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    ElMessage.success('密码修改成功')
    passwordForm.oldPassword = ''
    passwordForm.newPassword = ''
    passwordForm.confirmPassword = ''
    passwordFormRef.value?.resetFields()
  } catch (e) {} finally { passwordLoading.value = false }
}

onMounted(() => {
  userStore.fetchCurrentUser()
})
</script>
