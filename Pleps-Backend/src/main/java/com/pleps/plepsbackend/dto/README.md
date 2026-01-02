# DTO 数据传输对象层

## 职责
- 定义前后端数据传输的对象
- 隔离Entity与外部接口

## 子目录
- `request/` - 请求DTO，接收前端参数
- `response/` - 响应DTO（VO），返回给前端的数据

## 规范
- 请求DTO命名：`XxxDTO` 或 `XxxRequest`
- 响应DTO命名：`XxxVO` 或 `XxxResponse`
- 使用 `@Valid` 相关注解进行参数校验

## 文件列表

### request/
- ✅ `LoginDTO.java` - 登录请求
- ✅ `RegisterDTO.java` - 注册请求
- ✅ `ProfileUpdateDTO.java` - 用户资料更新请求
- ✅ `PasswordChangeDTO.java` - 修改密码请求
- ✅ `CourseDTO.java` - 课程创建/更新请求
- ✅ `CourseScheduleDTO.java` - 课程时间安排DTO
- ✅ `TaskDTO.java` - 任务创建/更新请求
- ✅ `TaskStatusDTO.java` - 任务状态更新请求
- ✅ `PomodoroStartDTO.java` - 开始番茄钟请求
- ✅ `PomodoroStopDTO.java` - 结束番茄钟请求
- ✅ `ReviewDTO.java` - 复盘创建/更新请求
- ✅ `TryToTaskDTO.java` - Try转任务请求
- ✅ `SettingsDTO.java` - 用户设置更新请求

### response/
- ✅ `UserVO.java` - 用户信息响应
- ✅ `LoginVO.java` - 登录响应（含Token）
- ✅ `CourseVO.java` - 课程响应
- ✅ `CourseScheduleVO.java` - 课程时间安排响应
- ✅ `ScheduleVO.java` - 日程视图响应
- ✅ `TaskVO.java` - 任务响应（含子任务）
- ✅ `PomodoroRecordVO.java` - 番茄钟记录响应
- ✅ `ReviewVO.java` - 复盘详情响应
- ✅ `ReviewCalendarVO.java` - 复盘日历数据响应
- ✅ `HeatmapVO.java` - 热力图数据点
- ✅ `DailyStatsVO.java` - 每日统计
- ✅ `WeeklyStatsVO.java` - 周统计
- ✅ `MonthlyStatsVO.java` - 月统计
- ✅ `OverviewVO.java` - 总览数据
- ✅ `SettingsVO.java` - 用户设置响应
