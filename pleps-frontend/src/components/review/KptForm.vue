<script setup>
/**
 * KPT复盘表单组件
 * Keep/Problem/Try 三栏输入
 */
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { Check, Warning, Promotion } from '@element-plus/icons-vue'
import MoodPicker from './MoodPicker.vue'

// Props
const props = defineProps({
  // 编辑模式时传入的复盘数据
  review: {
    type: Object,
    default: null
  },
  // 选中的日期（新建时使用）
  selectedDate: {
    type: String,
    default: ''
  },
  loading: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['submit', 'cancel'])

// KPT配置
const kptConfig = {
  keep: { 
    label: 'Keep · 保持', 
    color: '#5d9c7c',
    bgColor: 'rgba(93, 156, 124, 0.1)',
    icon: Check,
    placeholder: '今天做得好的地方，值得继续保持的习惯...\n每行一条，回车换行'
  },
  problem: { 
    label: 'Problem · 问题', 
    color: '#c45c4a',
    bgColor: 'rgba(196, 92, 74, 0.1)',
    icon: Warning,
    placeholder: '遇到的问题，需要改进的地方...\n每行一条，回车换行'
  },
  try: { 
    label: 'Try · 尝试', 
    color: '#4a6fa5',
    bgColor: 'rgba(74, 111, 165, 0.1)',
    icon: Promotion,
    placeholder: '明天要尝试的改进方法...\n每行一条，回车换行'
  }
}

// 表单数据
const formData = ref({
  reviewDate: '',
  keepContent: '',
  problemContent: '',
  tryContent: '',
  mood: null,
  summary: ''
})

// 是否编辑模式
const isEditMode = computed(() => !!props.review?.id)

// 表单标题
const formTitle = computed(() => {
  if (isEditMode.value) {
    return `编辑复盘 · ${formData.value.reviewDate}`
  }
  return `新建复盘 · ${formData.value.reviewDate || '请选择日期'}`
})

// 监听props变化，初始化表单
watch(
  () => [props.review, props.selectedDate],
  () => {
    if (props.review) {
      // 编辑模式：填充数据
      formData.value = {
        reviewDate: props.review.reviewDate,
        keepContent: props.review.keepContent || '',
        problemContent: props.review.problemContent || '',
        tryContent: props.review.tryContent || '',
        mood: props.review.mood,
        summary: props.review.summary || ''
      }
    } else {
      // 新建模式：使用选中日期
      formData.value = {
        reviewDate: props.selectedDate || getTodayDate(),
        keepContent: '',
        problemContent: '',
        tryContent: '',
        mood: null,
        summary: ''
      }
    }
  },
  { immediate: true }
)

// 获取今天日期
function getTodayDate() {
  const d = new Date()
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// 表单验证
function validateForm() {
  if (!formData.value.mood) {
    ElMessage.warning('请选择今日心情')
    return false
  }
  
  // 至少填写一项KPT内容
  if (!formData.value.keepContent.trim() && 
      !formData.value.problemContent.trim() && 
      !formData.value.tryContent.trim()) {
    ElMessage.warning('请至少填写一项 Keep/Problem/Try 内容')
    return false
  }
  
  return true
}

// 提交表单
function handleSubmit() {
  if (!validateForm()) return
  
  emit('submit', {
    ...formData.value,
    id: props.review?.id
  })
}

// 取消
function handleCancel() {
  emit('cancel')
}
</script>

<template>
  <div class="kpt-form" v-loading="loading">
    <!-- 表单头部 -->
    <div class="form-header">
      <h3 class="form-title">{{ formTitle }}</h3>
    </div>
    
    <!-- 心情选择 -->
    <div class="form-section mood-section">
      <label class="section-label">今日心情 <span class="required">*</span></label>
      <MoodPicker v-model="formData.mood" size="default" />
    </div>
    
    <!-- KPT三栏 -->
    <div class="kpt-sections">
      <div 
        v-for="(config, key) in kptConfig" 
        :key="key" 
        class="kpt-section"
        :style="{ '--section-color': config.color, '--section-bg': config.bgColor }"
      >
        <div class="section-header">
          <el-icon :size="16"><component :is="config.icon" /></el-icon>
          <span class="section-label">{{ config.label }}</span>
        </div>
        <el-input
          v-model="formData[key + 'Content']"
          type="textarea"
          :rows="4"
          :placeholder="config.placeholder"
          resize="none"
        />
      </div>
    </div>
    
    <!-- 今日总结 -->
    <div class="form-section">
      <label class="section-label">今日总结</label>
      <el-input
        v-model="formData.summary"
        type="textarea"
        :rows="2"
        placeholder="简单总结一下今天的学习情况..."
        resize="none"
      />
    </div>
    
    <!-- 操作按钮 -->
    <div class="form-actions">
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" @click="handleSubmit">
        {{ isEditMode ? '保存修改' : '创建复盘' }}
      </el-button>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.kpt-form {
  background: var(--paper-white, #faf8f5);
  border-radius: 8px;
  padding: 20px;
  border: 1px solid var(--border-color, #e8e4dc);
}

.form-header {
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--border-color, #e8e4dc);
}

.form-title {
  font-size: 18px;
  font-weight: 500;
  color: var(--ink-black, #2c2c2c);
  margin: 0;
}

.form-section {
  margin-bottom: 20px;
}

.mood-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.section-label {
  font-size: 14px;
  color: var(--ink-gray, #5a5a5a);
  font-weight: 500;
  
  .required {
    color: var(--cinnabar, #c45c4a);
  }
}

.kpt-sections {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 20px;
}

.kpt-section {
  .section-header {
    display: flex;
    align-items: center;
    gap: 6px;
    margin-bottom: 8px;
    color: var(--section-color);
    
    .section-label {
      color: var(--section-color);
    }
  }
  
  :deep(.el-textarea__inner) {
    background: var(--section-bg);
    border-color: transparent;
    
    &:focus {
      border-color: var(--section-color);
      box-shadow: 0 0 0 1px var(--section-color);
    }
  }
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--border-color, #e8e4dc);
}
</style>
