<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 表单模式：login / register
const mode = ref('login')
const loading = ref(false)

// 表单数据
const formData = ref({
  username: '',
  password: '',
  confirmPassword: '',
  email: ''
})

// 表单验证规则
const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度 6-20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== formData.value.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const formRef = ref(null)

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      if (mode.value === 'login') {
        await userStore.login({
          username: formData.value.username,
          password: formData.value.password
        })
        ElMessage.success('登录成功')
      } else {
        await userStore.register(formData.value)
        ElMessage.success('注册成功')
      }
      router.push('/')
    } catch (e) {
      // 错误已在拦截器处理
    } finally {
      loading.value = false
    }
  })
}

// 切换模式
const toggleMode = () => {
  mode.value = mode.value === 'login' ? 'register' : 'login'
  formRef.value?.resetFields()
}
</script>

<template>
  <div class="login-container">
    <div class="login-card">
      <div class="login-header">
        <h1>学思录</h1>
        <p class="subtitle">个人学习规划系统</p>
      </div>
      
      <el-form
        ref="formRef"
        :model="formData"
        :rules="rules"
        label-position="top"
        class="login-form"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="formData.username"
            placeholder="请输入用户名"
            :prefix-icon="'User'"
          />
        </el-form-item>
        
        <el-form-item v-if="mode === 'register'" label="邮箱" prop="email">
          <el-input
            v-model="formData.email"
            placeholder="请输入邮箱"
            :prefix-icon="'Message'"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="请输入密码"
            :prefix-icon="'Lock'"
            show-password
          />
        </el-form-item>
        
        <el-form-item v-if="mode === 'register'" label="确认密码" prop="confirmPassword">
          <el-input
            v-model="formData.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            :prefix-icon="'Lock'"
            show-password
          />
        </el-form-item>
        
        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            class="submit-btn"
            @click="handleSubmit"
          >
            {{ mode === 'login' ? '登 录' : '注 册' }}
          </el-button>
        </el-form-item>
      </el-form>
      
      <div class="login-footer">
        <span v-if="mode === 'login'">
          还没有账号？
          <el-link type="primary" @click="toggleMode">立即注册</el-link>
        </span>
        <span v-else>
          已有账号？
          <el-link type="primary" @click="toggleMode">立即登录</el-link>
        </span>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--paper-white);
  background-image: 
    radial-gradient(circle at 20% 80%, rgba(74, 111, 165, 0.05) 0%, transparent 50%),
    radial-gradient(circle at 80% 20%, rgba(93, 156, 124, 0.05) 0%, transparent 50%);
}

.login-card {
  width: 400px;
  padding: 40px;
  background: var(--paper-cream);
  border: 1px solid var(--border-color);
  border-radius: $border-radius;
  box-shadow: 0 4px 20px var(--shadow-color);
}

.login-header {
  text-align: center;
  margin-bottom: 32px;
  
  h1 {
    font-family: $font-title;
    font-size: 32px;
    color: var(--ink-black);
    margin-bottom: 8px;
  }
  
  .subtitle {
    color: var(--ink-light);
    font-size: $font-size-small;
  }
}

.login-form {
  .submit-btn {
    width: 100%;
    height: 44px;
    font-size: 16px;
  }
}

.login-footer {
  text-align: center;
  margin-top: 16px;
  color: var(--ink-light);
  font-size: $font-size-small;
}
</style>
