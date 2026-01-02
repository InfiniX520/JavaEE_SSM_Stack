/**
 * 番茄钟状态管理
 * 文档参考：FRONTEND_DEVELOPMENT.md 第六阶段
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as pomodoroApi from '@/api/pomodoro'

// 本地存储键名（文档定义）
const STORAGE_KEYS = {
  TIMER_STATE: 'pomodoro_timer_state',
  SETTINGS: 'pomodoro_settings',
  TODAY_RECORDS: 'pomodoro_today_records'
}

// 默认设置
const DEFAULT_SETTINGS = {
  focusDuration: 25 * 60,      // 25分钟（秒）
  shortBreakDuration: 5 * 60,  // 5分钟
  longBreakDuration: 15 * 60,  // 15分钟
  longBreakInterval: 4,        // 每4个番茄后长休息
  autoStartBreak: true,        // 自动开始休息
  soundEnabled: true,          // 音效总开关
  startSoundEnabled: true,     // 开始提示音
  completeSoundEnabled: true,  // 完成钟声
}

// 播放音效
const playSound = (soundName) => {
  try {
    const audio = new Audio(`/audio/${soundName}.mp3`)
    audio.volume = 0.5
    audio.play().catch(e => {
      console.log('音效播放需要用户交互:', e.message)
    })
  } catch (e) {
    console.error('播放音效失败:', e)
  }
}

export const usePomodoroStore = defineStore('pomodoro', () => {
  // ========== 状态（文档定义） ==========
  // status: 'idle' | 'focusing' | 'paused' | 'resting'
  const status = ref('idle')
  const startTime = ref(null)
  const duration = ref(DEFAULT_SETTINGS.focusDuration)
  const remaining = ref(DEFAULT_SETTINGS.focusDuration)
  const pomodoroCount = ref(0)
  const currentTaskId = ref(null)
  
  // 设置
  const settings = ref({ ...DEFAULT_SETTINGS })
  
  // 今日记录
  const todayRecords = ref([])
  
  // 当前番茄钟后端ID（用于暂停/继续/结束）
  const currentPomodoroId = ref(null)
  
  // 计时器ID
  let timerInterval = null

  // ========== 计算属性 ==========
  const isRunning = computed(() => 
    status.value === 'focusing' || status.value === 'resting'
  )
  const isPaused = computed(() => status.value === 'paused')
  const isIdle = computed(() => status.value === 'idle')
  
  // 格式化剩余时间 MM:SS
  const formattedTime = computed(() => {
    const mins = Math.floor(remaining.value / 60)
    const secs = remaining.value % 60
    return `${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}`
  })
  
  // 进度百分比 (0-100)
  const progress = computed(() => {
    if (duration.value === 0) return 0
    return ((duration.value - remaining.value) / duration.value) * 100
  })
  
  // 今日专注总时长（分钟）
  const todayFocusMinutes = computed(() => {
    return todayRecords.value
      .filter(r => r.status === 'COMPLETED')
      .reduce((sum, r) => sum + Math.floor(r.actualDuration / 60), 0)
  })
  
  // 今日完成番茄数
  const todayCompletedCount = computed(() => {
    return todayRecords.value.filter(r => r.status === 'COMPLETED').length
  })

  // ========== 方法 ==========
  
  // 初始化（从localStorage恢复 + 从后端加载今日记录）
  async function init() {
    loadSettings()
    loadTodayRecords()
    loadTimerState()
    
    // 从后端加载今日记录
    await fetchTodayRecords()
  }
  
  // 从后端获取今日记录
  async function fetchTodayRecords() {
    try {
      const records = await pomodoroApi.getTodayRecords()
      if (records && records.length > 0) {
        // 后端返回的 duration 和 actualDuration 已经是秒
        todayRecords.value = records.map(r => ({
          id: r.id,
          status: r.status,
          duration: r.duration, // 后端已经是秒
          actualDuration: r.actualDuration, // 后端已经是秒
          interruptReason: r.interruptReason,
          taskId: r.taskId,
          startTime: new Date(r.startTime).getTime(),
          endTime: r.endTime ? new Date(r.endTime).getTime() : null,
          createdAt: r.createdAt
        }))
        saveTodayRecords()
      }
    } catch (e) {
      console.error('获取今日番茄钟记录失败:', e)
    }
  }
  
  // 开始专注
  async function startFocus(taskId = null) {
    status.value = 'focusing'
    duration.value = settings.value.focusDuration
    remaining.value = settings.value.focusDuration
    startTime.value = Date.now()
    currentTaskId.value = taskId
    
    // 播放开始提示音
    if (settings.value.soundEnabled && settings.value.startSoundEnabled) {
      playSound('start')
    }
    
    // 调用后端API开始番茄钟
    try {
      const result = await pomodoroApi.startPomodoro({
        taskId: taskId,
        duration: settings.value.focusDuration // 秒
      })
      currentPomodoroId.value = result.id
    } catch (e) {
      console.error('后端开始番茄钟失败:', e)
      // 即使后端失败，前端仍然继续计时
    }
    
    startTimer()
    saveTimerState()
  }
  
  // 开始休息
  function startBreak() {
    const isLongBreak = (pomodoroCount.value % settings.value.longBreakInterval) === 0
    const breakDuration = isLongBreak 
      ? settings.value.longBreakDuration 
      : settings.value.shortBreakDuration
    
    status.value = 'resting'
    duration.value = breakDuration
    remaining.value = breakDuration
    startTime.value = Date.now()
    
    startTimer()
    saveTimerState()
  }
  
  // 暂停
  async function pause() {
    if (status.value === 'focusing') {
      status.value = 'paused'
      stopTimer()
      
      // 调用后端API暂停
      if (currentPomodoroId.value) {
        try {
          await pomodoroApi.pausePomodoro(currentPomodoroId.value)
        } catch (e) {
          console.error('后端暂停失败:', e)
        }
      }
      
      saveTimerState()
    }
  }
  
  // 继续
  async function resume() {
    if (status.value === 'paused') {
      status.value = 'focusing'
      
      // 调用后端API继续
      if (currentPomodoroId.value) {
        try {
          await pomodoroApi.resumePomodoro(currentPomodoroId.value)
        } catch (e) {
          console.error('后端继续失败:', e)
        }
      }
      
      startTimer()
      saveTimerState()
    }
  }
  
  // 结束（中断）
  async function stop(reason = null) {
    const actualDuration = duration.value - remaining.value
    
    // 记录中断
    if (status.value === 'focusing' || status.value === 'paused') {
      // 调用后端API结束（中断）
      if (currentPomodoroId.value) {
        try {
          await pomodoroApi.stopPomodoro(currentPomodoroId.value, {
            status: 'INTERRUPTED',
            interruptReason: reason
          })
        } catch (e) {
          console.error('后端结束失败:', e)
        }
      }
      
      addRecord({
        status: 'INTERRUPTED',
        duration: duration.value,
        actualDuration,
        interruptReason: reason,
        taskId: currentTaskId.value
      })
    }
    
    reset()
  }
  
  // 完成（时间到）
  async function complete() {
    if (status.value === 'focusing') {
      // 播放完成钟声
      if (settings.value.soundEnabled && settings.value.completeSoundEnabled) {
        playSound('bell')
      }
      
      // 调用后端API结束（完成）
      if (currentPomodoroId.value) {
        try {
          await pomodoroApi.stopPomodoro(currentPomodoroId.value, {
            status: 'COMPLETED'
          })
        } catch (e) {
          console.error('后端完成失败:', e)
        }
      }
      
      // 记录完成
      addRecord({
        status: 'COMPLETED',
        duration: duration.value,
        actualDuration: duration.value,
        taskId: currentTaskId.value
      })
      
      pomodoroCount.value++
      
      // 自动开始休息
      if (settings.value.autoStartBreak) {
        startBreak()
      } else {
        reset()
      }
    } else if (status.value === 'resting') {
      // 休息结束，播放提示音
      if (settings.value.soundEnabled && settings.value.completeSoundEnabled) {
        playSound('bell')
      }
      reset()
    }
  }
  
  // 跳过休息
  function skipBreak() {
    if (status.value === 'resting') {
      reset()
    }
  }
  
  // 重置
  function reset() {
    stopTimer()
    status.value = 'idle'
    duration.value = settings.value.focusDuration
    remaining.value = settings.value.focusDuration
    startTime.value = null
    currentTaskId.value = null
    currentPomodoroId.value = null
    saveTimerState()
  }
  
  // 启动计时器
  function startTimer() {
    stopTimer()
    timerInterval = setInterval(() => {
      if (remaining.value > 0) {
        remaining.value--
        saveTimerState()
      } else {
        complete()
      }
    }, 1000)
  }
  
  // 停止计时器
  function stopTimer() {
    if (timerInterval) {
      clearInterval(timerInterval)
      timerInterval = null
    }
  }
  
  // 添加记录
  function addRecord(record) {
    const newRecord = {
      id: Date.now(),
      ...record,
      startTime: startTime.value,
      endTime: Date.now(),
      createdAt: new Date().toISOString()
    }
    todayRecords.value.unshift(newRecord)
    saveTodayRecords()
  }
  
  // 更新设置
  function updateSettings(newSettings) {
    settings.value = { ...settings.value, ...newSettings }
    saveSettings()
    
    // 如果空闲状态，更新显示时间
    if (status.value === 'idle') {
      duration.value = settings.value.focusDuration
      remaining.value = settings.value.focusDuration
    }
  }
  
  // ========== 本地存储 ==========
  
  function saveTimerState() {
    const state = {
      status: status.value,
      startTime: startTime.value,
      duration: duration.value,
      remaining: remaining.value,
      pomodoroCount: pomodoroCount.value,
      currentTaskId: currentTaskId.value
    }
    localStorage.setItem(STORAGE_KEYS.TIMER_STATE, JSON.stringify(state))
  }
  
  function loadTimerState() {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.TIMER_STATE)
      if (saved) {
        const state = JSON.parse(saved)
        if (state.startTime && isToday(state.startTime)) {
          status.value = state.status
          startTime.value = state.startTime
          duration.value = state.duration
          remaining.value = state.remaining
          pomodoroCount.value = state.pomodoroCount || 0
          currentTaskId.value = state.currentTaskId
          
          // 如果是运行状态，恢复计时
          if (status.value === 'focusing' || status.value === 'resting') {
            const elapsed = Math.floor((Date.now() - state.startTime) / 1000)
            const newRemaining = state.duration - elapsed
            if (newRemaining > 0) {
              remaining.value = newRemaining
              startTimer()
            } else {
              complete()
            }
          }
        } else {
          pomodoroCount.value = 0
        }
      }
    } catch (e) {
      console.error('Failed to load timer state:', e)
    }
  }
  
  function saveSettings() {
    localStorage.setItem(STORAGE_KEYS.SETTINGS, JSON.stringify(settings.value))
  }
  
  function loadSettings() {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.SETTINGS)
      if (saved) {
        settings.value = { ...DEFAULT_SETTINGS, ...JSON.parse(saved) }
      }
    } catch (e) {
      console.error('Failed to load settings:', e)
    }
  }
  
  function saveTodayRecords() {
    const data = {
      date: new Date().toDateString(),
      records: todayRecords.value
    }
    localStorage.setItem(STORAGE_KEYS.TODAY_RECORDS, JSON.stringify(data))
  }
  
  function loadTodayRecords() {
    try {
      const saved = localStorage.getItem(STORAGE_KEYS.TODAY_RECORDS)
      if (saved) {
        const data = JSON.parse(saved)
        if (data.date === new Date().toDateString()) {
          todayRecords.value = data.records || []
        } else {
          todayRecords.value = []
        }
      }
    } catch (e) {
      console.error('Failed to load today records:', e)
    }
  }
  
  function isToday(timestamp) {
    const date = new Date(timestamp)
    const today = new Date()
    return date.toDateString() === today.toDateString()
  }

  return {
    status,
    remaining,
    duration,
    pomodoroCount,
    settings,
    todayRecords,
    currentTaskId,
    isRunning,
    isPaused,
    isIdle,
    formattedTime,
    progress,
    todayFocusMinutes,
    todayCompletedCount,
    init,
    startFocus,
    startBreak,
    pause,
    resume,
    stop,
    skipBreak,
    reset,
    updateSettings
  }
})
