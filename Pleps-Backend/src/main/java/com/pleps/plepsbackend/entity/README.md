# Entity 实体类层

## 职责
- 定义数据库表对应的Java实体
- 使用JPA注解映射表结构

## 规范
- 使用 `@Entity` 和 `@Table` 注解
- 主键使用 `@Id` 和 `@GeneratedValue`
- 表名使用 snake_case，如 `pomodoro_records`
- **不使用Lombok**，手动编写getter/setter
- 使用 `@PrePersist` 和 `@PreUpdate` 自动管理时间字段

## 文件列表
- ✅ `User.java` - 用户实体（对应users表）
- ✅ `Course.java` - 课程实体（对应courses表）
- ✅ `CourseSchedule.java` - 课程时间安排实体（对应course_schedules表）
- ✅ `Task.java` - 任务实体（对应tasks表，支持父子任务）
- ✅ `PomodoroRecord.java` - 番茄钟记录实体（对应pomodoro_records表）
- ✅ `KptReview.java` - KPT复盘实体（对应kpt_reviews表，每用户每天唯一）
- ✅ `UserSettings.java` - 用户设置实体（对应user_settings表，与users一对一）
