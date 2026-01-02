# Service Implementation 服务实现层

## 职责
- 实现Service接口定义的方法
- 包含具体的业务逻辑实现

## 规范
- 类名以 `Impl` 结尾，如 `UserServiceImpl`
- 使用 `@Service` 注解
- **不使用Lombok**，使用构造器注入依赖

## 文件列表
- ✅ `UserServiceImpl.java` - 用户服务实现（注册、登录、获取用户信息）
- ✅ `CourseServiceImpl.java` - 课程服务实现（CRUD、周课表查询）
- ✅ `TaskServiceImpl.java` - 任务服务实现（CRUD、状态管理、子任务）
