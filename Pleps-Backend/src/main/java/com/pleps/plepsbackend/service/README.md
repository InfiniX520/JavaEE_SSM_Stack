# Service 业务逻辑层

## 职责
- 处理核心业务逻辑
- 调用Repository层进行数据操作
- 实现事务管理

## 规范
- 接口定义在 `service/` 目录
- 实现类放在 `service/impl/` 目录
- 使用 `@Service` 注解
- **不使用Lombok**，使用构造器注入
- 复杂业务逻辑需添加注释说明

## 文件列表
- ✅ `UserService.java` - 用户服务接口
- ✅ `CourseService.java` - 课程服务接口
- ✅ `TaskService.java` - 任务服务接口
- ✅ `PomodoroService.java` - 番茄钟服务接口
- ✅ `ReviewService.java` - 复盘服务接口（支持Try转任务）
- ✅ `StatisticsService.java` - 统计服务接口
- ✅ `SettingsService.java` - 用户设置服务接口

## 实现类列表 (impl/)
- ✅ `UserServiceImpl.java` - 用户服务实现（注册时自动初始化用户设置，支持更新资料和修改密码）
- ✅ `CourseServiceImpl.java` - 课程服务实现
- ✅ `TaskServiceImpl.java` - 任务服务实现
- ✅ `PomodoroServiceImpl.java` - 番茄钟服务实现
- ✅ `ReviewServiceImpl.java` - 复盘服务实现
- ✅ `StatisticsServiceImpl.java` - 统计服务实现（热力图、每日/周/月统计、总览、连续天数计算）
- ✅ `SettingsServiceImpl.java` - 用户设置服务实现（支持部分更新、参数验证）
