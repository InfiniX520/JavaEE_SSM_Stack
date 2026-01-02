<!--
  任务管理页面
  功能：任务列表、筛选、创建、编辑、删除、状态管理
-->
<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useTaskStore } from '@/stores/task'
import TaskList from '@/components/task/TaskList.vue'
import TaskForm from '@/components/task/TaskForm.vue'

const taskStore = useTaskStore()

// ========== 状态 ==========
const formVisible = ref(false)
const editingTask = ref(null)
const parentTask = ref(null)
const viewMode = ref('list')  // list | quadrant

// 筛选条件
const filterStatus = ref(null)
const filterPriority = ref(null)
const filterQuadrant = ref(null)
const showTodayOnly = ref(false)  // 今日任务筛选

// ========== 配置 ==========
const statusOptions = [
  { value: null, label: '全部状态' },
  { value: 'TODO', label: '待办' },
  { value: 'DOING', label: '进行中' },
  { value: 'DONE', label: '已完成' }
]

const priorityOptions = [
  { value: null, label: '全部优先级' },
  { value: 3, label: '高优先级', color: '#c45c4a' },
  { value: 2, label: '中优先级', color: '#c9a86c' },
  { value: 1, label: '低优先级', color: '#5d9c7c' },
  { value: 0, label: '无优先级', color: '#8c8c8c' }
]

const quadrantOptions = [
  { value: null, label: '全部象限' },
  { value: 1, label: '紧急重要', color: '#c45c4a' },
  { value: 2, label: '重要不紧急', color: '#4a6fa5' },
  { value: 3, label: '紧急不重要', color: '#c9a86c' },
  { value: 4, label: '不紧急不重要', color: '#8c8c8c' }
]

const quadrantConfig = {
  1: { label: '紧急重要', color: '#c45c4a', desc: '立即处理' },
  2: { label: '重要不紧急', color: '#4a6fa5', desc: '计划安排' },
  3: { label: '紧急不重要', color: '#c9a86c', desc: '委托他人' },
  4: { label: '不紧急不重要', color: '#8c8c8c', desc: '考虑放弃' }
}

// ========== 计算属性 ==========
const tasks = computed(() => taskStore.tasks)
const loading = computed(() => taskStore.loading)
const parentOptions = computed(() => taskStore.parentOptions)
const tasksByQuadrant = computed(() => taskStore.tasksByQuadrant)

// 统计数据
const stats = computed(() => ({
  total: taskStore.taskCount,
  todo: taskStore.todoCount,
  doing: taskStore.doingCount,
  done: taskStore.doneCount,
  today: taskStore.todayTasks.length
}))

// 显示的任务列表（根据是否筛选今日任务）
const displayTasks = computed(() => {
  if (showTodayOnly.value) {
    return taskStore.todayTasks
  }
  return tasks.value
})

// ========== 方法 ==========

// 加载任务
const loadTasks = async () => {
  const filter = {}
  if (filterStatus.value) filter.status = filterStatus.value
  if (filterPriority.value !== null) filter.priority = filterPriority.value
  if (filterQuadrant.value) filter.quadrant = filterQuadrant.value
  
  await taskStore.fetchTasks(filter)
}

// 切换今日任务筛选
const toggleTodayFilter = async () => {
  showTodayOnly.value = !showTodayOnly.value
  if (showTodayOnly.value) {
    // 清除其他筛选
    filterStatus.value = null
    filterPriority.value = null
    filterQuadrant.value = null
    await taskStore.fetchTodayTasks()
  } else {
    await loadTasks()
  }
}

// 筛选变化
const handleFilterChange = () => {
  loadTasks()
}

// 清除筛选
const clearFilters = () => {
  filterStatus.value = null
  filterPriority.value = null
  filterQuadrant.value = null
  showTodayOnly.value = false
  loadTasks()
}

// 打开新建弹窗
const handleAdd = () => {
  editingTask.value = null
  parentTask.value = null
  formVisible.value = true
}

// 打开编辑弹窗
const handleEdit = (task) => {
  editingTask.value = task
  parentTask.value = null
  formVisible.value = true
}

// 添加子任务
const handleAddSubtask = (task) => {
  editingTask.value = null
  parentTask.value = task
  formVisible.value = true
}

// 提交表单
const handleFormSubmit = async (data, taskId) => {
  try {
    if (taskId) {
      await taskStore.updateTask(taskId, data)
      ElMessage.success('任务已更新')
    } else {
      await taskStore.createTask(data)
      ElMessage.success('任务已创建')
    }
    formVisible.value = false
    editingTask.value = null
    parentTask.value = null
  } catch (e) {
    ElMessage.error(e.message || '操作失败')
  }
}

