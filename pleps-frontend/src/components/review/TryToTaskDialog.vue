<script setup>
/**
 * Try转任务弹窗组件
 * 将复盘中的Try项转化为任务
 * 支持批量选择、防重复、四象限
 */
import { ref, computed, watch } from 'vue'
import { ElMessage } from 'element-plus'

// Props
const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  reviewId: {
    type: Number,
    default: null
  },
  // 单条Try内容（单选模式）
  tryContent: {
    type: String,
    default: ''
  },
  // 所有Try项（批量模式）
  tryItems: {
    type: Array,
    default: () => []
  },
  // 已转换的Try项（用于标记）
  convertedItems: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

// Emits
const emit = defineEmits(['update:visible', 'submit'])

// 优先级配置
const priorityOptions = [
  { value: 0, label: '无', color: '#8c8c8c' },
  { value: 1, label: '低', color: '#5d9c7c' },
  { value: 2, label: '中', color: '#c9a86c' },
  { value: 3, label: '高', color: '#c45c4a' }
]

// 四象限配置
const quadrantOptions = [
  { value: 1, label: '紧急重要', color: '#c45c4a', icon: '🔴' },
  { value: 2, label: '重要不紧急', color: '#4a6fa5', icon: '🔵' },
  { value: 3, label: '紧急不重要', color: '#c9a86c', icon: '🟡' },
  { value: 4, label: '不紧急不重要', color: '#8c8c8c', icon: '⚪' }
]

// 是否批量模式
const isBatchMode = computed(() => props.tryItems.length > 0)

// 选中的Try项（批量模式）
const selectedItems = ref([])

// 表单数据
const formData = ref({
  title: '',
  description: '',
  priority: 1,
  quadrant: 2,  // 默认"重要不紧急"
  dueDate: ''
})

// 判断Try项是否已转换
function isConverted(item) {
  return props.convertedItems.includes(item)
}

// 可选的Try项（排除已转换的）
const availableItems = computed(() => {
  return props.tryItems.filter(item => !isConverted(item))
})

// 监听tryContent变化，自动填充标题（单选模式）
watch(
  () => props.tryContent,
  (val) => {
    if (val && !isBatchMode.value) {
      formData.value.title = val
      formData.value.description = '从KPT复盘转化的改进任务'
    }
  },
  { immediate: true }
)

// 监听visible变化，重置表单
watch(
  () => props.visible,
  (val) => {
    if (val) {
      selectedItems.value = []
      formData.value = {
        title: isBatchMode.value ? '' : (props.tryContent || ''),
        description: '从KPT复盘转化的改进任务',
        priority: 1,
        quadrant: 2,
        dueDate: getDefaultDueDate()
      }
      
      // 批量模式：默认选中当前点击的项
      if (isBatchMode.value && props.tryContent) {
        const item = props.tryItems.find(i => i === props.tryContent)
        if (item && !isConverted(item)) {
          selectedItems.value = [item]
        }
      }
    }
  }
)

// 获取默认截止日期（明天）
function getDefaultDueDate() {
  const tomorrow = new Date()
  tomorrow.setDate(tomorrow.getDate() + 1)
  tomorrow.setHours(18, 0, 0, 0)
  return tomorrow.toISOString().slice(0, 16)
}

// 关闭弹窗
function handleClose() {
  emit('update:visible', false)
}

