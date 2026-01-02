# Request DTO 请求数据传输对象

## 职责
- 接收前端请求参数
- 定义参数校验规则

## 规范
- 命名：`XxxDTO` 或 `XxxRequest`
- 使用校验注解：`@NotBlank`, `@NotNull`, `@Size`, `@Email` 等
- **不使用Lombok**，手动编写getter/setter

## 文件列表

### 用户模块
- ✅ `LoginDTO.java` - 登录请求（username, password）
- ✅ `RegisterDTO.java` - 注册请求（username, email, password）

### 课程模块
- ✅ `CourseDTO.java` - 课程创建/更新请求
- ✅ `CourseScheduleDTO.java` - 课程时间安排请求

### 任务模块
- ✅ `TaskDTO.java` - 任务创建/更新请求
- ✅ `TaskStatusDTO.java` - 任务状态更新请求

### 番茄钟模块
- ✅ `PomodoroStartDTO.java` - 番茄钟开始请求（taskId可选, duration可选）
- ✅ `PomodoroStopDTO.java` - 番茄钟结束请求（status, interruptReason可选, note可选）

### 复盘模块
- ✅ `ReviewDTO.java` - 复盘创建/更新请求
- ✅ `TryToTaskDTO.java` - Try转任务请求

### 统计模块
- 无请求DTO（统计接口仅使用URL参数）

### 用户设置模块
- ✅ `SettingsDTO.java` - 用户设置更新请求（支持部分更新）
