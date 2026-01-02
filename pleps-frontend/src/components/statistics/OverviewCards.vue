<script setup>
/**
 * 数据概览卡片组件
 * 显示5个关键指标：累计专注、累计番茄、任务完成率、连续学习、最长连续
 */
import { computed } from 'vue'
import { Timer, Clock, Check, Sunny, Trophy } from '@element-plus/icons-vue'

const props = defineProps({
  overview: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

// 卡片配置
const cards = [
  { 
    key: 'totalFocusMinutes', 
    label: '累计专注', 
    icon: Timer,
    color: '#4a6fa5',
    format: (v) => formatDuration(v)
  },
  { 
    key: 'totalPomodoros', 
    label: '累计番茄', 
    icon: Clock,
    color: '#c45c4a',
    suffix: '个'
  },
  { 
    key: 'taskCompletionRate', 
    label: '任务完成率', 
    icon: Check,
    color: '#5d9c7c',
    suffix: '%',
    showProgress: true
  },
  { 
    key: 'currentStreak', 
    label: '连续学习', 
    icon: Sunny,
    color: '#c9a86c',
    suffix: '天'
  },
  { 
    key: 'longestStreak', 
    label: '最长连续', 
    icon: Trophy,
    color: '#c9a86c',
    suffix: '天'
  }
]

// 格式化时长
function formatDuration(minutes) {
  if (!minutes || minutes === 0) return '0分钟'
  if (minutes < 60) return `${minutes}分钟`
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
}

// 获取卡片值
function getCardValue(card) {
  if (!props.overview) return card.format ? card.format(0) : '0'
  const value = props.overview[card.key] || 0
  if (card.format) return card.format(value)
  return value + (card.suffix || '')
}

// 获取进度值（用于完成率）
function getProgressValue(card) {
  if (!props.overview || !card.showProgress) return 0
  return props.overview[card.key] || 0
}
</script>

<template>
  <div class="overview-cards" v-loading="loading">
    <div 
      v-for="card in cards" 
      :key="card.key" 
      class="card-item"
    >
      <div class="card-icon" :style="{ backgroundColor: card.color + '15', color: card.color }">
        <el-icon :size="24"><component :is="card.icon" /></el-icon>
      </div>
      <div class="card-content">
        <div class="card-label">{{ card.label }}</div>
        <div class="card-value" :style="{ color: card.color }">
          {{ getCardValue(card) }}
        </div>
        <!-- 进度环（任务完成率） -->
        <el-progress 
          v-if="card.showProgress"
          type="circle"
          :percentage="getProgressValue(card)"
          :width="40"
          :stroke-width="4"
          :color="card.color"
          class="card-progress"
        />
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
.overview-cards {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.card-item {
  flex: 1;
  min-width: 160px;
  background: var(--paper-cream, #f5f2eb);
  border-radius: 8px;
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 12px;
  border: 1px solid var(--border-color, #e8e4dc);
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-2px);
    box-shadow: 0 4px 12px var(--shadow-color, rgba(0, 0, 0, 0.08));
  }
}

.card-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-content {
  flex: 1;
  position: relative;
}

.card-label {
  font-size: 12px;
  color: var(--ink-light, #8c8c8c);
  margin-bottom: 4px;
}

.card-value {
  font-size: 20px;
  font-weight: 600;
  font-family: "Source Han Serif SC", "Noto Serif SC", serif;
}

.card-progress {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%);
}

// 响应式
@media (max-width: 768px) {
  .overview-cards {
    gap: 12px;
  }
  
  .card-item {
    min-width: calc(50% - 6px);
    padding: 12px;
  }
  
  .card-value {
    font-size: 16px;
  }
}
</style>
