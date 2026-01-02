<!--
  任务卡片组件
  显示单个任务的详细信息和操作按钮
-->
<script setup>
import { computed } from 'vue'

const props = defineProps({
  task: {
    type: Object,
    required: true
  },
  showChildren: {
    type: Boolean,
    default: true
  },
  indent: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['edit', 'delete', 'status-change', 'add-subtask'])

// 优先级配置
const priorityConfig = {
  0: { label: '无', color: '#8c8c8c', bgColor: 'rgba(140, 140, 140, 0.1)' },
  1: { label: '低', color: '#5d9c7c', bgColor: 'rgba(93, 156, 124, 0.1)' },
  2: { label: '中', color: '#c9a86c', bgColor: 'rgba(201, 168, 108, 0.1)' },
  3: { label: '高', color: '#c45c4a', bgColor: 'rgba(196, 92, 74, 0.1)' }
}

// 四象限配置
const quadrantConfig = {
  1: { label: '紧急重要', color: '#c45c4a', icon: 'Warning' },
  2: { label: '重要不紧急', color: '#4a6fa5', icon: 'Star' },
  3: { label: '紧急不重要', color: '#c9a86c', icon: 'Clock' },
  4: { label: '不紧急不重要', color: '#8c8c8c', icon: 'Document' }
}

// 状态配置
const statusConfig = {
  TODO: { label: '待办', color: '#8c8c8c' },
  DOING: { label: '进行中', color: '#4a6fa5' },
  DONE: { label: '已完成', color: '#5d9c7c' }
}

// 计算属性
const priority = computed(() => priorityConfig[props.task.priority] || priorityConfig[0])
const quadrant = computed(() => quadrantConfig[props.task.quadrant] || null)
const status = computed(() => statusConfig[props.task.status] || statusConfig.TODO)
const isCompleted = computed(() => props.task.status === 'DONE')
const hasChildren = computed(() => props.task.children && props.task.children.length > 0)

// 截止日期显示
const dueDateDisplay = computed(() => {
  if (!props.task.dueDate) return null
  
  const dueDate = new Date(props.task.dueDate)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  const tomorrow = new Date(today)
  tomorrow.setDate(tomorrow.getDate() + 1)
  
  const dueDay = new Date(dueDate)
  dueDay.setHours(0, 0, 0, 0)
  
  const diffDays = Math.floor((dueDay - today) / (1000 * 60 * 60 * 24))
  
  if (diffDays < 0) {
    return { text: `已过期 ${Math.abs(diffDays)} 天`, isOverdue: true }
  } else if (diffDays === 0) {
    return { text: '今天', isOverdue: false }
  } else if (diffDays === 1) {
    return { text: '明天', isOverdue: false }
  } else {
    const month = dueDate.getMonth() + 1
    const day = dueDate.getDate()
    return { text: `${month}月${day}日`, isOverdue: false }
  }
})

// 番茄数进度
const pomodoroProgress = computed(() => {
  const est = props.task.estPomodoros || 0
  const act = props.task.actPomodoros || 0
  if (est === 0) return null
  return { actual: act, estimated: est, percent: Math.min(100, (act / est) * 100) }
})

// 事件处理
const handleStatusChange = (newStatus) => {
  emit('status-change', props.task.id, newStatus)
}

const handleCheckboxChange = (checked) => {
  const newStatus = checked ? 'DONE' : 'TODO'
  emit('status-change', props.task.id, newStatus)
}

const handleEdit = () => {
  emit('edit', props.task)
}

const handleDelete = () => {
  emit('delete', props.task)
}

const handleAddSubtask = () => {
  emit('add-subtask', props.task)
}
</script>

<template>
  <div 
    class="task-item" 
    :class="{ 
      'is-completed': isCompleted,
      'is-subtask': indent > 0
    }"
    :style="{ marginLeft: `${indent * 24}px` }"
  >
    <!-- 主体内容 -->
    <div class="task-content">
      <!-- 复选框 -->
      <el-checkbox 
        :model-value="isCompleted"
        @change="handleCheckboxChange"
        class="task-checkbox"
      />
      
      <!-- 任务信息 -->
      <div class="task-info" @click="handleEdit">
        <!-- 标题行 -->
        <div class="task-header">
          <span class="task-title" :class="{ 'is-done': isCompleted }">
            {{ task.title }}
          </span>
          
          <!-- 优先级标签 -->
          <el-tag 
            v-if="task.priority > 0"
            size="small"
            :style="{ 
              color: priority.color, 
              backgroundColor: priority.bgColor,
              borderColor: 'transparent'
            }"
          >
            {{ priority.label }}
          </el-tag>
          
          <!-- 四象限标签 -->
          <el-tag 
            v-if="quadrant && indent === 0"
            size="small"
            :style="{ 
              color: quadrant.color, 
              backgroundColor: `${quadrant.color}15`,
              borderColor: 'transparent'
            }"
          >
            <el-icon class="quadrant-icon"><component :is="quadrant.icon" /></el-icon>
            {{ quadrant.label }}
          </el-tag>
          
          <!-- 来源标签 -->
          <el-tag 
            v-if="task.source === 'KPT'"
            size="small"
            type="info"
          >
            复盘
          </el-tag>
        </div>
        
        <!-- 描述 -->
        <div v-if="task.description" class="task-description">
          {{ task.description }}
        </div>
        
        <!-- 元信息行 -->
        <div class="task-meta">
          <!-- 截止日期 -->
          <span 
            v-if="dueDateDisplay" 
            class="meta-item due-date"
            :class="{ 'is-overdue': dueDateDisplay.isOverdue && !isCompleted }"
          >
            <el-icon><Calendar /></el-icon>
            {{ dueDateDisplay.text }}
          </span>
          
          <!-- 番茄数 -->
          <span v-if="pomodoroProgress" class="meta-item pomodoro-count">
            <el-icon><Clock /></el-icon>
            {{ pomodoroProgress.actual }}/{{ pomodoroProgress.estimated }} 🍅
          </span>
          
          <!-- 子任务数量 -->
          <span v-if="hasChildren" class="meta-item children-count">
            <el-icon><List /></el-icon>
            {{ task.children.length }} 个子任务
          </span>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="task-actions">
        <!-- 状态切换 -->
        <el-dropdown 
          v-if="!isCompleted" 
          trigger="click" 
          @command="handleStatusChange"
        >
          <el-button size="small" text>
            <el-tag size="small" :color="status.color" effect="plain">
              {{ status.label }}
            </el-tag>
          </el-button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="TODO" :disabled="task.status === 'TODO'">
                待办
              </el-dropdown-item>
              <el-dropdown-item command="DOING" :disabled="task.status === 'DOING'">
                进行中
              </el-dropdown-item>
              <el-dropdown-item command="DONE">
                已完成
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
        
        <!-- 添加子任务（仅主任务显示） -->
        <el-tooltip v-if="indent === 0 && !isCompleted" content="添加子任务" placement="top">
          <el-button size="small" text @click.stop="handleAddSubtask">
            <el-icon><Plus /></el-icon>
          </el-button>
        </el-tooltip>
        
        <!-- 编辑 -->
        <el-tooltip content="编辑" placement="top">
          <el-button size="small" text @click.stop="handleEdit">
            <el-icon><Edit /></el-icon>
          </el-button>
        </el-tooltip>
        
        <!-- 删除 -->
        <el-tooltip content="删除" placement="top">
          <el-button size="small" text type="danger" @click.stop="handleDelete">
            <el-icon><Delete /></el-icon>
          </el-button>
        </el-tooltip>
      </div>
    </div>
    
    <!-- 子任务列表 -->
    <div v-if="showChildren && hasChildren" class="task-children">
      <TaskItem
        v-for="child in task.children"
        :key="child.id"
        :task="child"
        :indent="indent + 1"
        :show-children="false"
        @edit="$emit('edit', $event)"
        @delete="$emit('delete', $event)"
        @status-change="(id, status) => $emit('status-change', id, status)"
      />
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.task-item {
  background: var(--paper-white);
  border: 1px solid var(--border-color);
  border-radius: $border-radius-small;
  margin-bottom: 8px;
  transition: all 0.2s;
  
  &:hover {
    border-color: var(--indigo);
    box-shadow: 0 2px 8px var(--shadow-color);
  }
  
  &.is-completed {
    opacity: 0.7;
    background: var(--paper-cream);
  }
  
  &.is-subtask {
    border-left: 3px solid var(--border-color);
    
    &:hover {
      border-left-color: var(--indigo);
    }
  }
}

.task-content {
  display: flex;
  align-items: flex-start;
  padding: 12px;
  gap: 12px;
}

.task-checkbox {
  flex-shrink: 0;
  margin-top: 2px;
}

.task-info {
  flex: 1;
  min-width: 0;
  cursor: pointer;
}

.task-header {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 4px;
}

.task-title {
  font-size: $font-size-body;
  font-weight: 500;
  color: var(--ink-black);
  
  &.is-done {
    text-decoration: line-through;
    color: var(--ink-light);
  }
}

.quadrant-icon {
  margin-right: 2px;
  font-size: 12px;
}

.task-description {
  font-size: $font-size-small;
  color: var(--ink-light);
  margin-bottom: 8px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.task-meta {
  display: flex;
  align-items: center;
  gap: 16px;
  font-size: $font-size-small;
  color: var(--ink-light);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  
  .el-icon {
    font-size: 14px;
  }
  
  &.is-overdue {
    color: var(--cinnabar);
    font-weight: 500;
  }
}

.task-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  flex-shrink: 0;
  opacity: 0;
  transition: opacity 0.2s;
  
  .task-item:hover & {
    opacity: 1;
  }
}

.task-children {
  padding: 0 12px 12px 36px;
}
</style>
