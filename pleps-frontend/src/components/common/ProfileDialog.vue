<!--
  用户资料弹窗组件
  功能：修改用户名、邮箱、密码
-->
<script setup>
import { ref, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:visible'])

const userStore = useUserStore()

// 当前激活的标签页
const activeTab = ref('profile')

// 加载状态
const savingProfile = ref(false)
const savingPassword = ref(false)

// 个人资料表单
const profileForm = ref({
  username: '',
  email: ''
})
const originalProfile = ref(null)

// 密码修改表单
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})
const showPassword = ref(false)

// 是否有未保存的资料修改
const hasProfileChanges = computed(() => {
  if (!originalProfile.value) return false
  return JSON.stringify(profileForm.value) !== JSON.stringify(originalProfile.value)
})

// 监听弹窗打开，加载用户数据
watch(() => props.visible, (val) => {
  if (val) {
    loadProfile()
    // 重置密码表单
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
    showPassword.value = false
    activeTab.value = 'profile'
  }
})

// 加载用户资料
const loadProfile = () => {
  if (userStore.user) {
    const data = {
      username: userStore.user.username || '',
      email: userStore.user.email || ''
    }
    profileForm.value = { ...data }
    originalProfile.value = { ...data }
  }
}

// 保存个人资料
const saveProfile = async () => {
  if (!profileForm.value.username.trim()) {
    ElMessage.warning('用户名不能为空')
    return
  }
  
  savingProfile.value = true
  try {
    await userStore.updateProfile({
      username: profileForm.value.username,
      email: profileForm.value.email
    })
    originalProfile.value = { ...profileForm.value }
    ElMessage.success('资料已更新')
  } catch (e) {
    ElMessage.error(e.message || '更新失败')
  } finally {
    savingProfile.value = false
  }
}

// 修改密码
const changePassword = async () => {
  // 验证
  if (!passwordForm.value.oldPassword) {
    ElMessage.warning('请输入当前密码')
    return
  }
  if (!passwordForm.value.newPassword) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (passwordForm.value.newPassword.length < 6) {
    ElMessage.warning('新密码至少6位')
    return
  }
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }
  
  savingPassword.value = true
  try {
    await userStore.changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    // 清空表单
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
    ElMessage.success('密码修改成功')
  } catch (e) {
    ElMessage.error(e.message || '密码修改失败')
  } finally {
    savingPassword.value = false
  }
}

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    @update:model-value="emit('update:visible', $event)"
    title="个人资料"
    width="480px"
    :close-on-click-modal="false"
    class="profile-dialog"
  >
    <el-tabs v-model="activeTab">
      <!-- 基本资料 -->
      <el-tab-pane label="基本资料" name="profile">
        <div class="form-section">
          <div class="form-item">
            <label>用户名</label>
            <el-input 
              v-model="profileForm.username" 
              placeholder="请输入用户名"
            />
          </div>
          
          <div class="form-item">
            <label>邮箱</label>
            <el-input 
              v-model="profileForm.email" 
              placeholder="请输入邮箱（可选）"
            />
          </div>
          
          <div class="form-actions">
            <el-button 
              type="primary" 
              :loading="savingProfile"
              :disabled="!hasProfileChanges"
              @click="saveProfile"
            >
              保存资料
            </el-button>
          </div>
        </div>
      </el-tab-pane>
      
      <!-- 修改密码 -->
      <el-tab-pane label="修改密码" name="password">
        <div class="form-section">
          <div class="form-item">
            <label>当前密码</label>
            <el-input 
              v-model="passwordForm.oldPassword" 
              :type="showPassword ? 'text' : 'password'"
              placeholder="请输入当前密码"
            />
          </div>
          
          <div class="form-item">
            <label>新密码</label>
            <el-input 
              v-model="passwordForm.newPassword" 
              :type="showPassword ? 'text' : 'password'"
              placeholder="至少6位字符"
            />
          </div>
          
          <div class="form-item">
            <label>确认新密码</label>
            <el-input 
              v-model="passwordForm.confirmPassword" 
              :type="showPassword ? 'text' : 'password'"
              placeholder="再次输入新密码"
            />
          </div>
          
          <div class="form-actions">
            <el-checkbox v-model="showPassword" style="margin-right: auto;">显示密码</el-checkbox>
            <el-button 
              type="primary" 
              :loading="savingPassword"
              @click="changePassword"
            >
              修改密码
            </el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-dialog>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.profile-dialog {
  :deep(.el-dialog__header) {
    border-bottom: 1px solid var(--border-color);
    padding-bottom: 16px;
  }
  
  :deep(.el-dialog__body) {
    padding-top: 0;
  }
}

.form-section {
  padding: 16px 0;
}

.form-item {
  margin-bottom: 20px;
  
  label {
    display: block;
    font-size: $font-size-body;
    font-weight: 500;
    color: var(--ink-black);
    margin-bottom: 8px;
  }
  
  .el-input {
    width: 100%;
  }
}

.form-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding-top: 16px;
  border-top: 1px solid var(--border-color);
}
</style>