// 删除任务
const handleDelete = async (task) => {
  const hasChildren = task.children && task.children.length > 0
  const message = hasChildren 
    ? `确定删除任务「${task.title}」及其 ${task.children.length} 个子任务吗？`
    : `确定删除任务「${task.title}」吗？`
  
  try {
    await ElMessageBox.confirm(message, '删除确认', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await taskStore.deleteTask(task.id)
    ElMessage.success('任务已删除')
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败')
    }
  }
}

// 更新状态
const handleStatusChange = async (taskId, status) => {
  try {
    await taskStore.updateStatus(taskId, status)
    const statusLabel = status === 'DONE' ? '已完成' : status === 'DOING' ? '进行中' : '待办'
    ElMessage.success(`已标记为${statusLabel}`)
  } catch (e) {
    ElMessage.error(e.message || '状态更新失败')
  }
}

// 初始化
onMounted(() => {
  loadTasks()
})
</script>

<template>
  <div class="page-container task-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-left">
        <h1>任务管理</h1>
        <p class="subtitle">规划和追踪你的学习任务</p>
      </div>
      <div class="header-right">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新建任务
        </el-button>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-row">
      <div class="stat-card">
        <span class="stat-value">{{ stats.total }}</span>
        <span class="stat-label">全部任务</span>
      </div>
      <div class="stat-card todo">
        <span class="stat-value">{{ stats.todo }}</span>
        <span class="stat-label">待办</span>
      </div>
      <div class="stat-card doing">
        <span class="stat-value">{{ stats.doing }}</span>
        <span class="stat-label">进行中</span>
      </div>
      <div class="stat-card done">
        <span class="stat-value">{{ stats.done }}</span>
        <span class="stat-label">已完成</span>
      </div>
    </div>
    
    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-left">
        <el-button 
          :type="showTodayOnly ? 'primary' : 'default'"
          @click="toggleTodayFilter"
        >
          <el-icon><Calendar /></el-icon>
          今日任务
          <el-badge v-if="stats.today > 0" :value="stats.today" :max="99" class="today-badge" />
        </el-button>
        
        <el-divider direction="vertical" />
        
        <el-select 
          v-model="filterStatus" 
          placeholder="状态"
          clearable
          :disabled="showTodayOnly"
          @change="handleFilterChange"
        >
          <el-option
            v-for="opt in statusOptions"
            :key="opt.value"
            :value="opt.value"
            :label="opt.label"
          />
        </el-select>
        
        <el-select 
          v-model="filterPriority" 
          placeholder="优先级"
          clearable
          :disabled="showTodayOnly"
          @change="handleFilterChange"
        >
          <el-option
            v-for="opt in priorityOptions"
            :key="opt.value"
            :value="opt.value"
            :label="opt.label"
          />
        </el-select>
        
        <el-select 
          v-model="filterQuadrant" 
          placeholder="四象限"
          clearable
          :disabled="showTodayOnly"
          @change="handleFilterChange"
        >
          <el-option
            v-for="opt in quadrantOptions"
            :key="opt.value"
            :value="opt.value"
            :label="opt.label"
          />
        </el-select>
        
        <el-button 
          v-if="filterStatus || filterPriority !== null || filterQuadrant || showTodayOnly"
          text 
          @click="clearFilters"
        >
          清除筛选
        </el-button>
      </div>
      
      <div class="filter-right">
        <el-radio-group v-model="viewMode" size="small">
          <el-radio-button value="list">
            <el-icon><List /></el-icon>
            列表
          </el-radio-button>
          <el-radio-button value="quadrant">
            <el-icon><Grid /></el-icon>
            四象限
          </el-radio-button>
        </el-radio-group>
      </div>
    </div>
    
    <!-- 任务内容区 -->
    <div class="task-content">
      <!-- 今日任务提示 -->
      <div v-if="showTodayOnly" class="today-hint">
        <el-icon><Calendar /></el-icon>
        显示今日截止或已过期未完成的任务
      </div>
      
      <!-- 列表视图 -->
      <el-card v-if="viewMode === 'list'" class="task-card">
        <TaskList
          :tasks="displayTasks"
          :loading="loading"
          @edit="handleEdit"
          @delete="handleDelete"
          @status-change="handleStatusChange"
          @add-subtask="handleAddSubtask"
        />
      </el-card>
      
      <!-- 四象限视图 -->
      <div v-else class="quadrant-view">
        <div 
          v-for="q in [1, 2, 3, 4]" 
          :key="q" 
          class="quadrant-cell"
          :class="`quadrant-${q}`"
        >
          <div class="quadrant-header" :style="{ borderColor: quadrantConfig[q].color }">
            <span 
              class="quadrant-dot" 
              :style="{ backgroundColor: quadrantConfig[q].color }"
            ></span>
            <span class="quadrant-label">{{ quadrantConfig[q].label }}</span>
            <span class="quadrant-desc">{{ quadrantConfig[q].desc }}</span>
            <span class="quadrant-count">{{ tasksByQuadrant[q]?.length || 0 }}</span>
          </div>
          <div class="quadrant-content" v-loading="loading">
            <el-empty 
              v-if="!tasksByQuadrant[q]?.length" 
              description="暂无任务"
              :image-size="60"
            />
            <TaskList
              v-else
              :tasks="tasksByQuadrant[q]"
              :loading="false"
              @edit="handleEdit"
              @delete="handleDelete"
              @status-change="handleStatusChange"
              @add-subtask="handleAddSubtask"
            />
          </div>
        </div>
      </div>
    </div>
    
    <!-- 任务表单弹窗 -->
    <TaskForm
      v-model:visible="formVisible"
      :task="editingTask"
      :parent-task="parentTask"
      :parent-options="parentOptions"
      @submit="handleFormSubmit"
    />
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.task-page {
  .page-header {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
    margin-bottom: 24px;
    
    h1 {
      font-family: $font-title;
      font-size: $font-size-title;
      color: var(--ink-black);
      margin: 0 0 4px 0;
    }
    
    .subtitle {
      font-size: $font-size-body;
      color: var(--ink-light);
      margin: 0;
    }
  }
}

