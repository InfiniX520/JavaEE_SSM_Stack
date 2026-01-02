# 静态资源

存放项目中使用的静态文件。

## 目录结构

```
assets/
├── audio/      # 白噪音音频文件（待添加）
├── images/     # 图片资源（待添加）
├── base.css    # Vue 默认基础样式
├── logo.svg    # Vue Logo
├── main.css    # Vue 默认主样式
└── README.md
```

## 音频文件

> **注意**：音频文件已移至 `public/audio/` 目录，详见 `public/audio/README.md`

### 提示音（必需）
- `start.mp3` - 开始专注提示音
- `bell.mp3` - 完成寺庙钟声

### 白噪音（可选）
- `rain.mp3` - 雨打芭蕉
- `guqin.mp3` - 古琴轻音
- `bamboo.mp3` - 竹林风声

> 注：用户也可以在番茄钟页面选择"本地音频"，使用自己的音乐文件

## images/ 图片资源（待添加）

- Logo 和图标
- 背景装饰图（水墨元素）
- 空状态插图

## 课程颜色预设

前端使用的新中式配色（用于课程标记）：

| 名称 | 色值 | 预览 |
|------|------|------|
| 朱砂红 | #c45c4a | 🔴 |
| 青玉绿 | #5d9c7c | 🟢 |
| 靛蓝 | #4a6fa5 | 🔵 |
| 琥珀金 | #c9a86c | 🟡 |
| 墨灰 | #5a5a5a | ⚫ |
| 藕粉 | #e8b4b8 | 🩷 |
| 松石绿 | #57c3c2 | 🩵 |
| 紫檀 | #7b5544 | 🟤 |

## 引用方式

```javascript
// 在 JS 中引用
import logo from '@/assets/images/logo.png'

// 在模板中引用
<img src="@/assets/images/logo.png" alt="logo" />

// 音频引用
const audio = new Audio(new URL('@/assets/audio/rain.mp3', import.meta.url).href)
```

## 注意事项

- `base.css` 和 `main.css` 是 Vue 默认生成的，可以删除（已使用自定义 global.scss）
- 图片建议压缩后再添加
- 音频文件较大，考虑使用 CDN 或懒加载
