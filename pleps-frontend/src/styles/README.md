# 全局样式

新中式主题样式配置。

## 当前文件

| 文件 | 说明 | 状态 |
|------|------|------|
| `variables.scss` | SCSS 变量定义（颜色、字体、圆角等） | ✅ 已完成 |
| `global.scss` | 全局样式（重置、通用类） | ✅ 已完成 |
| `element.scss` | Element Plus 主题覆盖 | ✅ 已完成 |

## 主题配色

### 墨色系（文字）
- `$ink-black: #2c2c2c` - 浓墨，标题
- `$ink-gray: #5a5a5a` - 淡墨，正文
- `$ink-light: #8c8c8c` - 残墨，次要文字

### 宣纸色系（背景）
- `$paper-white: #faf8f5` - 宣纸白，主背景
- `$paper-cream: #f5f2eb` - 米色，卡片背景
- `$paper-warm: #ebe6db` - 暖白，悬浮背景

### 点缀色
- `$cinnabar: #c45c4a` - 朱砂红，重要/警告
- `$jade-green: #5d9c7c` - 青玉绿，成功/完成
- `$indigo: #4a6fa5` - 靛蓝，链接/主操作
- `$gold: #c9a86c` - 琥珀金，高亮/星标

## 使用方式

### SCSS 变量
```scss
@import '@/styles/variables.scss';

.card {
  background: $paper-cream;
  color: $ink-gray;
  border: 1px solid $border-color;
}
```

### CSS 变量
```css
.card {
  background: var(--paper-cream);
  color: var(--ink-gray);
}
```

## 通用类（global.scss）

```html
<!-- 文字颜色 -->
<span class="text-primary">靛蓝文字</span>
<span class="text-success">青玉绿文字</span>
<span class="text-warning">琥珀金文字</span>
<span class="text-danger">朱砂红文字</span>
<span class="text-muted">灰色文字</span>

<!-- 背景色 -->
<div class="bg-white">宣纸白背景</div>
<div class="bg-cream">米色背景</div>
<div class="bg-warm">暖白背景</div>

<!-- 卡片 -->
<div class="card">卡片样式</div>

<!-- 页面容器 -->
<div class="page-container">
  <div class="page-header">
    <h1>标题</h1>
  </div>
</div>
```
