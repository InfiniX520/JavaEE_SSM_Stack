<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCourseStore } from '@/stores/course'
import { useTaskStore } from '@/stores/task'
import { useSettingsStore } from '@/stores/settings'
import * as statisticsApi from '@/api/statistics'

const router = useRouter()
const courseStore = useCourseStore()
const taskStore = useTaskStore()
const settingsStore = useSettingsStore()

// 番茄数据（从后端获取）
const todayPomodoros = ref(0)
const focusHours = ref(0)

// 今日任务（从store获取）
const todayTasks = computed(() => taskStore.todayTasks)

// 当前学期和周次
const currentTerm = ref('2024-2025-2')
const currentWeek = computed(() => settingsStore.getCurrentWeek())

// 获取今天是周几（1-7，周一到周日）
const getTodayDayOfWeek = () => {
  const day = new Date().getDay()
  return day === 0 ? 7 : day // 周日是0，转成7
}

const todayDayOfWeek = getTodayDayOfWeek()

// 星期名称
const weekDayNames = ['', '周一', '周二', '周三', '周四', '周五', '周六', '周日']
const todayName = weekDayNames[todayDayOfWeek]

// 今日课程（从schedule中筛选今天的）
const todayCourses = computed(() => {
  return courseStore.schedule
    .filter(course => course.dayOfWeek === todayDayOfWeek)
    .sort((a, b) => a.startSection - b.startSection)
})

// 节次时间映射
const sectionTimes = {
  1: '08:00', 2: '08:45', 3: '09:45', 4: '10:30', 5: '11:15',
  6: '14:00', 7: '14:45', 8: '15:45', 9: '16:30',
  10: '19:00', 11: '19:45', 12: '20:30'
}

// 获取课程时间显示
const getCourseTime = (course) => {
  const start = sectionTimes[course.startSection] || ''
  const endSection = course.endSection
  const endTimes = {
    1: '08:40', 2: '09:25', 3: '10:25', 4: '11:10', 5: '11:55',
    6: '14:40', 7: '15:25', 8: '16:25', 9: '17:10',
    10: '19:40', 11: '20:25', 12: '21:10'
  }
  const end = endTimes[endSection] || ''
  return `${start}-${end}`
}

// 跳转到任务页面
const goToTasks = () => {
  router.push('/task')
}

// 更新任务状态
const handleStatusChange = async (taskId, status) => {
  await taskStore.updateStatus(taskId, status)
  // 刷新今日任务
  await taskStore.fetchTodayTasks()
}

// 判断是否过期
const isOverdue = (task) => {
  if (!task.dueDate || task.status === 'DONE') return false
  const due = new Date(task.dueDate)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return due < today
}

// 格式化截止日期
const formatDueDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const tomorrow = new Date(today)
  tomorrow.setDate(tomorrow.getDate() + 1)
  
  if (date < today) return '已过期'
  if (date.toDateString() === today.toDateString()) return '今天'
  if (date.toDateString() === tomorrow.toDateString()) return '明天'
  return `${date.getMonth() + 1}/${date.getDate()}`
}

// 加载数据
onMounted(async () => {
  // 先加载设置，获取学期开始日期
  if (!settingsStore.initialized) {
    await settingsStore.fetchSettings()
  }
  
  await Promise.all([
    courseStore.fetchSchedule(currentTerm.value, currentWeek.value),
    taskStore.fetchTodayTasks(),
    loadTodayStats()
  ])
})

// 加载今日统计数据
async function loadTodayStats() {
  try {
    const today = new Date().toISOString().split('T')[0]
    const stats = await statisticsApi.getDailyStats(today)
    if (stats) {
      todayPomodoros.value = stats.completedPomodoros || 0
      // 专注时长转换为小时（保留1位小数）
      const minutes = stats.focusMinutes || 0
      focusHours.value = minutes >= 60 
        ? Math.round(minutes / 60 * 10) / 10 
        : Math.round(minutes / 60 * 10) / 10
    }
  } catch (e) {
    console.error('加载今日统计失败:', e)
  }
}

// 监听学期开始日期变化，重新加载课表
watch(() => settingsStore.settings.semesterStart, async (newVal) => {
  if (newVal) {
    await courseStore.fetchSchedule(currentTerm.value, currentWeek.value)
  }
})
</script>

