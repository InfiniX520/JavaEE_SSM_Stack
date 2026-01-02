# Response DTO (VO) 响应数据传输对象

## 职责
- 定义返回给前端的数据结构
- 控制数据暴露范围，隐藏敏感信息

## 规范
- 命名：`XxxVO` 或 `XxxResponse`
- 不暴露敏感字段（如密码）
- **不使用Lombok**，手动编写getter/setter

## 文件列表

### 用户模块
- ✅ `UserVO.java` - 用户信息响应
- ✅ `LoginVO.java` - 登录响应（含Token）

### 课程模块
- ✅ `CourseVO.java` - 课程响应
- ✅ `CourseScheduleVO.java` - 课程时间安排响应
- ✅ `ScheduleVO.java` - 日程视图响应

### 任务模块
- ✅ `TaskVO.java` - 任务响应（支持子任务递归）

### 番茄钟模块
- ✅ `PomodoroRecordVO.java` - 番茄钟记录响应

### 复盘模块
- ✅ `ReviewVO.java` - 复盘详情响应
- ✅ `ReviewCalendarVO.java` - 复盘日历数据响应

### 统计模块
- ✅ `HeatmapVO.java` - 热力图数据点（date, pomodoroCount, focusMinutes）
- ✅ `DailyStatsVO.java` - 每日统计（专注时长、番茄数、任务数、完成率）
- ✅ `WeeklyStatsVO.java` - 周统计（ISO周、日均时长、完成率）
- ✅ `MonthlyStatsVO.java` - 月统计（活跃天数、日均时长、完成率）
- ✅ `OverviewVO.java` - 总览数据（累计数据、连续天数、完成率）

### 用户设置模块
- ✅ `SettingsVO.java` - 用户设置响应
