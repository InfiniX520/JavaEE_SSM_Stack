# 公共组件

可复用的 Vue 组件。

## 目录结构

```
components/
├── common/          # 通用组件
├── course/          # 课程相关组件 ✅
├── task/            # 任务相关组件
├── pomodoro/        # 番茄钟相关组件
└── README.md
```

## course/ 课程组件 ✅ 已完成

| 组件 | 说明 | 文件大小 |
|------|------|----------|
| `ColorPicker.vue` | 新中式颜色选择器，8种预设颜色 | ~80行 |
| `CourseForm.vue` | 课程表单弹窗，支持添加/编辑/多时间段 | ~350行 |
| `CourseList.vue` | 课程列表，卡片式展示 | ~150行 |
| `ScheduleTable.vue` | 周课表组件，7×6网格 | ~200行 |

### ColorPicker 使用

```vue
<ColorPicker v-model="color" />
```

预设颜色：朱砂红、青玉绿、靛蓝、琥珀金、墨灰、藕粉、松石绿、紫檀

### ScheduleTable 使用

```vue
<ScheduleTable 
  :schedule="scheduleData"
  :current-week="1"
  @click-course="handleClickCourse"
  @click-cell="handleClickCell"
/>
```

Props:
- `schedule` - 课表数据数组
- `currentWeek` - 当前周次

Events:
- `click-course` - 点击课程块
- `click-cell` - 点击空白格子

### CourseForm 使用

```vue
<CourseForm 
  v-model:visible="formVisible"
  :course="editingCourse"
  :current-term="currentTerm"
  @submit="handleSubmit"
/>
```

Props:
- `visible` - 弹窗显示状态
- `course` - 编辑时传入课程数据
- `currentTerm` - 当前学期

Events:
- `submit` - 提交表单 (data, id)

### CourseList 使用

```vue
<CourseList 
  :courses="courseList"
  :loading="loading"
  @edit="handleEdit"
  @delete="handleDelete"
/>
```

Props:
- `courses` - 课程数组
- `loading` - 加载状态

Events:
- `edit` - 编辑课程
- `delete` - 删除课程

## common/ 通用组件（待开发）

- `PageHeader.vue` - 页面标题栏
- `EmptyState.vue` - 空状态展示
- `ConfirmDialog.vue` - 确认弹窗

## task/ 任务组件 ✅ 已完成

| 组件 | 说明 | 状态 |
|------|------|------|
| `TaskList.vue` | 任务列表，按状态分组显示 | ✅ 已完成 |
| `TaskItem.vue` | 单个任务卡片，显示详情和操作 | ✅ 已完成 |
| `TaskForm.vue` | 任务表单弹窗，支持添加/编辑 | ✅ 已完成 |

### TaskList 使用

```vue
<TaskList 
  :tasks="taskList"
  :loading="loading"
  @edit="handleEdit"
  @delete="handleDelete"
  @status-change="handleStatusChange"
  @add-subtask="handleAddSubtask"
/>
```

Props:
- `tasks` - 任务数组（含children子任务）
- `loading` - 加载状态

Events:
- `edit` - 编辑任务
- `delete` - 删除任务
- `status-change` - 状态变更 (id, status)
- `add-subtask` - 添加子任务

### TaskItem 使用

```vue
<TaskItem 
  :task="task"
  :show-children="true"
  :indent="0"
  @edit="handleEdit"
  @delete="handleDelete"
  @status-change="handleStatusChange"
  @add-subtask="handleAddSubtask"
/>
```

Props:
- `task` - 任务对象
- `showChildren` - 是否显示子任务
- `indent` - 缩进级别（子任务用）

Events:
- `edit` - 编辑任务
- `delete` - 删除任务
- `status-change` - 状态变更
- `add-subtask` - 添加子任务

### TaskForm 使用

```vue
<TaskForm 
  v-model:visible="formVisible"
  :task="editingTask"
  :parent-task="parentTask"
  :parent-options="parentTasks"
  @submit="handleSubmit"
/>
```

Props:
- `visible` - 弹窗显示状态
- `task` - 编辑时传入任务数据
- `parentTask` - 创建子任务时传入父任务
- `parentOptions` - 可选父任务列表

Events:
- `submit` - 提交表单 (data, id)

### 设计规范

**优先级颜色**
```javascript
const priorityColors = {
  0: { label: '无', color: '#8c8c8c' },
  1: { label: '低', color: '#5d9c7c' },
  2: { label: '中', color: '#c9a86c' },
  3: { label: '高', color: '#c45c4a' },
}
```

