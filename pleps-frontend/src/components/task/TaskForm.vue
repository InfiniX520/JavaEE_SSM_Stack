<!--
  任务表单组件
  支持创建和编辑任务，包含子任务创建
-->
<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'

const props = defineProps({
  visible: Boolean,
  task: Object,           // 编辑时传入
  parentTask: Object,     // 创建子任务时传入
  parentOptions: {        // 可选父任务列表
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:visible', 'submit'])

// 优先级选项
const priorityOptions = [
  { value: 0, label: '无', color: '#8c8c8c' },
  { value: 1, label: '低', color: '#5d9c7c' },
  { value: 2, label: '中', color: '#c9a86c' },
  { value: 3, label: '高', color: '#c45c4a' }
]

// 四象限选项
const quadrantOptions = [
  { value: 1, label: '紧急重要', color: '#c45c4a', desc: '立即处理' },
  { value: 2, label: '重要不紧急', color: '#4a6fa5', desc: '计划安排' },
  { value: 3, label: '紧急不重要', color: '#c9a86c', desc: '委托他人' },
  { value: 4, label: '不紧急不重要', color: '#8c8c8c', desc: '考虑放弃' }
]

// 表单数据
const formData = reactive({
  title: '',
  description: '',
  priority: 0,
  quadrant: 2,
  estPomodoros: null,
  dueDate: null,
  parentId: null
})

// 表单引用
const formRef = ref(null)

// 表单验证规则
const rules = {
  title: [
    { required: true, message: '请输入任务标题', trigger: 'blur' },
    { max: 100, message: '标题不能超过100个字符', trigger: 'blur' }
  ]
}

// 是否编辑模式
const isEdit = computed(() => !!props.task?.id)
// 是否创建子任务模式
const isSubtask = computed(() => !!props.parentTask?.id)
// 弹窗标题
const dialogTitle = computed(() => {
  if (isEdit.value) return '编辑任务'
  if (isSubtask.value) return `添加子任务 - ${props.parentTask.title}`
  return '新建任务'
})

// 重置表单
const resetForm = () => {
  formData.title = ''
  formData.description = ''
  formData.priority = 0
  formData.quadrant = 2
  formData.estPomodoros = null
  formData.dueDate = null
  formData.parentId = null
}

// 监听 task 变化，填充表单（编辑模式）
watch(() => props.task, (val) => {
  if (val) {
    formData.title = val.title || ''
    formData.description = val.description || ''
    formData.priority = val.priority ?? 0
    formData.quadrant = val.quadrant ?? 2
    formData.estPomodoros = val.estPomodoros || null
    formData.dueDate = val.dueDate ? new Date(val.dueDate) : null
    formData.parentId = val.parentId || null
  } else {
    resetForm()
  }
}, { immediate: true })

// 监听 parentTask 变化（创建子任务模式）
watch(() => props.parentTask, (val) => {
  if (val && !props.task) {
    resetForm()
    formData.parentId = val.id
    // 继承父任务的优先级和象限
    formData.priority = val.priority ?? 0
    formData.quadrant = val.quadrant ?? 2
  }
}, { immediate: true })

// 关闭弹窗
const handleClose = () => {
  emit('update:visible', false)
  resetForm()
  formRef.value?.resetFields()
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    const submitData = {
      title: formData.title.trim(),
      description: formData.description?.trim() || null,
      priority: formData.priority,
      quadrant: formData.quadrant,
      estPomodoros: formData.estPomodoros || null,
      dueDate: formData.dueDate ? formatDate(formData.dueDate) : null,
      parentId: formData.parentId || null
    }
    
    emit('submit', submitData, isEdit.value ? props.task.id : null)
  })
}

// 格式化日期为 ISO 字符串
const formatDate = (date) => {
  if (!date) return null
  const d = new Date(date)
  return d.toISOString()
}

// 快捷日期选项
const dateShortcuts = [
  {
    text: '今天',
    value: () => {
      const date = new Date()
      date.setHours(23, 59, 59, 0)
      return date
    }
  },
  {
    text: '明天',
    value: () => {
      const date = new Date()
      date.setDate(date.getDate() + 1)
      date.setHours(23, 59, 59, 0)
      return date
    }
  },
  {
    text: '本周末',
    value: () => {
      const date = new Date()
      const day = date.getDay()
      const diff = day === 0 ? 0 : 7 - day
      date.setDate(date.getDate() + diff)
      date.setHours(23, 59, 59, 0)
      return date
    }
  },
  {
    text: '下周',
    value: () => {
      const date = new Date()
      date.setDate(date.getDate() + 7)
      date.setHours(23, 59, 59, 0)
      return date
    }
  }
]
</script>

<template>
  <el-dialog
    :model-value="visible"
    :title="dialogTitle"
    width="560px"
    @close="handleClose"
    destroy-on-close
  >
    <el-form
      ref="formRef"
      :model="formData"
      :rules="rules"
      label-width="80px"
      label-position="left"
    >
      <!-- 任务标题 -->
      <el-form-item label="标题" prop="title">
        <el-input 
          v-model="formData.title" 
          placeholder="输入任务标题"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
      
      <!-- 任务描述 -->
      <el-form-item label="描述">
        <el-input 
          v-model="formData.description" 
          type="textarea"
          :rows="3"
          placeholder="任务详细描述（可选）"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>
      
      <!-- 优先级和四象限 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="优先级">
            <el-select v-model="formData.priority" placeholder="选择优先级">
              <el-option
                v-for="opt in priorityOptions"
                :key="opt.value"
                :value="opt.value"
                :label="opt.label"
              >
                <span class="priority-option">
                  <span 
                    class="priority-dot" 
                    :style="{ backgroundColor: opt.color }"
                  ></span>
                  {{ opt.label }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="四象限" v-if="!isSubtask">
            <el-select v-model="formData.quadrant" placeholder="选择象限">
              <el-option
                v-for="opt in quadrantOptions"
                :key="opt.value"
                :value="opt.value"
                :label="opt.label"
              >
                <span class="quadrant-option">
                  <span 
                    class="quadrant-dot" 
                    :style="{ backgroundColor: opt.color }"
                  ></span>
                  <span>{{ opt.label }}</span>
                  <span class="quadrant-desc">{{ opt.desc }}</span>
                </span>
              </el-option>
            </el-select>
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 截止日期和番茄数 -->
      <el-row :gutter="16">
        <el-col :span="12">
          <el-form-item label="截止日期">
            <el-date-picker
              v-model="formData.dueDate"
              type="datetime"
              placeholder="选择截止时间"
              format="MM-DD HH:mm"
              value-format="YYYY-MM-DD HH:mm:ss"
              :shortcuts="dateShortcuts"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="预估番茄">
            <el-input-number
              v-model="formData.estPomodoros"
              :min="1"
              :max="20"
              placeholder="预估番茄数"
              style="width: 100%"
            />
          </el-form-item>
        </el-col>
      </el-row>
      
      <!-- 父任务选择（非子任务模式且非编辑模式时显示） -->
      <el-form-item 
        v-if="!isSubtask && !isEdit && parentOptions.length > 0" 
        label="父任务"
      >
        <el-select 
          v-model="formData.parentId" 
          placeholder="选择父任务（可选）"
          clearable
          style="width: 100%"
        >
          <el-option
            v-for="task in parentOptions"
            :key="task.id"
            :value="task.id"
            :label="task.title"
          />
        </el-select>
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button type="primary" @click="handleSubmit">
        {{ isEdit ? '保存' : '创建' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.priority-option,
.quadrant-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.priority-dot,
.quadrant-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.quadrant-desc {
  font-size: $font-size-small;
  color: var(--ink-light);
  margin-left: auto;
}

:deep(.el-select) {
  width: 100%;
}
</style>
