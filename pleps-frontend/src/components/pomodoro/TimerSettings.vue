<!--
  番茄钟时长设置组件
  文档要求：
  - 专注时长：25分钟（默认）/ 自定义
  - 短休息：5分钟
  - 长休息：15分钟（每4个番茄后）
  - 预设快捷选项：15/25/45/60分钟
  - 音效配置
-->
<script setup>
import { ref, watch } from 'vue'
import { usePomodoroStore } from '@/stores/pomodoro'

const pomodoroStore = usePomodoroStore()

// 预设时长选项（文档定义：15/25/45/60分钟）
const durationPresets = [
  { label: '15分钟', value: 15 },
  { label: '25分钟', value: 25 },
  { label: '45分钟', value: 45 },
  { label: '60分钟', value: 60 },
]

// 当前选中的时长（分钟）
const selectedDuration = ref(pomodoroStore.settings.focusDuration / 60)

// 音效设置
const soundEnabled = ref(pomodoroStore.settings.soundEnabled)
const startSoundEnabled = ref(pomodoroStore.settings.startSoundEnabled !== false)
const completeSoundEnabled = ref(pomodoroStore.settings.completeSoundEnabled !== false)

// 监听设置变化
watch(() => pomodoroStore.settings.focusDuration, (val) => {
  selectedDuration.value = val / 60
})

// 选择预设时长
const handleSelectDuration = (minutes) => {
  selectedDuration.value = minutes
  pomodoroStore.updateSettings({
    focusDuration: minutes * 60
  })
}

// 自定义时长变化
const handleDurationChange = (minutes) => {
  if (minutes >= 1 && minutes <= 120) {
    pomodoroStore.updateSettings({
      focusDuration: minutes * 60
    })
  }
}

// 音效开关
const handleSoundChange = (val) => {
  soundEnabled.value = val
  pomodoroStore.updateSettings({ soundEnabled: val })
}

const handleStartSoundChange = (val) => {
  startSoundEnabled.value = val
  pomodoroStore.updateSettings({ startSoundEnabled: val })
}

const handleCompleteSoundChange = (val) => {
  completeSoundEnabled.value = val
  pomodoroStore.updateSettings({ completeSoundEnabled: val })
}
</script>

<template>
  <div class="timer-settings">
    <div class="settings-label">专注时长</div>
    
    <!-- 预设快捷选项 -->
    <div class="duration-presets">
      <el-button
        v-for="preset in durationPresets"
        :key="preset.value"
        :type="selectedDuration === preset.value ? 'primary' : 'default'"
        size="small"
        round
        :disabled="!pomodoroStore.isIdle"
        @click="handleSelectDuration(preset.value)"
      >
        {{ preset.label }}
      </el-button>
    </div>
    
    <!-- 自定义时长 -->
    <div class="custom-duration">
      <span class="label">自定义：</span>
      <el-input-number
        v-model="selectedDuration"
        :min="1"
        :max="120"
        :step="5"
        size="small"
        :disabled="!pomodoroStore.isIdle"
        @change="handleDurationChange"
      />
      <span class="unit">分钟</span>
    </div>
    
    <!-- 音效设置 -->
    <div class="sound-settings">
      <div class="settings-label">音效</div>
      <div class="sound-options">
        <el-switch
          v-model="soundEnabled"
          size="small"
          @change="handleSoundChange"
        />
        <template v-if="soundEnabled">
          <el-checkbox 
            v-model="startSoundEnabled" 
            size="small"
            @change="handleStartSoundChange"
          >
            开始提示
          </el-checkbox>
          <el-checkbox 
            v-model="completeSoundEnabled" 
            size="small"
            @change="handleCompleteSoundChange"
          >
            完成钟声
          </el-checkbox>
        </template>
      </div>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.timer-settings {
  padding: 16px;
  background: var(--paper-cream);
  border-radius: $border-radius;
  
  .settings-label {
    font-weight: 500;
    color: var(--ink-black);
    margin-bottom: 12px;
  }
  
  .duration-presets {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
    margin-bottom: 12px;
  }
  
  .custom-duration {
    display: flex;
    align-items: center;
    gap: 8px;
    
    .label {
      font-size: $font-size-small;
      color: var(--ink-light);
    }
    
    .unit {
      font-size: $font-size-small;
      color: var(--ink-light);
    }
    
    .el-input-number {
      width: 100px;
    }
  }
  
  .sound-settings {
    margin-top: 16px;
    padding-top: 12px;
    border-top: 1px solid var(--border-color);
    
    .sound-options {
      display: flex;
      align-items: center;
      gap: 12px;
      flex-wrap: wrap;
    }
  }
}
</style>