**四象限标签**
```javascript
const quadrantLabels = {
  1: { label: '紧急重要', color: '#c45c4a' },
  2: { label: '重要不紧急', color: '#4a6fa5' },
  3: { label: '紧急不重要', color: '#c9a86c' },
  4: { label: '不紧急不重要', color: '#8c8c8c' },
}
```

**状态标签**
```javascript
const statusLabels = {
  TODO: { label: '待办', color: '#8c8c8c' },
  DOING: { label: '进行中', color: '#4a6fa5' },
  DONE: { label: '已完成', color: '#5d9c7c' },
}
```

## pomodoro/ 番茄钟组件 ✅ 已完成

| 组件 | 说明 | 文件大小 |
|------|------|----------|
| `PomodoroTimer.vue` | 圆形进度环计时器，支持显示/隐藏时间 | ~180行 |
| `TimerControls.vue` | 控制按钮组（开始/暂停/继续/结束） | ~130行 |
| `TimerSettings.vue` | 时长设置 + 音效配置 | ~120行 |
| `WhiteNoise.vue` | 白噪音播放器，5种音效 | ~150行 |
| `TodayRecords.vue` | 今日番茄记录列表 | ~120行 |

### PomodoroTimer 使用

```vue
<PomodoroTimer />
```

特性：
- 圆形进度环显示
- 默认隐藏时间数字（减少焦虑）
- 右下角眼睛图标切换显示/隐藏
- 靛蓝色（专注）/ 青玉绿色（休息）

### TimerControls 使用

```vue
<TimerControls />
```

按钮状态：
- 空闲：开始专注
- 专注中：暂停、结束
- 暂停：继续、结束
- 休息中：跳过休息

### TimerSettings 使用

```vue
<TimerSettings />
```

功能：
- 预设时长：15/25/45/60分钟
- 自定义时长：1-120分钟
- 音效开关：总开关 + 开始提示 + 完成钟声

### WhiteNoise 使用

```vue
<WhiteNoise />
```

音效选项（使用 Element Plus 图标）：
- 无（Close 图标）
- 雨打芭蕉（Drizzling 图标）
- 古琴轻音（Headset 图标）
- 竹林风声（Ship 图标）
- 本地音频（FolderOpened 图标）- 支持选择本地音频文件（50MB以内）

图标与设置页面保持一致，使用 `markRaw` 包装组件引用避免 Vue 响应式警告。

**本地音频持久化**：使用 IndexedDB 存储用户选择的音频文件，刷新页面后自动恢复，无需重新选择。

> **注意**：茶室环境音已移除，新增本地音频选项，用户可选择任意本地音频文件作为白噪音。

### TodayRecords 使用

```vue
<TodayRecords />
```

显示：完成数量、专注总时长、记录列表

## review/ 复盘组件 ✅ 已完成

| 组件 | 说明 | 文件大小 |
|------|------|----------|
| `ReviewCalendar.vue` | 月历视图，显示有复盘的日期和心情 | ~200行 |
| `KptForm.vue` | KPT表单，Keep/Problem/Try三栏输入 | ~180行 |
| `ReviewDetail.vue` | 复盘详情展示，支持Try转任务 | ~250行 |
| `MoodPicker.vue` | 心情选择器（1-5表情图标） | ~100行 |
| `TryToTaskDialog.vue` | Try转任务弹窗，支持批量和防重复 | ~220行 |

### ReviewCalendar 使用

```vue
<ReviewCalendar 
  :calendar-data="calendarData"
  :selected-date="selectedDate"
  :loading="loading"
  @select="handleDateSelect"
  @month-change="handleMonthChange"
/>
```

Props:
- `calendarData` - 日历数据数组 `[{ date, hasMood, mood }]`
- `selectedDate` - 当前选中日期 (yyyy-MM-dd)
- `loading` - 加载状态

Events:
- `select` - 选择日期 (date)
- `month-change` - 月份切换 ({ year, month })

特性：
- 6行7列月历网格
- 有复盘的日期显示心情颜色圆点
- 今日日期靛蓝边框高亮
- 选中日期背景高亮
- 支持上/下月切换和"今天"快捷按钮

### KptForm 使用

```vue
<KptForm 
  :review="editingReview"
  :selected-date="selectedDate"
  :loading="loading"
  @submit="handleSubmit"
  @cancel="handleCancel"
/>
```

