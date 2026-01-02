# 路由配置

Vue Router 路由管理。

## 当前路由

| 路径 | 名称 | 组件 | 需要登录 | 状态 |
|------|------|------|----------|------|
| `/login` | Login | Login.vue | ❌ | ✅ 已完成 |
| `/` | Dashboard | Dashboard.vue | ✅ | ✅ 已完成 |
| `/course` | Course | Course.vue | ✅ | ✅ 已完成 |
| `/task` | Task | Task.vue | ✅ | ✅ 已完成 |
| `/pomodoro` | Pomodoro | Pomodoro.vue | ✅ | ✅ 已完成 |
| `/review` | Review | Review.vue | ✅ | ✅ 已完成 |
| `/statistics` | Statistics | Statistics.vue | ✅ | ✅ 已完成 |
| `/settings` | Settings | Settings.vue | ✅ | ✅ 已完成 |

## 路由守卫

已实现功能：
- ✅ 未登录访问需要认证的页面 → 跳转 `/login`
- ✅ 已登录访问登录页 → 跳转 `/`

## 使用方式

```javascript
import { useRouter, useRoute } from 'vue-router'

const router = useRouter()
const route = useRoute()

// 编程式导航
router.push('/task')
router.push({ name: 'Task', query: { status: 'TODO' } })

// 获取当前路由信息
console.log(route.path)    // '/task'
console.log(route.name)    // 'Task'
console.log(route.query)   // { status: 'TODO' }
```

## 路由懒加载

所有页面组件都使用动态导入实现懒加载：
```javascript
component: () => import('@/views/Dashboard.vue')
```
