<script setup>
/**
 * 每日详情卡片组件
 * 显示选中日期的详细统计数据
 */
import { computed } from 'vue'
import { Timer, Clock, Check, TrendCharts } from '@element-plus/icons-vue'

const props = defineProps({
  date: {
    type: String,
    default: ''
  },
  stats: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

// 格式化日期显示
const formattedDate = computed(() => {
  if (!props.date) return '今日'
  const d = new Date(props.date)
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const target = new Date(d)
  target.setHours(0, 0, 0, 0)
  
  if (target.getTime() === today.getTime()) return '今日'
  
  const yesterday = new Date(today)
  yesterday.setDate(yesterday.getDate() - 1)
  if (target.getTime() === yesterday.getTime()) return '昨日'
  
  return `${d.getMonth() + 1}月${d.getDate()}日`
})

// 格式化时长
function formatDuration(minutes) {
  if (!minutes || minutes === 0) return '0分钟'
  if (minutes < 60) return `${minutes}分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}

// 统计项配置
const statItems = computed(() => [
  {
    icon: Timer,
    label: '专注时长',
    value: formatDuration(props.stats?.focusMinutes || 0),
    color: '#4a6fa5'
  },
  {
    icon: Clock,
    label: '完成番茄',
    value: `${props.stats?.completedPomodoros || 0}个`,
    color: '#c45c4a'
  },
  {
    icon: Check,
    label: '完成任务',
    value: `${props.stats?.completedTasks || 0}个`,
    color: '#5d9c7c'
  },
  {
    icon: TrendCharts,
    label: '完成率',
    value: `${props.stats?.completionRate || 0}%`,
    color: '#c9a86c'
  }
])
</script>

<template>
  <div class="daily-detail" v-loading="loading">
    <div class="detail-header">
      <span class="detail-title">{{ formattedDate }}数据</span>
    </div>
    <div class="detail-grid">
      <div 
        v-for="item in statItems" 
        :key="item.label" 
        class="detail-item"
      >
        <el-icon :size="20" :style="{ color: item.color }">
          <component :is="item.icon" />
        </el-icon>
        <div class="item-content">
          <span class="item-label">{{ item.label }}</span>
          <span class="item-value" :style="{ color: item.color }">{{ item.value }}</span>
        </div>
      </div>
    </div>
    <div v-if="!stats" class="empty-tip">
      暂无数据
    </div>
  </div>
</template>

<style lang="scss" scoped>
.daily-detail {
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  padding: 16px;
  border: 1px solid var(--border-color, #e8e4dc);
}

.detail-header {
  margin-bottom: 16px;
}

.detail-title {
  font-size: 16px;
  font-weight: 600;
  color: var(--ink-black, #2c2c2c);
  font-family: "Source Han Serif SC", "Noto Serif SC", serif;
}

.detail-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background: var(--paper-white, #faf8f5);
  border-radius: 6px;
}

.item-content {
  display: flex;
  flex-direction: column;
}

.item-label {
  font-size: 12px;
  color: var(--ink-light, #8c8c8c);
}

.item-value {
  font-size: 16px;
  font-weight: 600;
  margin-top: 2px;
}

.empty-tip {
  text-align: center;
  color: var(--ink-light, #8c8c8c);
  font-size: 14px;
  padding: 20px 0;
}

// 响应式
@media (max-width: 480px) {
  .detail-grid {
    grid-template-columns: 1fr;
  }
}
</style>