Props:
- `review` - 编辑时传入复盘数据（新建时为null）
- `selectedDate` - 默认日期
- `loading` - 加载状态

Events:
- `submit` - 提交表单 (formData)
- `cancel` - 取消

特性：
- 心情必选（1-5级）
- Keep/Problem/Try三栏输入，支持换行分条
- 今日总结可选
- 自动区分新建/编辑模式

### ReviewDetail 使用

```vue
<ReviewDetail 
  ref="reviewDetailRef"
  :review="currentReview"
  @edit="handleEdit"
  @to-task="handleToTask"
  @batch-to-task="handleBatchToTask"
/>
```

Props:
- `review` - 复盘对象

Events:
- `edit` - 编辑复盘 (review)
- `to-task` - 单个Try转任务 ({ reviewId, tryContent, tryItems, convertedItems, onSuccess })
- `batch-to-task` - 批量转任务 ({ reviewId, tryItems, convertedItems, onSuccess })

特性：
- 显示日期、心情、KPT内容、今日总结
- Try项旁显示"转任务"按钮
- 已转换的Try项显示"已转换"标签并划线
- 多个Try项时显示"批量转任务"按钮
- 使用localStorage记录已转换状态，防止重复创建

### MoodPicker 使用

```vue
<MoodPicker v-model="mood" size="default" :disabled="false" />
```

Props:
- `modelValue` - 心情值 (1-5)
- `size` - 尺寸 ('small' | 'default' | 'large')
- `disabled` - 禁用状态

特性：
- 5个心情等级，使用表情图标
- 点击选择，选中状态高亮
- 支持三种尺寸

### TryToTaskDialog 使用

```vue
<TryToTaskDialog
  v-model:visible="dialogVisible"
  :review-id="reviewId"
  :try-content="tryContent"
  :try-items="tryItems"
  :converted-items="convertedItems"
  :loading="loading"
  @submit="handleSubmit"
/>
```

Props:
- `visible` - 弹窗显示状态
- `reviewId` - 复盘ID
- `tryContent` - 单条Try内容（单选模式）
- `tryItems` - 所有Try项数组（批量模式）
- `convertedItems` - 已转换的Try项数组
- `loading` - 加载状态

Events:
- `submit` - 提交
  - 单选模式: `{ reviewId, data: { title, description, priority, quadrant, dueDate } }`
  - 批量模式: `{ reviewId, items: [...], commonData: { description, priority, quadrant, dueDate } }`

特性：
- **单选模式**：点击单个Try项的"转任务"按钮
- **批量模式**：点击"批量转任务"按钮，可勾选多个Try项
- **防重复**：已转换的项显示"已转换"标签，不可再次选择
- **四象限支持**：可选择优先级(0-3)和四象限(1-4)
- 默认截止日期为明天18:00

### 设计规范

**心情配置**
```javascript
const moodConfig = {
  1: { emoji: '😞', label: '很差', color: '#c45c4a' },
  2: { emoji: '😕', label: '较差', color: '#c9a86c' },
  3: { emoji: '😐', label: '一般', color: '#8c8c8c' },
  4: { emoji: '🙂', label: '不错', color: '#4a6fa5' },
  5: { emoji: '😊', label: '很好', color: '#5d9c7c' }
}
```

**KPT区块配色**
```javascript
const kptConfig = {
  keep: { label: 'Keep · 保持', color: '#5d9c7c', bgColor: 'rgba(93, 156, 124, 0.1)', icon: 'Check' },
  problem: { label: 'Problem · 问题', color: '#c45c4a', bgColor: 'rgba(196, 92, 74, 0.1)', icon: 'Warning' },
  try: { label: 'Try · 尝试', color: '#4a6fa5', bgColor: 'rgba(74, 111, 165, 0.1)', icon: 'Promotion' }
}
```

**四象限配置**
```javascript
const quadrantOptions = [
  { value: 1, label: '紧急重要', color: '#c45c4a', icon: '🔴' },
  { value: 2, label: '重要不紧急', color: '#4a6fa5', icon: '🔵' },
  { value: 3, label: '紧急不重要', color: '#c9a86c', icon: '🟡' },
  { value: 4, label: '不紧急不重要', color: '#8c8c8c', icon: '⚪' }
]
```

**已转换状态存储**
```javascript
// localStorage key
const CONVERTED_STORAGE_KEY = 'kpt_converted_tries'

// 存储结构
[
  { reviewId: '1', items: ['尝试午休15分钟', '把大任务拆分'] },
  { reviewId: '2', items: ['早起锻炼'] }
]
```