// 提交
function handleSubmit() {
  if (isBatchMode.value) {
    // 批量模式
    if (selectedItems.value.length === 0) {
      ElMessage.warning('请至少选择一项Try内容')
      return
    }
    
    emit('submit', {
      reviewId: props.reviewId,
      items: selectedItems.value,
      commonData: {
        description: formData.value.description.trim(),
        priority: formData.value.priority,
        quadrant: formData.value.quadrant,
        dueDate: formData.value.dueDate || null
      }
    })
  } else {
    // 单选模式
    if (!formData.value.title.trim()) {
      ElMessage.warning('请输入任务标题')
      return
    }
    
    emit('submit', {
      reviewId: props.reviewId,
      data: {
        title: formData.value.title.trim(),
        description: formData.value.description.trim(),
        priority: formData.value.priority,
        quadrant: formData.value.quadrant,
        dueDate: formData.value.dueDate || null
      }
    })
  }
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    :title="isBatchMode ? '批量转为任务' : '转为任务'"
    width="520px"
    :close-on-click-modal="false"
    @update:model-value="$emit('update:visible', $event)"
  >
    <el-form :model="formData" label-position="top" v-loading="loading">
      <!-- 批量模式：选择Try项 -->
      <el-form-item v-if="isBatchMode" label="选择要转换的Try项" required>
        <div class="try-items-list">
          <div 
            v-for="(item, index) in props.tryItems" 
            :key="index"
            class="try-item"
            :class="{ 
              'is-selected': selectedItems.includes(item),
              'is-converted': isConverted(item)
            }"
          >
            <el-checkbox 
              :model-value="selectedItems.includes(item)"
              :disabled="isConverted(item)"
              @change="(val) => {
                if (val) {
                  selectedItems.push(item)
                } else {
                  selectedItems = selectedItems.filter(i => i !== item)
                }
              }"
            >
              <span class="try-text">{{ item }}</span>
              <el-tag v-if="isConverted(item)" size="small" type="success">已转换</el-tag>
            </el-checkbox>
          </div>
          <div v-if="availableItems.length === 0" class="all-converted">
            所有Try项都已转换为任务
          </div>
        </div>
      </el-form-item>
      
      <!-- 单选模式：任务标题 -->
      <el-form-item v-else label="任务标题" required>
        <el-input 
          v-model="formData.title" 
          placeholder="请输入任务标题"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>
      
      <!-- 任务描述 -->
      <el-form-item label="任务描述">
        <el-input 
          v-model="formData.description" 
          type="textarea"
          :rows="2"
          placeholder="可选，添加任务描述"
        />
      </el-form-item>
      
      <!-- 优先级和四象限 -->
      <div class="form-row">
        <el-form-item label="优先级" class="half-width">
          <el-radio-group v-model="formData.priority" size="small">
            <el-radio-button 
              v-for="opt in priorityOptions" 
              :key="opt.value" 
              :value="opt.value"
            >
              <span :style="{ color: opt.color }">{{ opt.label }}</span>
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        
        <el-form-item label="四象限" class="half-width">
          <el-select v-model="formData.quadrant" placeholder="选择四象限">
            <el-option 
              v-for="opt in quadrantOptions" 
              :key="opt.value" 
              :value="opt.value"
              :label="opt.label"
            >
              <span>{{ opt.icon }} {{ opt.label }}</span>
            </el-option>
          </el-select>
        </el-form-item>
      </div>
      
      <!-- 截止日期 -->
      <el-form-item label="截止日期">
        <el-date-picker
          v-model="formData.dueDate"
          type="datetime"
          placeholder="选择截止日期"
          format="YYYY-MM-DD HH:mm"
          value-format="YYYY-MM-DDTHH:mm:ss"
          style="width: 100%"
        />
      </el-form-item>
    </el-form>
    
    <template #footer>
      <el-button @click="handleClose">取消</el-button>
      <el-button 
        type="primary" 
        @click="handleSubmit" 
        :loading="loading"
        :disabled="isBatchMode && availableItems.length === 0"
      >
        {{ isBatchMode ? `创建 ${selectedItems.length} 个任务` : '创建任务' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
:deep(.el-form-item__label) {
  color: var(--ink-gray, #5a5a5a);
  font-weight: 500;
}

:deep(.el-radio-button__inner) {
  padding: 6px 12px;
}

.form-row {
  display: flex;
  gap: 16px;
  
  .half-width {
    flex: 1;
  }
}

.try-items-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
  padding: 8px;
  background: var(--paper-cream, #f5f2eb);
  border-radius: 6px;
}

.try-item {
  padding: 8px 12px;
  background: var(--paper-white, #faf8f5);
  border-radius: 4px;
  border: 1px solid var(--border-color, #e8e4dc);
  transition: all 0.2s;
  
  &:hover:not(.is-converted) {
    border-color: var(--indigo, #4a6fa5);
  }
  
  &.is-selected {
    border-color: var(--indigo, #4a6fa5);
    background: rgba(74, 111, 165, 0.05);
  }
  
  &.is-converted {
    opacity: 0.6;
    background: var(--paper-warm, #ebe6db);
  }
  
  :deep(.el-checkbox__label) {
    display: flex;
    align-items: center;
    gap: 8px;
  }
}

.try-text {
  color: var(--ink-gray, #5a5a5a);
}

.all-converted {
  text-align: center;
  color: var(--ink-light, #8c8c8c);
  padding: 16px;
  font-size: 14px;
}
</style>
