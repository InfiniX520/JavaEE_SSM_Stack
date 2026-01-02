# Security 安全相关层

## 职责
- JWT令牌生成与验证
- 认证过滤器
- 安全相关工具类

## 规范
- JWT密钥从配置文件读取（`jwt.secret`）
- Token过期时间可配置（`jwt.expiration`，默认24小时）
- **不使用Lombok**，使用构造器注入

## 文件列表
- ✅ `JwtUtil.java` - JWT工具类（生成、解析、验证Token）
- ✅ `JwtFilter.java` - JWT认证过滤器（拦截请求验证Token）

## 使用示例

```java
// 生成Token
String token = jwtUtil.generateToken(userId, username);

// 验证Token
boolean valid = jwtUtil.validateToken(token);

// 获取用户信息
Long userId = jwtUtil.getUserIdFromToken(token);
String username = jwtUtil.getUsernameFromToken(token);
```

## Token格式
请求头: `Authorization: Bearer <token>`
