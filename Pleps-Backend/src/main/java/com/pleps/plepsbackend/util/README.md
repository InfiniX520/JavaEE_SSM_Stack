# Util 工具类层

## 职责
- 通用工具方法
- 业务相关工具类

## 规范
- 工具类使用静态方法
- 或使用 `@Component` 注解注入使用

## 文件列表
- ✅ `WeekParser.java` - 课表周次解析工具
  - 支持格式："1-16周"、"1-16周(单)"、"1-16周(双)"、"1,3,5,7周"
  - 方法：parse()、toJson()、fromJson()、containsWeek()
- `DateUtil.java` - 日期工具类（可选）
