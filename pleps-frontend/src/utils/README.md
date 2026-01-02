# 工具函数

通用工具方法。

## 当前文件

| 文件 | 说明 | 状态 |
|------|------|------|
| `index.js` | 主入口，包含所有工具函数 | ✅ 已完成 |

## 已实现函数

### formatDate(date, format)
日期格式化
```javascript
import { formatDate } from '@/utils'

formatDate(new Date())                    // '2024-12-30'
formatDate(new Date(), 'YYYY-MM-DD HH:mm') // '2024-12-30 14:30'
```

### formatTime(seconds)
秒数转时间显示（用于番茄钟）
```javascript
import { formatTime } from '@/utils'

formatTime(1500) // '25:00'
formatTime(90)   // '01:30'
```

### storage
本地存储封装
```javascript
import { storage } from '@/utils'

storage.set('key', { name: 'value' })  // 自动 JSON 序列化
storage.get('key')                      // 自动 JSON 解析
storage.remove('key')
storage.clear()
```

### debounce(fn, delay)
防抖函数
```javascript
import { debounce } from '@/utils'

const search = debounce((keyword) => {
  // 搜索逻辑
}, 300)
```

### throttle(fn, delay)
节流函数
```javascript
import { throttle } from '@/utils'

const scroll = throttle(() => {
  // 滚动处理
}, 100)
```

## audioStorage - 本地音频存储

使用 IndexedDB 存储用户选择的本地音频文件，实现跨页面刷新的持久化。

```javascript
import { 
  saveAudioFile, 
  loadAudioFile, 
  deleteAudioFile,
  hasStoredAudio,
  getStoredFilename 
} from '@/utils/audioStorage'

// 保存音频文件到 IndexedDB
await saveAudioFile(file)

// 加载已存储的音频（返回 { url, name, size, savedAt } 或 null）
const audioData = await loadAudioFile()

// 删除存储的音频
await deleteAudioFile()

// 快速检查是否有存储的音频（不需要打开 IndexedDB）
if (hasStoredAudio()) { ... }

// 获取存储的文件名
const filename = getStoredFilename()
```

## 待添加函数

- `parseWeekString(str)` - 解析课表周次字符串（如 "1-16周(双)"）
- `generateTermOptions()` - 生成学期选项列表

## 已在其他模块实现

- `getCurrentWeek()` - 计算当前周次，已在 `settingsStore` 中实现，基于学期开始日期计算
