# Pinia 状态管理

全局状态存储。

## 当前文件

| Store | 说明 | 状态 |
|-------|------|------|
| `user.js` | 用户状态（token、用户信息、登录/登出） | ✅ 已完成 |
| `course.js` | 课程数据（课程列表、周课表、CRUD） | ✅ 已完成 |
| `task.js` | 任务数据（任务列表、今日任务、CRUD） | ✅ 已完成 |
| `pomodoro.js` | 番茄钟状态（计时器、设置、记录） | ✅ 已完成 |
| `review.js` | 复盘数据（复盘列表、日历、CRUD） | ✅ 已完成 |
| `statistics.js` | 统计数据（热力图、趋势、总览） | ✅ 已完成 |
| `settings.js` | 用户设置（番茄钟、学期、主题） | ✅ 已完成 |

## user.js

```javascript
import { useUserStore } from '@/stores/user'
const userStore = useUserStore()

// 状态
userStore.token        // JWT Token
userStore.user         // 用户信息
userStore.isLoggedIn   // 是否已登录

// 方法
await userStore.login({ username, password })
await userStore.register({ username, password, email })
userStore.logout()
```

## course.js

```javascript
import { useCourseStore } from '@/stores/course'
const courseStore = useCourseStore()

// 状态
courseStore.courses      // 课程列表
courseStore.schedule     // 周课表数据
courseStore.loading      // 加载状态
courseStore.currentTerm  // 当前学期（如 '2024-Fall'）
courseStore.currentWeek  // 当前周次（1-20）

// 计算属性
courseStore.termOptions  // 学期选项列表

// 方法
await courseStore.fetchCourses(term)           // 获取课程列表
await courseStore.fetchSchedule(term, week)    // 获取周课表
await courseStore.createCourse(data)           // 创建课程
await courseStore.updateCourse(id, data)       // 更新课程
await courseStore.deleteCourse(id)             // 删除课程
courseStore.setCurrentTerm(term)               // 设置当前学期
courseStore.setCurrentWeek(week)               // 设置当前周次
```

### 课程数据结构

```javascript
// 课程对象
{
  id: 1,
  name: '高等数学',
  teacher: '张教授',
  location: '教学楼A101',
  color: '#c45c4a',
  term: '2024-Fall',
  credit: 4.0,
  schedules: [
    {
      id: 1,
      dayOfWeek: 1,      // 1-7 周一到周日
      startSection: 1,   // 开始节次
      endSection: 2,     // 结束节次
      location: '教学楼A101',
      weeks: [1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16]
    }
  ]
}
```

## task.js

```javascript
import { useTaskStore } from '@/stores/task'
const taskStore = useTaskStore()

// 状态
taskStore.tasks          // 任务列表（主任务，含children）
taskStore.todayTasks     // 今日任务
taskStore.loading        // 加载状态
taskStore.currentFilter  // 当前筛选条件 { status, priority, quadrant }

// 计算属性
taskStore.todoTasks      // 待办任务
taskStore.doingTasks     // 进行中任务
taskStore.doneTasks      // 已完成任务
taskStore.taskCount      // 任务总数
taskStore.todoCount      // 待办数量
taskStore.doingCount     // 进行中数量
taskStore.doneCount      // 已完成数量
taskStore.tasksByQuadrant // 按四象限分组
taskStore.parentOptions  // 可作为父任务的列表

// 方法
await taskStore.fetchTasks(filter)             // 获取任务列表
await taskStore.fetchTodayTasks()              // 获取今日任务
await taskStore.createTask(data)               // 创建任务
await taskStore.updateTask(id, data)           // 更新任务
await taskStore.deleteTask(id)                 // 删除任务
await taskStore.updateStatus(id, status)       // 更新状态
taskStore.setFilter(filter)                    // 设置筛选条件
taskStore.clearFilter()                        // 清除筛选条件
taskStore.findTaskById(id)                     // 查找任务
```

## 使用规范

采用 Composition API 风格（Setup Store）：

