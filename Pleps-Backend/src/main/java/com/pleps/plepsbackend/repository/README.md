# Repository 数据访问层

## 职责
- 定义数据库操作接口
- 使用Spring Data JPA简化数据访问

## 规范
- 继承 `JpaRepository<Entity, ID>`
- 使用方法命名规则自动生成查询
- 复杂查询使用 `@Query` 注解

## 文件列表
- ✅ `UserRepository.java` - 用户数据访问
- ✅ `CourseRepository.java` - 课程数据访问
- ✅ `CourseScheduleRepository.java` - 课程时间安排数据访问
- ✅ `TaskRepository.java` - 任务数据访问（含统计查询方法）
- ✅ `PomodoroRecordRepository.java` - 番茄钟记录数据访问（含统计查询方法）
- ✅ `KptReviewRepository.java` - KPT复盘数据访问（支持日历查询）
- ✅ `UserSettingsRepository.java` - 用户设置数据访问

## 统计相关查询方法

### PomodoroRecordRepository 新增方法
- `findHeatmapData(userId, startDate, endDate)` - 热力图数据查询
- `countCompletedInRange(userId, start, end)` - 范围内完成番茄数
- `countInterruptedInRange(userId, start, end)` - 范围内中断番茄数
- `sumFocusDurationInRange(userId, start, end)` - 范围内专注时长
- `countActiveDaysInRange(userId, start, end)` - 范围内活跃天数
- `countAllCompleted(userId)` - 总完成番茄数
- `countAll(userId)` - 总番茄数
- `sumAllFocusDuration(userId)` - 总专注时长
- `findAllActiveDates(userId)` - 所有活跃日期（用于连续天数计算）

### TaskRepository 新增方法
- `countCompletedInRange(userId, start, end)` - 范围内完成任务数
- `countCreatedInRange(userId, start, end)` - 范围内创建任务数
- `countAllMainTasks(userId)` - 总主任务数
- `countCompletedMainTasks(userId)` - 已完成主任务数
