<!--
  白噪音播放器组件
  功能：
  - 音频选择列表
  - 音量控制
  - 循环播放
  - 计时结束自动停止
  - 支持本地音频文件
  
  音频列表：
  - 雨打芭蕉 rain.mp3
  - 古琴轻音 guqin.mp3
  - 竹林风声 bamboo.mp3
  - 本地音频（用户自选）
-->
<script setup>
import { ref, watch, onMounted, onUnmounted, markRaw } from 'vue'
import { usePomodoroStore } from '@/stores/pomodoro'
import { Close, Drizzling, Headset, Ship, FolderOpened } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { saveAudioFile, loadAudioFile, hasStoredAudio, getStoredFilename } from '@/utils/audioStorage'

const pomodoroStore = usePomodoroStore()

// 白噪音选项（使用Element Plus图标）
const noiseOptions = [
  { id: 'none', name: '无', icon: markRaw(Close) },
  { id: 'rain', name: '雨打芭蕉', icon: markRaw(Drizzling) },
  { id: 'guqin', name: '古琴轻音', icon: markRaw(Headset) },
  { id: 'bamboo', name: '竹林风声', icon: markRaw(Ship) },
  { id: 'local', name: '本地音频', icon: markRaw(FolderOpened) },
]

// 当前选中
const selectedNoise = ref('none')
const volume = ref(50)
const isPlaying = ref(false)

// 本地音频相关
const localAudioUrl = ref(null)
const localAudioName = ref('')
const fileInputRef = ref(null)

// 音频元素
let audioElement = null

// 组件挂载时加载已存储的本地音频
onMounted(async () => {
  if (hasStoredAudio()) {
    try {
      const audioData = await loadAudioFile()
      if (audioData) {
        localAudioUrl.value = audioData.url
        // 截断显示文件名
        localAudioName.value = audioData.name.length > 8 
          ? audioData.name.substring(0, 8) + '...' 
          : audioData.name
      }
    } catch (e) {
      console.error('加载本地音频失败:', e)
    }
  }
})

// 选择白噪音
const handleSelectNoise = (noiseId) => {
  // 如果选择本地音频，触发文件选择
  if (noiseId === 'local') {
    if (localAudioUrl.value) {
      // 已有本地音频，直接使用
      selectedNoise.value = noiseId
      if (pomodoroStore.isRunning) {
        playAudio(noiseId)
      }
    } else {
      // 没有本地音频，触发选择
      fileInputRef.value?.click()
    }
    return
  }
  
  selectedNoise.value = noiseId
  
  if (noiseId === 'none') {
    stopAudio()
  } else if (pomodoroStore.isRunning) {
    playAudio(noiseId)
  }
}

// 处理本地文件选择
const handleFileSelect = async (event) => {
  const file = event.target.files?.[0]
  if (!file) return
  
  // 验证文件类型
  if (!file.type.startsWith('audio/')) {
    ElMessage.warning('请选择音频文件')
    return
  }
  
  // 验证文件大小（限制50MB）
  if (file.size > 50 * 1024 * 1024) {
    ElMessage.warning('音频文件不能超过50MB')
    return
  }
  
  // 释放之前的URL
  if (localAudioUrl.value) {
    URL.revokeObjectURL(localAudioUrl.value)
  }
  
  // 保存到 IndexedDB（持久化）
  try {
    await saveAudioFile(file)
    ElMessage.success('已导入: ' + file.name)
  } catch (e) {
    console.error('保存音频失败:', e)
    ElMessage.warning('音频保存失败，仅本次有效')
  }
  
  // 创建本地URL
  localAudioUrl.value = URL.createObjectURL(file)
  localAudioName.value = file.name.length > 8 ? file.name.substring(0, 8) + '...' : file.name
  selectedNoise.value = 'local'
  
  // 如果正在专注，立即播放
  if (pomodoroStore.isRunning) {
    playAudio('local')
  }
  
  // 清空input以便重复选择同一文件
  event.target.value = ''
}

// 重新选择本地音频
const handleReselect = () => {
  fileInputRef.value?.click()
}

// 播放音频
const playAudio = (noiseId) => {
  stopAudio()
  
  let audioPath
  if (noiseId === 'local') {
    if (!localAudioUrl.value) {
      ElMessage.warning('请先选择本地音频文件')
      return
    }
    audioPath = localAudioUrl.value
  } else {
    audioPath = `/audio/${noiseId}.mp3`
  }
  
  try {
    audioElement = new Audio(audioPath)
    audioElement.loop = true
    audioElement.volume = volume.value / 100
    audioElement.play().catch(e => {
      console.log('音频播放需要用户交互:', e.message)
    })
    isPlaying.value = true
  } catch (e) {
    console.error('创建音频失败:', e)
  }
}