```javascript
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useXxxStore = defineStore('xxx', () => {
  const list = ref([])
  const loading = ref(false)
  const count = computed(() => list.value.length)
  
  const fetchList = async () => { ... }
  
  return { list, loading, count, fetchList }
})
```
```


## pomodoro.js

```javascript
import { usePomodoroStore } from '@/stores/pomodoro'
const pomodoroStore = usePomodoroStore()

// 状态
pomodoroStore.status          // 'idle' | 'focusing' | 'paused' | 'resting'
pomodoroStore.remaining       // 剩余秒数
pomodoroStore.duration        // 总时长（秒）
pomodoroStore.pomodoroCount   // 今日完成数
pomodoroStore.settings        // 设置
pomodoroStore.todayRecords    // 今日记录（从后端API获取）
pomodoroStore.currentPomodoroId // 当前番茄钟记录ID（用于API调用）

// 计算属性
pomodoroStore.isRunning       // 是否运行中
pomodoroStore.isPaused        // 是否暂停
pomodoroStore.isIdle          // 是否空闲
pomodoroStore.formattedTime   // 格式化时间 "MM:SS"
pomodoroStore.progress        // 进度百分比 0-100
pomodoroStore.todayFocusMinutes    // 今日专注分钟数
pomodoroStore.todayCompletedCount  // 今日完成番茄数

// 方法
pomodoroStore.init()                    // 初始化（从localStorage恢复 + 从后端获取今日记录）
pomodoroStore.fetchTodayRecords()       // 从后端获取今日记录
pomodoroStore.startFocus(taskId)        // 开始专注（调用后端API）
pomodoroStore.startBreak()              // 开始休息
pomodoroStore.pause()                   // 暂停（调用后端API）
pomodoroStore.resume()                  // 继续（调用后端API）
pomodoroStore.stop(reason)              // 结束/中断（调用后端API）
pomodoroStore.complete()                // 完成（调用后端API）
pomodoroStore.skipBreak()               // 跳过休息
pomodoroStore.reset()                   // 重置
pomodoroStore.updateSettings(settings)  // 更新设置
```

> **重要**：番茄钟数据现已与后端API完全同步。开始、暂停、继续、结束等操作都会实时调用后端API，确保数据持久化和统计准确性。

### 设置结构

```javascript
{
  focusDuration: 1500,        // 专注时长（秒）
  shortBreakDuration: 300,    // 短休息（秒）
  longBreakDuration: 900,     // 长休息（秒）
  longBreakInterval: 4,       // 每N个番茄后长休息
  autoStartBreak: true,       // 自动开始休息
  soundEnabled: true,         // 音效总开关
  startSoundEnabled: true,    // 开始提示音
  completeSoundEnabled: true, // 完成钟声
  whiteNoise: 'none',         // 白噪音类型：none/rain/guqin/bamboo/local
  localAudioFile: null,       // 本地音频文件（File对象，whiteNoise为local时使用）
}
```

## review.js ✅ 已完成

```javascript
import { useReviewStore } from '@/stores/review'
const reviewStore = useReviewStore()

// 状态
reviewStore.reviews        // 复盘列表
reviewStore.currentReview  // 当前查看/编辑的复盘
reviewStore.calendarData   // 日历数据
reviewStore.loading        // 加载状态
reviewStore.selectedDate   // 选中的日期

// 方法
await reviewStore.fetchReviews(page, size)     // 获取复盘列表
await reviewStore.fetchByDate(date)            // 按日期获取
await reviewStore.fetchCalendar(year, month)   // 获取日历数据
await reviewStore.createReview(data)           // 创建复盘
await reviewStore.updateReview(id, data)       // 更新复盘
await reviewStore.convertToTask(reviewId, data) // Try转任务
reviewStore.setSelectedDate(date)              // 设置选中日期
```

### 复盘数据结构

```javascript
// 复盘对象
{
  id: 1,
  userId: 1,
  reviewDate: '2025-01-02',
  keepContent: '今天专注学习了3个番茄钟\n坚持了早起计划',
  problemContent: '下午容易犯困\n任务拆分不够细致',
  tryContent: '明天尝试午休15分钟\n把大任务拆成更小的子任务',
  mood: 4,
  summary: '整体还不错，继续保持',
  createdAt: '2025-01-02T22:00:00',
  updatedAt: '2025-01-02T22:00:00'
}