// 统计卡片
.stats-row {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  background: var(--paper-cream);
  border-radius: $border-radius;
  padding: 16px;
  text-align: center;
  border: 1px solid var(--border-color);
  
  .stat-value {
    display: block;
    font-size: 28px;
    font-weight: 600;
    color: var(--ink-black);
    font-family: $font-title;
  }
  
  .stat-label {
    font-size: $font-size-small;
    color: var(--ink-light);
  }
  
  &.todo .stat-value { color: var(--ink-gray); }
  &.doing .stat-value { color: var(--indigo); }
  &.done .stat-value { color: var(--jade-green); }
}

// 筛选栏
.filter-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: var(--paper-cream);
  border-radius: $border-radius;
  
  .filter-left {
    display: flex;
    gap: 12px;
    align-items: center;
    
    .el-select {
      width: 130px;
    }
    
    .el-divider {
      margin: 0 4px;
    }
    
    .today-badge {
      margin-left: 4px;
      
      :deep(.el-badge__content) {
        background: var(--cinnabar);
      }
    }
  }
}

// 今日任务提示
.today-hint {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  margin-bottom: 12px;
  background: rgba(74, 111, 165, 0.08);
  border-radius: $border-radius;
  color: var(--indigo);
  font-size: $font-size-body;
  
  .el-icon {
    font-size: 16px;
  }
}

// 任务卡片
.task-card {
  :deep(.el-card__body) {
    padding: 20px;
  }
}

// 四象限视图
.quadrant-view {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  grid-template-rows: repeat(2, minmax(300px, auto));
  gap: 16px;
}

.quadrant-cell {
  background: var(--paper-white);
  border-radius: $border-radius;
  border: 1px solid var(--border-color);
  overflow: hidden;
  display: flex;
  flex-direction: column;
  
  &.quadrant-1 { order: 1; }
  &.quadrant-2 { order: 2; }
  &.quadrant-3 { order: 3; }
  &.quadrant-4 { order: 4; }
}

.quadrant-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: var(--paper-cream);
  border-bottom: 2px solid;
  
  .quadrant-dot {
    width: 10px;
    height: 10px;
    border-radius: 50%;
  }
  
  .quadrant-label {
    font-weight: 500;
    color: var(--ink-black);
  }
  
  .quadrant-desc {
    font-size: $font-size-small;
    color: var(--ink-light);
  }
  
  .quadrant-count {
    margin-left: auto;
    font-size: $font-size-small;
    color: var(--ink-light);
    background: var(--paper-white);
    padding: 2px 8px;
    border-radius: 10px;
  }
}

.quadrant-content {
  flex: 1;
  padding: 12px;
  overflow-y: auto;
  max-height: 400px;
}

// 响应式
@media (max-width: 768px) {
  .stats-row {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-bar {
    flex-direction: column;
    gap: 12px;
    
    .filter-left {
      flex-wrap: wrap;
      width: 100%;
    }
  }
  
  .quadrant-view {
    grid-template-columns: 1fr;
    grid-template-rows: auto;
  }
}
</style>
