# API 接口层

封装所有与后端交互的 HTTP 请求。

## 当前文件

| 文件 | 说明 | 状态 |
|------|------|------|
| `request.js` | Axios 实例封装，请求/响应拦截器 | ✅ 已完成 |
| `auth.js` | 认证接口（登录、注册、用户信息） | ✅ 已完成 |
| `course.js` | 课程管理接口 | ✅ 已完成 |
| `task.js` | 任务管理接口 | ✅ 已完成 |
| `pomodoro.js` | 番茄钟接口（预留，当前使用localStorage） | ✅ 已创建 |
| `review.js` | 复盘接口 | ✅ 已完成 |
| `statistics.js` | 统计数据接口 | ✅ 已完成 |
| `settings.js` | 用户设置接口 | ✅ 已完成 |

## auth.js

```javascript
import * as authApi from '@/api/auth'

await authApi.login({ username, password })  // 登录
await authApi.register({ username, email, password })  // 注册
await authApi.getUserInfo()  // 获取当前用户信息
await authApi.logout()  // 登出
```

## course.js

```javascript
import * as courseApi from '@/api/course'

await courseApi.getCourses({ term })  // 获取课程列表
await courseApi.getCourseById(id)  // 获取单个课程
await courseApi.createCourse(data)  // 创建课程
await courseApi.updateCourse(id, data)  // 更新课程
await courseApi.deleteCourse(id)  // 删除课程
await courseApi.getSchedule({ term, week })  // 获取周课表
```

## task.js

```javascript
import * as taskApi from '@/api/task'

await taskApi.getTasks({ status, priority, quadrant })  // 获取任务列表（支持筛选）
await taskApi.getTaskById(id)  // 获取任务详情（含子任务）
await taskApi.createTask(data)  // 创建任务
await taskApi.updateTask(id, data)  // 更新任务
await taskApi.deleteTask(id)  // 删除任务
await taskApi.updateTaskStatus(id, status)  // 更新任务状态
await taskApi.getTodayTasks()  // 获取今日任务
```

## 统一返回格式

后端返回格式：
```json
{
  "code": 200,
  "message": "success",
  "data": { }
}
```

响应拦截器会自动：
- 提取 `data` 字段返回
- 非 200 状态显示错误提示
- 401 状态自动跳转登录页

## 使用规范

```javascript
// 推荐：命名空间导入
import * as courseApi from '@/api/course'
const res = await courseApi.getCourses({ term: '2024-Fall' })

// 或：解构导入
import { getCourses, createCourse } from '@/api/course'
```


## review.js ✅ 已完成

```javascript
import * as reviewApi from '@/api/review'

await reviewApi.getReviews({ page, size })  // 获取复盘列表（分页）
await reviewApi.getReviewByDate(date)  // 按日期获取复盘
await reviewApi.createReview(data)  // 创建复盘
await reviewApi.updateReview(id, data)  // 更新复盘
await reviewApi.getCalendar(year, month)  // 获取日历数据
await reviewApi.convertToTask(reviewId, data)  // Try转任务
```

## statistics.js ✅ 已完成

```javascript
import * as statisticsApi from '@/api/statistics'

await statisticsApi.getHeatmap(year)  // 获取热力图数据（指定年份）
await statisticsApi.getDailyStats(date)  // 获取每日统计
await statisticsApi.getWeeklyStats(year, week)  // 获取周统计
await statisticsApi.getMonthlyStats(year, month)  // 获取月统计
await statisticsApi.getOverview()  // 获取总览数据
```

### 响应数据结构

**热力图数据**
```javascript
[
  { date: "2025-01-01", pomodoroCount: 5, focusMinutes: 125 },
  { date: "2025-01-02", pomodoroCount: 3, focusMinutes: 75 }
]
```

**总览数据**
```javascript
{
  totalFocusMinutes: 5400,      // 累计专注时长（分钟）
  totalPomodoros: 240,          // 累计番茄数
  totalTasks: 50,               // 累计任务数
  completedTasks: 35,           // 已完成任务数
  totalReviews: 20,             // 累计复盘数
  currentStreak: 5,             // 当前连续天数
  longestStreak: 12,            // 最长连续天数
  taskCompletionRate: 70.0,     // 任务完成率
  pomodoroCompletionRate: 85.0  // 番茄完成率
}
```
