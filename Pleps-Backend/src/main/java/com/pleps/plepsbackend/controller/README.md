# Controller 控制器层

## 职责
- 接收HTTP请求，处理请求参数
- 调用Service层处理业务逻辑
- 返回统一格式的响应结果

## 规范
- 使用 `@RestController` 注解
- 路径使用 kebab-case，如 `/api/pomodoro-records`
- 统一使用 `Result<T>` 作为返回类型
- 参数校验使用 `@Valid` 注解
- **不使用Lombok**，使用构造器注入

## 文件列表
- ✅ `AuthController.java` - 认证相关（登录、注册、获取用户信息）
- ✅ `CourseController.java` - 课程管理
- ✅ `TaskController.java` - 任务管理
- ✅ `PomodoroController.java` - 番茄钟
- ✅ `ReviewController.java` - KPT复盘（支持日历视图、Try转任务）
- ✅ `StatisticsController.java` - 数据统计（热力图、每日/周/月统计、总览）
- ✅ `SettingsController.java` - 用户设置（获取/更新设置）

## API端点

### 认证模块
- `POST /api/auth/register` - 用户注册
- `POST /api/auth/login` - 用户登录
- `GET /api/auth/info` - 获取当前用户信息（需Token）
- `PUT /api/auth/profile` - 更新用户资料（需Token）
- `PUT /api/auth/password` - 修改密码（需Token）

### 课程模块
- `GET /api/courses` - 获取课程列表（可选参数term）
- `GET /api/courses/{id}` - 获取课程详情
- `POST /api/courses` - 创建课程
- `PUT /api/courses/{id}` - 更新课程
- `DELETE /api/courses/{id}` - 删除课程
- `GET /api/courses/schedule` - 获取周课表（参数：term, week, dayOfWeek可选）

### 任务模块
- `GET /api/tasks` - 获取任务列表（可选参数：status, priority, quadrant）
- `GET /api/tasks/today` - 获取今日任务
- `GET /api/tasks/{id}` - 获取任务详情（含子任务）
- `POST /api/tasks` - 创建任务
- `PUT /api/tasks/{id}` - 更新任务
- `DELETE /api/tasks/{id}` - 删除任务（级联删除子任务）
- `PUT /api/tasks/{id}/status` - 更新任务状态

### 番茄钟模块
- `POST /api/pomodoro/start` - 开始番茄钟
- `PUT /api/pomodoro/{id}/pause` - 暂停番茄钟
- `PUT /api/pomodoro/{id}/resume` - 继续番茄钟
- `PUT /api/pomodoro/{id}/stop` - 结束番茄钟（完成/中断）
- `GET /api/pomodoro/today` - 获取今日番茄钟记录
- `GET /api/pomodoro/history` - 获取历史记录（分页）
- `GET /api/pomodoro/running` - 获取当前运行中的番茄钟

### 复盘模块
- `GET /api/reviews` - 获取复盘列表（分页）
- `GET /api/reviews/{id}` - 获取复盘详情
- `POST /api/reviews` - 创建复盘
- `PUT /api/reviews/{id}` - 更新复盘
- `DELETE /api/reviews/{id}` - 删除复盘
- `GET /api/reviews/date/{date}` - 按日期获取复盘
- `GET /api/reviews/calendar` - 获取日历数据（参数：year, month）
- `POST /api/reviews/{id}/to-task` - Try转任务

### 统计模块
- `GET /api/statistics/heatmap` - 热力图数据（参数：year，默认当年）
- `GET /api/statistics/daily` - 每日统计（参数：date，默认今天）
- `GET /api/statistics/weekly` - 周统计（参数：year, week，默认本周，使用ISO周）
- `GET /api/statistics/monthly` - 月统计（参数：year, month，默认本月）
- `GET /api/statistics/overview` - 总览数据（累计数据、连续天数、完成率）

### 用户设置模块
- `GET /api/settings` - 获取用户设置（无设置时自动创建默认值）
- `PUT /api/settings` - 更新用户设置（支持部分更新）