// 日历数据
[
  { date: '2025-01-01', hasMood: true, mood: 3 },
  { date: '2025-01-02', hasMood: true, mood: 4 }
]
```

## statistics.js ✅ 已完成

```javascript
import { useStatisticsStore } from '@/stores/statistics'
const statisticsStore = useStatisticsStore()

// 状态
statisticsStore.heatmapData    // 热力图数据
statisticsStore.dailyStats     // 每日统计
statisticsStore.weeklyStats    // 周统计
statisticsStore.monthlyStats   // 月统计
statisticsStore.overview       // 总览数据
statisticsStore.loading        // 加载状态
statisticsStore.currentYear    // 当前年份（热力图用）

// 方法
await statisticsStore.fetchHeatmap(year)           // 获取热力图数据
await statisticsStore.fetchDailyStats(date)        // 获取每日统计
await statisticsStore.fetchWeeklyStats(year, week) // 获取周统计
await statisticsStore.fetchMonthlyStats(year, month) // 获取月统计
await statisticsStore.fetchOverview()              // 获取总览数据
statisticsStore.setCurrentYear(year)               // 设置当前年份
```

## settings.js ✅ 已完成

```javascript
import { useSettingsStore } from '@/stores/settings'
const settingsStore = useSettingsStore()

// 状态
settingsStore.settings         // 用户设置对象
settingsStore.loading          // 加载状态

// 方法
await settingsStore.fetchSettings()              // 获取设置
await settingsStore.updateSettings(data)         // 更新设置
settingsStore.getCurrentWeek()                   // 计算当前周次（基于学期开始日期）
```

### 设置数据结构

```javascript
{
  // 番茄钟设置
  focusDuration: 25,           // 专注时长（分钟）
  shortBreakDuration: 5,       // 短休息（分钟）
  longBreakDuration: 15,       // 长休息（分钟）
  longBreakInterval: 4,        // 每N个番茄后长休息
  autoStartBreak: true,        // 自动开始休息
  
  // 音效设置
  soundEnabled: true,          // 音效总开关
  startSoundEnabled: true,     // 开始提示音
  completeSoundEnabled: true,  // 完成钟声
  
  // 学期设置
  semesterStart: '2025-02-24', // 学期开始日期
  totalWeeks: 20,              // 学期总周数
  
  // 主题设置
  theme: 'light'               // 主题 ('light' | 'dark')
}
```

### getCurrentWeek() 方法

根据 `semesterStart` 计算当前是第几周，返回 1-20 之间的数字。
- 学期开始前返回 1
- 学期结束后返回 totalWeeks
- 已联动到 Course.vue 和 Dashboard.vue

### 统计数据结构

```javascript
// 热力图数据
[
  { date: '2025-01-01', pomodoroCount: 5, focusMinutes: 125 },
  { date: '2025-01-02', pomodoroCount: 3, focusMinutes: 75 }
]

// 每日统计
{
  date: '2025-01-01',
  focusMinutes: 125,
  completedPomodoros: 5,
  interruptedPomodoros: 1,
  completedTasks: 3,
  createdTasks: 2,
  completionRate: 83.3
}

// 周统计
{
  year: 2025,
  week: 1,
  startDate: '2024-12-30',
  endDate: '2025-01-05',
  totalFocusMinutes: 450,
  totalPomodoros: 20,
  completedPomodoros: 18,
  interruptedPomodoros: 2,
  dailyAvgMinutes: 64.3,
  completionRate: 90.0
}

// 月统计
{
  year: 2025,
  month: 1,
  totalFocusMinutes: 1800,
  totalPomodoros: 80,
  completedPomodoros: 72,
  interruptedPomodoros: 8,
  activeDays: 25,
  dailyAvgMinutes: 72.0,
  completionRate: 90.0
}

// 总览数据
{
  totalFocusMinutes: 5400,
  totalPomodoros: 240,
  totalTasks: 50,
  completedTasks: 35,
  totalReviews: 20,
  currentStreak: 5,
  longestStreak: 12,
  taskCompletionRate: 70.0,
  pomodoroCompletionRate: 85.0
}
```
