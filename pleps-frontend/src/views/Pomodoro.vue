<!--
  番茄钟页面
  文档参考：FRONTEND_DEVELOPMENT.md 第六阶段
  
  布局结构：
  - 左侧：计时器 + 控制按钮
  - 右侧：时长设置 + 白噪音 + 今日记录
-->
<script setup>
import { onMounted } from 'vue'
import { usePomodoroStore } from '@/stores/pomodoro'

// 导入番茄钟组件
import PomodoroTimer from '@/components/pomodoro/PomodoroTimer.vue'
import TimerControls from '@/components/pomodoro/TimerControls.vue'
import TimerSettings from '@/components/pomodoro/TimerSettings.vue'
import WhiteNoise from '@/components/pomodoro/WhiteNoise.vue'
import TodayRecords from '@/components/pomodoro/TodayRecords.vue'

const pomodoroStore = usePomodoroStore()

// 初始化（从localStorage恢复状态）
onMounted(() => {
  pomodoroStore.init()
})
</script>

<template>
  <div class="page-container pomodoro-page">
    <div class="page-header">
      <h1>番茄钟</h1>
      <p class="subtitle">专注学习，提升效率</p>
    </div>
    
    <div class="pomodoro-content">
      <!-- 左侧：计时器区域 -->
      <div class="timer-section">
        <el-card class="timer-card" shadow="never">
          <!-- 计时器 -->
          <PomodoroTimer />
          <!-- 控制按钮 -->
          <TimerControls />
        </el-card>
      </div>
      
      <!-- 右侧：设置与记录 -->
      <div class="side-section">
        <!-- 时长设置 -->
        <TimerSettings />
        
        <!-- 白噪音 -->
        <WhiteNoise />
        
        <!-- 今日记录 -->
        <TodayRecords />
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.pomodoro-page {
  .pomodoro-content {
    display: grid;
    grid-template-columns: 1fr 360px;
    gap: 24px;
    
    @media (max-width: 900px) {
      grid-template-columns: 1fr;
    }
  }
  
  .timer-section {
    .timer-card {
      background: var(--paper-cream);
      border: 1px solid var(--border-color);
      
      :deep(.el-card__body) {
        padding: 32px 24px;
      }
    }
  }
  
  .side-section {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }
}
</style>
