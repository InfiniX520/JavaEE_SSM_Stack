<!--
  番茄钟计时器组件
  文档要求：
  - 圆形进度环显示
  - 倒计时显示（分:秒）- 可切换显示/隐藏
  - 状态：空闲 / 专注中 / 暂停 / 休息中
  - 新中式设计风格
  - 进度条：靛蓝色（专注）/ 青玉绿色（休息）
  - 字体：使用思源宋体显示时间
-->
<script setup>
import { computed, ref } from 'vue'
import { usePomodoroStore } from '@/stores/pomodoro'

const pomodoroStore = usePomodoroStore()

// 是否显示时间数字（默认隐藏，减少焦虑）
const showTime = ref(false)

// 切换显示/隐藏时间
const toggleTimeDisplay = () => {
  showTime.value = !showTime.value
}

// 进度环样式计算
const progressStyle = computed(() => {
  const circumference = 2 * Math.PI * 140
  const offset = circumference * (1 - pomodoroStore.progress / 100)
  return {
    strokeDasharray: circumference,
    strokeDashoffset: offset
  }
})

// 状态文字
const statusText = computed(() => {
  switch (pomodoroStore.status) {
    case 'focusing': return '专注中'
    case 'paused': return '已暂停'
    case 'resting': return '休息中'
    default: return '准备开始'
  }
})

// 进度环颜色（文档要求：靛蓝色专注/青玉绿色休息）
const progressColor = computed(() => {
  if (pomodoroStore.status === 'resting') {
    return '#5d9c7c' // 青玉绿
  }
  return '#4a6fa5' // 靛蓝
})
</script>

<template>
  <div class="pomodoro-timer">
    <div class="timer-ring">
      <!-- SVG 圆形进度环 -->
      <svg class="progress-ring" viewBox="0 0 320 320">
        <!-- 外圈装饰 -->
        <circle
          class="ring-bg"
          cx="160"
          cy="160"
          r="150"
          fill="none"
          stroke-width="2"
        />
        <!-- 进度背景轨道 -->
        <circle
          class="ring-track"
          cx="160"
          cy="160"
          r="140"
          fill="none"
          stroke-width="8"
        />
        <!-- 进度条 -->
        <circle
          class="ring-progress"
          cx="160"
          cy="160"
          r="140"
          fill="none"
          stroke-width="8"
          :stroke="progressColor"
          :style="progressStyle"
          transform="rotate(-90 160 160)"
        />
      </svg>
      
      <!-- 中心内容 -->
      <div class="timer-content">
        <!-- 倒计时显示（可切换显示/隐藏） -->
        <transition name="fade">
          <div v-if="showTime" class="timer-time">
            {{ pomodoroStore.formattedTime }}
          </div>
        </transition>
        
        <!-- 状态文字 -->
        <div class="timer-status" :class="[pomodoroStore.status, { 'large': !showTime }]">
          {{ statusText }}
        </div>
        
        <!-- 今日番茄数 -->
        <div v-if="pomodoroStore.pomodoroCount > 0" class="timer-count">
          🍅 × {{ pomodoroStore.pomodoroCount }}
        </div>
      </div>
      
      <!-- 显示/隐藏时间按钮（右下角，不突兀） -->
      <div 
        class="toggle-time-btn"
        :class="{ active: showTime }"
        @click="toggleTimeDisplay"
        :title="showTime ? '隐藏时间' : '显示时间'"
      >
        <el-icon v-if="showTime"><View /></el-icon>
        <el-icon v-else><Hide /></el-icon>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.pomodoro-timer {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px;
}

.timer-ring {
  position: relative;
  width: 320px;
  height: 320px;
}

.progress-ring {
  width: 100%;
  height: 100%;
  
  .ring-bg {
    stroke: var(--border-color);
  }
  
  .ring-track {
    stroke: var(--paper-warm);
  }
  
  .ring-progress {
    stroke-linecap: round;
    transition: stroke-dashoffset 0.5s ease;
  }
}

.timer-content {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  text-align: center;
  
  // 文档要求：使用思源宋体显示时间
  .timer-time {
    font-family: $font-title; // 思源宋体
    font-size: 56px;
    font-weight: 600;
    color: var(--ink-black);
    letter-spacing: 2px;
    line-height: 1;
  }
  
  .timer-status {
    margin-top: 8px;
    font-size: 16px;
    color: var(--ink-light);
    transition: all 0.3s ease;
    
    // 隐藏时间时，状态文字放大
    &.large {
      font-size: 28px;
      font-family: $font-title;
      margin-top: 0;
    }
    
    &.focusing {
      color: var(--indigo);
    }
    
    &.resting {
      color: var(--jade-green);
    }
    
    &.paused {
      color: var(--gold);
    }
  }
  
  .timer-count {
    margin-top: 12px;
    font-size: 18px;
    color: var(--cinnabar);
  }
}

// 显示/隐藏时间按钮
.toggle-time-btn {
  position: absolute;
  right: 20px;
  bottom: 20px;
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  background: var(--paper-cream);
  border: 1px solid var(--border-color);
  color: var(--ink-light);
  cursor: pointer;
  transition: all 0.2s ease;
  opacity: 0.6;
  
  &:hover {
    opacity: 1;
    border-color: var(--indigo);
    color: var(--indigo);
  }
  
  &.active {
    opacity: 0.8;
    background: rgba(74, 111, 165, 0.1);
    color: var(--indigo);
  }
  
  .el-icon {
    font-size: 16px;
  }
}

// 淡入淡出动画
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
