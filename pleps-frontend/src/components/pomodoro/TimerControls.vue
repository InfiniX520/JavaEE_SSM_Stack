<!--
  番茄钟控制按钮组件
  文档要求：
  - 开始按钮（空闲状态）
  - 暂停/继续按钮（专注中状态）
  - 结束按钮（可选中断原因）
  - 跳过休息按钮（休息状态）
-->
<script setup>
import { ref } from 'vue'
import { usePomodoroStore } from '@/stores/pomodoro'
import { ElMessage } from 'element-plus'

const pomodoroStore = usePomodoroStore()

// 中断原因选项（文档定义）
const interruptReasons = [
  { value: 'REST', label: '需要休息' },
  { value: 'URGENT', label: '紧急事务' },
  { value: 'DISTRACTED', label: '分心了' },
  { value: 'PHONE', label: '接电话' },
  { value: 'OTHER', label: '其他原因' },
]

// 中断原因弹窗
const showReasonDialog = ref(false)
const selectedReason = ref('')

// 开始专注
const handleStart = () => {
  pomodoroStore.startFocus()
  ElMessage.success('开始专注，加油！')
}

// 暂停
const handlePause = () => {
  pomodoroStore.pause()
}

// 继续
const handleResume = () => {
  pomodoroStore.resume()
}

// 点击结束按钮
const handleStopClick = () => {
  showReasonDialog.value = true
  selectedReason.value = ''
}

// 确认结束
const confirmStop = () => {
  pomodoroStore.stop(selectedReason.value || null)
  showReasonDialog.value = false
  ElMessage.info('专注已结束')
}

// 取消结束
const cancelStop = () => {
  showReasonDialog.value = false
}

// 跳过休息
const handleSkipBreak = () => {
  pomodoroStore.skipBreak()
}
</script>

<template>
  <div class="timer-controls">
    <!-- 空闲状态：显示开始按钮 -->
    <template v-if="pomodoroStore.isIdle">
      <el-button 
        type="primary" 
        size="large" 
        round
        class="btn-start"
        @click="handleStart"
      >
        <el-icon><VideoPlay /></el-icon>
        开始专注
      </el-button>
    </template>
    
    <!-- 专注中状态：显示暂停和结束按钮 -->
    <template v-else-if="pomodoroStore.status === 'focusing'">
      <el-button 
        type="warning" 
        size="large" 
        round
        @click="handlePause"
      >
        <el-icon><VideoPause /></el-icon>
        暂停
      </el-button>
      <el-button 
        type="danger" 
        size="large" 
        round
        plain
        @click="handleStopClick"
      >
        <el-icon><CircleClose /></el-icon>
        结束
      </el-button>
    </template>
    
    <!-- 暂停状态：显示继续和结束按钮 -->
    <template v-else-if="pomodoroStore.isPaused">
      <el-button 
        type="primary" 
        size="large" 
        round
        @click="handleResume"
      >
        <el-icon><VideoPlay /></el-icon>
        继续
      </el-button>
      <el-button 
        type="danger" 
        size="large" 
        round
        plain
        @click="handleStopClick"
      >
        <el-icon><CircleClose /></el-icon>
        结束
      </el-button>
    </template>
    
    <!-- 休息状态：显示跳过按钮 -->
    <template v-else-if="pomodoroStore.status === 'resting'">
      <el-button 
        type="success" 
        size="large" 
        round
        plain
        @click="handleSkipBreak"
      >
        <el-icon><Right /></el-icon>
        跳过休息
      </el-button>
    </template>
  </div>
  
  <!-- 中断原因选择弹窗 -->
  <el-dialog
    v-model="showReasonDialog"
    title="结束专注"
    width="360px"
    :close-on-click-modal="false"
  >
    <div class="reason-dialog">
      <p class="reason-tip">选择中断原因（可选）：</p>
      <el-radio-group v-model="selectedReason" class="reason-group">
        <el-radio 
          v-for="reason in interruptReasons" 
          :key="reason.value"
          :value="reason.value"
          border
        >
          {{ reason.label }}
        </el-radio>
      </el-radio-group>
    </div>
    <template #footer>
      <el-button @click="cancelStop">取消</el-button>
      <el-button type="primary" @click="confirmStop">确定结束</el-button>
    </template>
  </el-dialog>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.timer-controls {
  display: flex;
  justify-content: center;
  gap: 16px;
  padding: 20px;
  
  .el-button {
    min-width: 120px;
    font-size: 16px;
    
    .el-icon {
      margin-right: 6px;
    }
  }
  
  .btn-start {
    min-width: 160px;
    height: 48px;
    font-size: 18px;
  }
}

.reason-dialog {
  .reason-tip {
    margin-bottom: 16px;
    color: var(--ink-gray);
  }
  
  .reason-group {
    display: flex;
    flex-direction: column;
    gap: 10px;
    
    .el-radio {
      margin-right: 0;
      width: 100%;
    }
  }
}
</style>
