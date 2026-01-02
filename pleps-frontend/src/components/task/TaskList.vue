<!--
  任务列表组件
  按状态分组显示任务，支持展开/折叠已完成任务
-->
<script setup>
import { ref, computed } from 'vue'
import TaskItem from './TaskItem.vue'

const props = defineProps({
  tasks: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['edit', 'delete', 'status-change', 'add-subtask'])

// 是否展开已完成任务
const showCompleted = ref(false)

// 按状态分组
const todoTasks = computed(() => props.tasks.filter(t => t.status === 'TODO'))
const doingTasks = computed(() => props.tasks.filter(t => t.status === 'DOING'))
const doneTasks = computed(() => props.tasks.filter(t => t.status === 'DONE'))

// 状态配置
const statusGroups = computed(() => [
  { 
    key: 'DOING', 
    label: '进行中', 
    tasks: doingTasks.value, 
    color: '#4a6fa5',
    icon: 'Loading'
  },
  { 
    key: 'TODO', 
    label: '待办', 
    tasks: todoTasks.value, 
    color: '#8c8c8c',
    icon: 'List'
  }
])

// 事件转发
const handleEdit = (task) => emit('edit', task)
const handleDelete = (task) => emit('delete', task)
const handleStatusChange = (id, status) => emit('status-change', id, status)
const handleAddSubtask = (task) => emit('add-subtask', task)
</script>

<template>
  <div class="task-list" v-loading="loading">
    <!-- 空状态 -->
    <el-empty 
      v-if="tasks.length === 0 && !loading" 
      description="暂无任务，点击右上角添加"
    />
    
    <template v-else>
      <!-- 进行中和待办任务 -->
      <div 
        v-for="group in statusGroups" 
        :key="group.key"
        class="task-group"
      >
        <div v-if="group.tasks.length > 0" class="group-header">
          <el-icon :style="{ color: group.color }">
            <component :is="group.icon" />
          </el-icon>
          <span class="group-label">{{ group.label }}</span>
          <span class="group-count">{{ group.tasks.length }}</span>
        </div>
        
        <div class="group-content">
          <TaskItem
            v-for="task in group.tasks"
            :key="task.id"
            :task="task"
            @edit="handleEdit"
            @delete="handleDelete"
            @status-change="handleStatusChange"
            @add-subtask="handleAddSubtask"
          />
        </div>
      </div>
      
      <!-- 已完成任务（可折叠） -->
      <div v-if="doneTasks.length > 0" class="task-group completed-group">
        <div 
          class="group-header clickable" 
          @click="showCompleted = !showCompleted"
        >
          <el-icon :class="{ 'is-expanded': showCompleted }">
            <ArrowRight />
          </el-icon>
          <el-icon style="color: #5d9c7c"><CircleCheck /></el-icon>
          <span class="group-label">已完成</span>
          <span class="group-count">{{ doneTasks.length }}</span>
        </div>
        
        <el-collapse-transition>
          <div v-show="showCompleted" class="group-content">
            <TaskItem
              v-for="task in doneTasks"
              :key="task.id"
              :task="task"
              @edit="handleEdit"
              @delete="handleDelete"
              @status-change="handleStatusChange"
            />
          </div>
        </el-collapse-transition>
      </div>
    </template>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.task-list {
  min-height: 200px;
}

.task-group {
  margin-bottom: 24px;
  
  &:last-child {
    margin-bottom: 0;
  }
}

.group-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);
  
  &.clickable {
    cursor: pointer;
    user-select: none;
    
    &:hover {
      .group-label {
        color: var(--indigo);
      }
    }
    
    .el-icon:first-child {
      transition: transform 0.2s;
      
      &.is-expanded {
        transform: rotate(90deg);
      }
    }
  }
}

.group-label {
  font-size: $font-size-body;
  font-weight: 500;
  color: var(--ink-gray);
}

.group-count {
  font-size: $font-size-small;
  color: var(--ink-light);
  background: var(--paper-cream);
  padding: 2px 8px;
  border-radius: 10px;
}

.group-content {
  padding-left: 4px;
}

.completed-group {
  .group-content {
    opacity: 0.8;
  }
}
</style>