## 命名规范

- 文件名：PascalCase（如 `TaskItem.vue`）
- 组件名：与文件名一致
- 使用 `<script setup>` 语法

## statistics/ 统计组件 ✅ 已完成

| 组件 | 说明 | 状态 |
|------|------|------|
| `OverviewCards.vue` | 数据概览卡片（5个关键指标） | ✅ 已完成 |
| `HeatmapChart.vue` | 学习热力图（ECharts calendar） | ✅ 已完成 |
| `TrendChart.vue` | 专注趋势图（折线/柱状图） | ✅ 已完成 |
| `TaskStats.vue` | 任务完成统计（环形图） | ✅ 已完成 |
| `DailyDetail.vue` | 每日详情卡片 | ✅ 已完成 |

### OverviewCards 使用（规划）

```vue
<OverviewCards :overview="overviewData" :loading="loading" />
```

Props:
- `overview` - 总览数据对象
- `loading` - 加载状态

特性：
- 5个关键指标卡片：累计专注、累计番茄、任务完成率、连续学习、最长连续
- 新中式卡片风格
- 任务完成率显示进度环

### HeatmapChart 使用（规划）

```vue
<HeatmapChart 
  :data="heatmapData" 
  :year="currentYear"
  :loading="loading"
  @year-change="handleYearChange"
/>
```

Props:
- `data` - 热力图数据数组 `[{ date, pomodoroCount, focusMinutes }]`
- `year` - 当前年份
- `loading` - 加载状态

Events:
- `year-change` - 年份切换 (year)

特性：
- 类似 GitHub 贡献图样式
- 墨色渐变配色（新中式）
- 悬浮显示详情（日期、番茄数、时长）
- 支持年份切换

### TrendChart 使用（规划）

```vue
<TrendChart 
  :data="trendData"
  :period="currentPeriod"
  :loading="loading"
  @period-change="handlePeriodChange"
/>
```

Props:
- `data` - 趋势数据
- `period` - 周期类型 ('daily' | 'weekly' | 'monthly')
- `loading` - 加载状态

Events:
- `period-change` - 周期切换 (period)

特性：
- 折线图 + 柱状图组合
- 双Y轴：时长 + 番茄数
- 支持日/周/月视图切换
- 新中式配色

### TaskStats 使用（规划）

```vue
<TaskStats :data="taskStatsData" :loading="loading" />
```

Props:
- `data` - 任务统计数据
- `loading` - 加载状态

特性：
- 任务完成率环形图
- 按状态分布（待办/进行中/已完成）
- 按四象限分布
- 新中式配色

### DailyDetail 使用（规划）

```vue
<DailyDetail :date="selectedDate" :stats="dailyStats" :loading="loading" />
```

Props:
- `date` - 选中日期
- `stats` - 每日统计数据
- `loading` - 加载状态

特性：
- 显示专注时长、番茄数、任务数
- 完成率
- 与前一天对比

### 设计规范

**热力图配色（墨色渐变）**
```javascript
const heatmapColors = [
  '#f5f2eb',  // 无数据 - 宣纸色
  '#e8e4dc',  // 1级 - 淡墨
  '#c9c5bc',  // 2级
  '#8c8c8c',  // 3级 - 残墨
  '#5a5a5a',  // 4级 - 淡墨
  '#2c2c2c'   // 5级 - 浓墨
]
```

**图表主题配色**
```javascript
const chartColors = {
  primary: '#4a6fa5',    // 靛蓝 - 主色
  success: '#5d9c7c',    // 青玉绿 - 完成
  warning: '#c9a86c',    // 琥珀金 - 进行中
  danger: '#c45c4a',     // 朱砂红 - 中断/紧急
  gray: '#8c8c8c',       // 墨灰 - 待办
  background: '#faf8f5'  // 宣纸白 - 背景
}
```

**总览卡片配置**
```javascript
const overviewCards = [
  { key: 'totalFocusMinutes', label: '累计专注', icon: 'Timer', color: '#4a6fa5' },
  { key: 'totalPomodoros', label: '累计番茄', icon: 'Apple', color: '#c45c4a' },
  { key: 'taskCompletionRate', label: '任务完成率', icon: 'Check', color: '#5d9c7c' },
  { key: 'currentStreak', label: '连续学习', icon: 'Flame', color: '#c9a86c' },
  { key: 'longestStreak', label: '最长连续', icon: 'Trophy', color: '#c9a86c' }
]
```
