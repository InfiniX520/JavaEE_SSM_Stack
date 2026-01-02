# Config 配置类层

## 职责
- Spring Boot配置类
- 第三方组件配置

## 规范
- 使用 `@Configuration` 注解
- Bean定义使用 `@Bean` 注解
- **不使用Lombok**，使用构造器注入

## 文件列表
- ✅ `SecurityConfig.java` - Spring Security配置（JWT过滤器、放行路径、异常处理）
- ✅ `CorsConfig.java` - 跨域配置（允许前端跨域访问）

## 放行路径
- `/api/auth/login` - 登录
- `/api/auth/register` - 注册
- `/error` - 错误页面
- `/swagger-ui/**` - Swagger文档

## 端口配置
- 默认端口：8081（application.yml中配置）
