/**
 * 统计数据状态管理
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as statisticsApi from '@/api/statistics'

export const useStatisticsStore = defineStore('statistics', () => {
  // 状态
  const heatmapData = ref([])
  const dailyStats = ref(null)
  const weeklyStats = ref(null)
  const monthlyStats = ref(null)
  const overview = ref(null)
  const loading = ref(false)
  const currentYear = ref(new Date().getFullYear())

  // 计算属性 - 格式化累计专注时长
  const formattedTotalFocus = computed(() => {
    if (!overview.value) return '0分钟'
    const minutes = overview.value.totalFocusMinutes || 0
    if (minutes < 60) return `${minutes}分钟`
    const hours = Math.floor(minutes / 60)
    const mins = minutes % 60
    return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`
  })

  // 获取热力图数据
  async function fetchHeatmap(year) {
    loading.value = true
    try {
      const targetYear = year || currentYear.value
      heatmapData.value = await statisticsApi.getHeatmap(targetYear)
      return heatmapData.value
    } catch (error) {
      console.error('获取热力图数据失败:', error)
      heatmapData.value = []
    } finally {
      loading.value = false
    }
  }

  // 获取每日统计
  async function fetchDailyStats(date) {
    loading.value = true
    try {
      dailyStats.value = await statisticsApi.getDailyStats(date)
      return dailyStats.value
    } catch (error) {
      console.error('获取每日统计失败:', error)
      dailyStats.value = null
    } finally {
      loading.value = false
    }
  }


  // 获取周统计
  async function fetchWeeklyStats(year, week) {
    loading.value = true
    try {
      weeklyStats.value = await statisticsApi.getWeeklyStats(year, week)
      return weeklyStats.value
    } catch (error) {
      console.error('获取周统计失败:', error)
      weeklyStats.value = null
    } finally {
      loading.value = false
    }
  }

  // 获取月统计
  async function fetchMonthlyStats(year, month) {
    loading.value = true
    try {
      monthlyStats.value = await statisticsApi.getMonthlyStats(year, month)
      return monthlyStats.value
    } catch (error) {
      console.error('获取月统计失败:', error)
      monthlyStats.value = null
    } finally {
      loading.value = false
    }
  }

  // 获取总览数据
  async function fetchOverview() {
    loading.value = true
    try {
      overview.value = await statisticsApi.getOverview()
      return overview.value
    } catch (error) {
      console.error('获取总览数据失败:', error)
      overview.value = null
    } finally {
      loading.value = false
    }
  }

  // 设置当前年份
  function setCurrentYear(year) {
    currentYear.value = year
  }

  // 初始化 - 加载所有数据
  async function init() {
    await Promise.all([
      fetchOverview(),
      fetchHeatmap()
    ])
  }

  return {
    // 状态
    heatmapData,
    dailyStats,
    weeklyStats,
    monthlyStats,
    overview,
    loading,
    currentYear,
    // 计算属性
    formattedTotalFocus,
    // 方法
    fetchHeatmap,
    fetchDailyStats,
    fetchWeeklyStats,
    fetchMonthlyStats,
    fetchOverview,
    setCurrentYear,
    init
  }
})
