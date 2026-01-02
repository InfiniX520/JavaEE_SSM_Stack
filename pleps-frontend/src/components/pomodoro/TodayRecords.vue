<!--
  今日番茄记录组件
  文档要求：
  - 完成数量统计
  - 专注总时长
  - 记录列表（时间、时长、状态）
-->
<script setup>
import { usePomodoroStore } from '@/stores/pomodoro'

const pomodoroStore = usePomodoroStore()

// 格式化时间
const formatTime = (timestamp) => {
  if (!timestamp) return '--:--'
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', { 
    hour: '2-digit', 
    minute: '2-digit' 
  })
}

// 格式化时长
const formatDuration = (seconds) => {
  const mins = Math.floor(seconds / 60)
  return `${mins}分钟`
}

// 状态标签
const getStatusTag = (status) => {
  switch (status) {
    case 'COMPLETED':
      return { text: '完成', type: 'success' }
    case 'INTERRUPTED':
      return { text: '中断', type: 'warning' }
    default:
      return { text: '进行中', type: 'info' }
  }
}

// 中断原因映射（文档定义）
const reasonMap = {
  'REST': '需要休息',
  'URGENT': '紧急事务',
  'DISTRACTED': '分心了',
  'PHONE': '接电话',
  'OTHER': '其他原因'
}
</script>

<template>
  <div class="today-records">
    <div class="records-header">
      <span class="title">今日记录</span>
      <!-- 文档要求：完成数量统计、专注总时长 -->
      <div class="stats">
        <span class="stat-item">
          <span class="stat-value">{{ pomodoroStore.todayCompletedCount }}</span>
          <span class="stat-label">个番茄</span>
        </span>
        <span class="stat-divider">|</span>
        <span class="stat-item">
          <span class="stat-value">{{ pomodoroStore.todayFocusMinutes }}</span>
          <span class="stat-label">分钟</span>
        </span>
      </div>
    </div>
    
    <!-- 文档要求：记录列表（时间、时长、状态） -->
    <div v-if="pomodoroStore.todayRecords.length > 0" class="records-list">
      <div 
        v-for="record in pomodoroStore.todayRecords" 
        :key="record.id"
        class="record-item"
      >
        <!-- 时间 -->
        <div class="record-time">
          {{ formatTime(record.startTime) }}
        </div>
        <!-- 时长 -->
        <div class="record-info">
          <div class="record-duration">
            {{ formatDuration(record.actualDuration) }}
          </div>
          <div v-if="record.interruptReason" class="record-reason">
            {{ reasonMap[record.interruptReason] || record.interruptReason }}
          </div>
        </div>
        <!-- 状态 -->
        <el-tag 
          :type="getStatusTag(record.status).type" 
          size="small"
        >
          {{ getStatusTag(record.status).text }}
        </el-tag>
      </div>
    </div>
    
    <el-empty 
      v-else 
      description="今天还没有专注记录" 
      :image-size="60"
    />
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.today-records {
  padding: 16px;
  background: $paper-cream;
  border-radius: $border-radius;
  
  .records-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 16px;
    
    .title {
      font-weight: 500;
      color: $ink-black;
    }
    
    .stats {
      display: flex;
      align-items: center;
      gap: 8px;
      
      .stat-item {
        .stat-value {
          font-weight: 600;
          color: $indigo;
          margin-right: 2px;
        }
        
        .stat-label {
          font-size: $font-size-small;
          color: $ink-light;
        }
      }
      
      .stat-divider {
        color: $border-color;
      }
    }
  }
  
  .records-list {
    display: flex;
    flex-direction: column;
    gap: 8px;
    max-height: 300px;
    overflow-y: auto;
  }
  
  .record-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 10px 12px;
    background: $paper-white;
    border-radius: $border-radius-small;
    
    .record-time {
      font-size: $font-size-small;
      color: $ink-light;
      min-width: 50px;
    }
    
    .record-info {
      flex: 1;
      
      .record-duration {
        font-size: 14px;
        color: $ink-black;
      }
      
      .record-reason {
        font-size: $font-size-small;
        color: $ink-light;
        margin-top: 2px;
      }
    }
  }
}
</style>