<template>
  <div class="page-container">
    <div class="page-header">
      <h1>仪表盘</h1>
      <p class="subtitle">欢迎回来，开始今天的学习吧</p>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon todo">
            <el-icon><Tickets /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ todayTasks.length }}</div>
            <div class="stat-label">今日任务</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon pomodoro">
            <el-icon><Clock /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ todayPomodoros }}</div>
            <div class="stat-label">今日番茄</div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="stat-card">
          <div class="stat-icon focus">
            <el-icon><Timer /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ focusHours }}h</div>
            <div class="stat-label">专注时长</div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 内容区 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <!-- 今日课程 -->
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>今日课程</span>
              <el-tag size="small" type="info">{{ todayName }} · 第{{ currentWeek }}周</el-tag>
            </div>
          </template>
          
          <div v-if="todayCourses.length > 0" class="course-list">
            <div 
              v-for="course in todayCourses" 
              :key="`${course.courseId}-${course.startSection}`"
              class="course-item"
            >
              <div 
                class="course-color" 
                :style="{ backgroundColor: course.color }"
              ></div>
              <div class="course-info">
                <div class="course-name">{{ course.courseName }}</div>
                <div class="course-meta">
                  <span class="course-time">
                    <el-icon><Clock /></el-icon>
                    {{ getCourseTime(course) }} ({{ course.startSection }}-{{ course.endSection }}节)
                  </span>
                  <span class="course-location">
                    <el-icon><Location /></el-icon>
                    {{ course.location || '未设置' }}
                  </span>
                </div>
              </div>
            </div>
          </div>
          <el-empty v-else description="今天没有课程，好好休息吧~" />
        </el-card>
      </el-col>
      
      <!-- 待办任务 -->
      <el-col :span="8">
        <el-card class="today-task-card">
          <template #header>
            <div class="card-header">
              <span>今日任务</span>
              <el-button text size="small" @click="goToTasks">
                查看全部
                <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          
          <div v-if="todayTasks.length > 0" class="today-task-list">
            <div 
              v-for="task in todayTasks.slice(0, 5)" 
              :key="task.id"
              class="today-task-item"
              :class="{ 'is-overdue': isOverdue(task) }"
            >
              <el-checkbox 
                :model-value="task.status === 'DONE'"
                @change="(val) => handleStatusChange(task.id, val ? 'DONE' : 'TODO')"
              />
              <div class="task-content">
                <span class="task-title" :class="{ 'is-done': task.status === 'DONE' }">
                  {{ task.title }}
                </span>
                <span v-if="task.dueDate" class="task-due" :class="{ 'is-overdue': isOverdue(task) }">
                  {{ formatDueDate(task.dueDate) }}
                </span>
              </div>
            </div>
            <div v-if="todayTasks.length > 5" class="more-hint">
              还有 {{ todayTasks.length - 5 }} 项任务...
            </div>
          </div>
          <el-empty v-else description="今日暂无任务" :image-size="60">
            <el-button type="primary" size="small" @click="goToTasks">
              去创建任务
            </el-button>
          </el-empty>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.stat-card {
  :deep(.el-card__body) {
    display: flex;
    align-items: center;
    gap: 16px;
  }
}

.stat-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  
  &.todo {
    background: rgba(74, 111, 165, 0.1);
    color: var(--indigo);
  }
  
  &.pomodoro {
    background: rgba(196, 92, 74, 0.1);
    color: var(--cinnabar);
  }
  
  &.focus {
    background: rgba(93, 156, 124, 0.1);
    color: var(--jade-green);
  }
}

.stat-info {
  .stat-value {
    font-size: 28px;
    font-weight: 600;
    color: var(--ink-black);
  }
  
  .stat-label {
    font-size: $font-size-small;
    color: var(--ink-light);
  }
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.course-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.course-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px;
  background: var(--paper-cream);
  border-radius: $border-radius-small;
  transition: transform 0.2s;
  
  &:hover {
    transform: translateX(4px);
  }
  
  .course-color {
    width: 4px;
    height: 100%;
    min-height: 40px;
    border-radius: 2px;
    flex-shrink: 0;
  }
  
  .course-info {
    flex: 1;
    
    .course-name {
      font-weight: 500;
      color: var(--ink-black);
      margin-bottom: 6px;
    }
    
    .course-meta {
      display: flex;
      gap: 16px;
      font-size: $font-size-small;
      color: var(--ink-light);
      
      span {
        display: flex;
        align-items: center;
        gap: 4px;
      }
    }
  }
}

// 今日任务卡片
.today-task-card {
  height: 100%;
  
  :deep(.el-card__body) {
    padding: 16px;
  }
}

.today-task-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.today-task-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: var(--paper-cream);
  border-radius: $border-radius-small;
  transition: all 0.2s;
  
  &:hover {
    background: var(--paper-warm);
  }
  
  &.is-overdue {
    background: rgba(196, 92, 74, 0.05);
    border-left: 2px solid var(--cinnabar);
  }
  
  .task-content {
    flex: 1;
    display: flex;
    justify-content: space-between;
    align-items: center;
    min-width: 0;
  }
  
  .task-title {
    font-size: $font-size-body;
    color: var(--ink-black);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
    
    &.is-done {
      text-decoration: line-through;
      color: var(--ink-light);
    }
  }
  
  .task-due {
    font-size: $font-size-small;
    color: var(--ink-light);
    flex-shrink: 0;
    margin-left: 8px;
    
    &.is-overdue {
      color: var(--cinnabar);
      font-weight: 500;
    }
  }
}

.more-hint {
  text-align: center;
  font-size: $font-size-small;
  color: var(--ink-light);
  padding: 8px 0;
}
</style>