// 停止音频
const stopAudio = () => {
  if (audioElement) {
    audioElement.pause()
    audioElement.currentTime = 0
    audioElement = null
  }
  isPlaying.value = false
}

// 调整音量
const handleVolumeChange = (val) => {
  volume.value = val
  if (audioElement) {
    audioElement.volume = val / 100
  }
}

// 监听计时器状态（文档要求：计时结束自动停止）
watch(() => pomodoroStore.status, (newStatus, oldStatus) => {
  if (selectedNoise.value === 'none') return
  
  // 开始专注时播放
  if (newStatus === 'focusing' && oldStatus === 'idle') {
    playAudio(selectedNoise.value)
  }
  // 暂停时暂停音频
  else if (newStatus === 'paused') {
    if (audioElement) audioElement.pause()
  }
  // 继续时恢复音频
  else if (newStatus === 'focusing' && oldStatus === 'paused') {
    if (audioElement) audioElement.play()
  }
  // 结束时停止（文档要求）
  else if (newStatus === 'idle') {
    stopAudio()
  }
})

// 组件卸载时停止音频并释放资源
onUnmounted(() => {
  stopAudio()
  // 释放本地音频URL
  if (localAudioUrl.value) {
    URL.revokeObjectURL(localAudioUrl.value)
  }
})
</script>

<template>
  <div class="white-noise">
    <!-- 隐藏的文件选择器 -->
    <input
      ref="fileInputRef"
      type="file"
      accept="audio/*"
      style="display: none;"
      @change="handleFileSelect"
    />
    
    <div class="noise-header">
      <span class="title">白噪音</span>
      <el-slider
        v-model="volume"
        :min="0"
        :max="100"
        :show-tooltip="false"
        class="volume-slider"
        @change="handleVolumeChange"
      />
      <el-icon class="volume-icon"><Headset /></el-icon>
    </div>
    
    <div class="noise-options">
      <div
        v-for="noise in noiseOptions"
        :key="noise.id"
        class="noise-item"
        :class="{ 
          active: selectedNoise === noise.id,
          'has-file': noise.id === 'local' && localAudioUrl
        }"
        @click="handleSelectNoise(noise.id)"
      >
        <el-icon class="noise-icon"><component :is="noise.icon" /></el-icon>
        <span class="noise-name">
          {{ noise.id === 'local' && localAudioName ? localAudioName : noise.name }}
        </span>
      </div>
    </div>
    
    <!-- 本地音频提示 -->
    <div v-if="selectedNoise === 'local' && localAudioUrl" class="local-audio-info">
      <span class="file-name">{{ localAudioName }}</span>
      <el-button type="primary" link size="small" @click="handleReselect">
        重新选择
      </el-button>
    </div>
    
    <div v-if="selectedNoise !== 'none'" class="noise-tip">
      <el-icon><InfoFilled /></el-icon>
      <span>开始专注后自动播放</span>
    </div>
  </div>
</template>

<style lang="scss" scoped>
@import '@/styles/variables.scss';

.white-noise {
  padding: 16px;
  background: $paper-cream;
  border-radius: $border-radius;
  
  .noise-header {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 12px;
    
    .title {
      font-weight: 500;
      color: $ink-black;
    }
    
    .volume-slider {
      flex: 1;
      max-width: 120px;
    }
    
    .volume-icon {
      color: $ink-light;
    }
  }
  
  .noise-options {
    display: flex;
    gap: 8px;
    flex-wrap: wrap;
  }
  
  .noise-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    padding: 10px 14px;
    background: $paper-white;
    border: 1px solid $border-color;
    border-radius: $border-radius-small;
    cursor: pointer;
    transition: all 0.2s;
    
    &:hover {
      border-color: $indigo;
    }
    
    &.active {
      background: rgba($indigo, 0.1);
      border-color: $indigo;
      
      .noise-name {
        color: $indigo;
      }
    }
    
    &.has-file {
      border-color: $jade-green;
      
      .noise-name {
        color: $jade-green;
      }
    }
    
    .noise-icon {
      font-size: 22px;
      color: $ink-gray;
    }
    
    .noise-name {
      font-size: 12px;
      color: $ink-gray;
    }
  }
  
  .local-audio-info {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-top: 12px;
    padding: 8px 12px;
    background: rgba($indigo, 0.08);
    border-radius: $border-radius-small;
    
    .file-name {
      font-size: $font-size-small;
      color: $indigo;
      font-weight: 500;
    }
  }
  
  .noise-tip {
    display: flex;
    align-items: center;
    gap: 4px;
    margin-top: 12px;
    font-size: $font-size-small;
    color: $ink-light;
  }
}
</style>
