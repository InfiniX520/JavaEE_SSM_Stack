# Common 公共类层

## 职责
- 统一返回格式
- 全局异常处理
- 公共常量定义

## 规范
- 统一使用 `Result<T>` 作为API返回格式
- **不使用Lombok**，手动编写getter/setter（避免注解处理器问题）

## 文件列表
- ✅ `Result.java` - 统一返回结果封装
- ✅ `GlobalExceptionHandler.java` - 全局异常处理器
- ✅ `BusinessException.java` - 业务异常类（含错误码枚举）

## 使用示例

```java
// 成功响应
return Result.success(data);

// 错误响应
return Result.error("操作失败");
return Result.badRequest("参数错误");

// 抛出业务异常
throw new BusinessException("用户不存在");
throw new BusinessException(BusinessException.ErrorCode.USER_NOT_FOUND);
```
