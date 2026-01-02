/**
 * 用户设置状态管理
 * 文档参考：FRONTEND_CONFIG.md 用户设置模块
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as settingsApi from '@/api/settings'

export const useSettingsStore = defineStore('settings', () => {
  // ========== 状态 ==========
  const settings = ref({
    darkMode: false,
    pomodoroDuration: 25,
    shortBreak: 5,
    longBreak: 15,
    whiteNoise: 'none',
    semesterStart: null
  })
  const loading = ref(false)
  const initialized = ref(false)

  // ========== 计算属性 ==========
  
  // 番茄钟时长（秒）
  const pomodoroDurationSeconds = computed(() => settings.value.pomodoroDuration * 60)
  
  // 短休息时长（秒）
  const shortBreakSeconds = computed(() => settings.value.shortBreak * 60)
  
  // 长休息时长（秒）
  const longBreakSeconds = computed(() => settings.value.longBreak * 60)

  // 白噪音配置（移除茶室环境，添加本地音频）
  const whiteNoiseOptions = [
    { value: 'none', label: '无', file: null },
    { value: 'rain', label: '雨打芭蕉', file: 'rain.mp3' },
    { value: 'guqin', label: '古琴轻音', file: 'guqin.mp3' },
    { value: 'bamboo', label: '竹林风声', file: 'bamboo.mp3' },
    { value: 'temple', label: '寺庙钟声', file: 'temple.mp3' },
    { value: 'local', label: '本地音频', file: null }
  ]

  // 当前白噪音配置
  const currentWhiteNoise = computed(() => 
    whiteNoiseOptions.find(opt => opt.value === settings.value.whiteNoise) || whiteNoiseOptions[0]
  )

  // ========== 方法 ==========

  /**
   * 获取用户设置
   */
  async function fetchSettings() {
    loading.value = true
    try {
      const data = await settingsApi.getSettings()
      settings.value = {
        darkMode: data.darkMode ?? false,
        pomodoroDuration: data.pomodoroDuration ?? 25,
        shortBreak: data.shortBreak ?? 5,
        longBreak: data.longBreak ?? 15,
        whiteNoise: data.whiteNoise ?? 'none',
        semesterStart: data.semesterStart ?? null
      }
      initialized.value = true
      
      // 应用暗黑模式
      applyDarkMode(settings.value.darkMode)
      
      return settings.value
    } finally {
      loading.value = false
    }
  }

  /**
   * 更新用户设置
   * @param {Object} data - 要更新的设置（支持部分更新）
   */
  async function updateSettings(data) {
    loading.value = true
    try {
      const updated = await settingsApi.updateSettings(data)
      settings.value = {
        darkMode: updated.darkMode ?? settings.value.darkMode,
        pomodoroDuration: updated.pomodoroDuration ?? settings.value.pomodoroDuration,
        shortBreak: updated.shortBreak ?? settings.value.shortBreak,
        longBreak: updated.longBreak ?? settings.value.longBreak,
        whiteNoise: updated.whiteNoise ?? settings.value.whiteNoise,
        semesterStart: updated.semesterStart ?? settings.value.semesterStart
      }
      
      // 如果更新了暗黑模式，立即应用
      if (data.darkMode !== undefined) {
        applyDarkMode(data.darkMode)
      }
      
      return settings.value
    } finally {
      loading.value = false
    }
  }

  /**
   * 切换暗黑模式
   */
  async function toggleDarkMode() {
    const newValue = !settings.value.darkMode
    await updateSettings({ darkMode: newValue })
  }

  /**
   * 应用暗黑模式到 DOM
   */
  function applyDarkMode(isDark) {
    if (isDark) {
      document.documentElement.setAttribute('data-theme', 'dark')
    } else {
      document.documentElement.removeAttribute('data-theme')
    }
  }

  /**
   * 计算当前周次（基于学期开始日期）
   */
  function getCurrentWeek() {
    if (!settings.value.semesterStart) return 1
    
    const start = new Date(settings.value.semesterStart)
    const now = new Date()
    const diffTime = now.getTime() - start.getTime()
    const diffDays = Math.floor(diffTime / (1000 * 60 * 60 * 24))
    const week = Math.floor(diffDays / 7) + 1
    
    return Math.max(1, Math.min(week, 20)) // 限制在1-20周
  }

  return {
    // 状态
    settings,
    loading,
    initialized,
    // 计算属性
    pomodoroDurationSeconds,
    shortBreakSeconds,
    longBreakSeconds,
    whiteNoiseOptions,
    currentWhiteNoise,
    // 方法
    fetchSettings,
    updateSettings,
    toggleDarkMode,
    applyDarkMode,
    getCurrentWeek
  }
})
