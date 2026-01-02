/**
 * 复盘状态管理
 * 文档参考：FRONTEND_DEVELOPMENT.md 第七阶段
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as reviewApi from '@/api/review'

export const useReviewStore = defineStore('review', () => {
  // ========== 状态 ==========
  const reviews = ref([])           // 复盘列表
  const currentReview = ref(null)   // 当前查看/编辑的复盘
  const calendarData = ref([])      // 日历数据
  const loading = ref(false)        // 加载状态
  const selectedDate = ref('')      // 当前选中的日期

  // ========== 计算属性 ==========
  
  // 日历数据Map，方便快速查找
  const calendarMap = computed(() => {
    const map = {}
    calendarData.value.forEach(item => {
      map[item.date] = item
    })
    return map
  })

  // 当前选中日期是否有复盘
  const hasReviewOnSelectedDate = computed(() => {
    if (!selectedDate.value) return false
    return !!calendarMap.value[selectedDate.value]?.hasMood
  })

  // ========== 方法 ==========

  /**
   * 获取复盘列表（分页）
   * @param {Object} params - 分页参数
   */
  async function fetchReviews(params = { page: 0, size: 20 }) {
    loading.value = true
    try {
      const data = await reviewApi.getReviews(params)
      reviews.value = data.content || data
      return data
    } finally {
      loading.value = false
    }
  }

  /**
   * 按日期获取复盘
   * @param {string} date - 日期 yyyy-MM-dd
   */
  async function fetchByDate(date) {
    loading.value = true
    try {
      currentReview.value = await reviewApi.getReviewByDate(date)
      selectedDate.value = date
      return currentReview.value
    } catch (e) {
      // 该日期无复盘，返回null
      currentReview.value = null
      selectedDate.value = date
      return null
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取日历数据
   * @param {number} year - 年份
   * @param {number} month - 月份 1-12
   */
  async function fetchCalendar(year, month) {
    loading.value = true
    try {
      calendarData.value = await reviewApi.getCalendar(year, month)
      return calendarData.value
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建复盘
   * @param {Object} data - 复盘数据
   */
  async function createReview(data) {
    const review = await reviewApi.createReview(data)
    currentReview.value = review
    
    // 更新日历数据
    const dateItem = calendarData.value.find(d => d.date === data.reviewDate)
    if (dateItem) {
      dateItem.hasMood = true
      dateItem.mood = data.mood
    } else {
      calendarData.value.push({
        date: data.reviewDate,
        hasMood: true,
        mood: data.mood
      })
    }
    
    return review
  }

  /**
   * 更新复盘
   * @param {number} id - 复盘ID
   * @param {Object} data - 更新数据
   */
  async function updateReview(id, data) {
    const review = await reviewApi.updateReview(id, data)
    currentReview.value = review
    
    // 更新日历数据中的心情
    const dateItem = calendarData.value.find(d => d.date === review.reviewDate)
    if (dateItem) {
      dateItem.mood = review.mood
    }
    
    return review
  }

  /**
   * Try项转任务
   * @param {number} reviewId - 复盘ID
   * @param {Object} data - 任务数据
   */
  async function toTask(reviewId, data) {
    return await reviewApi.convertToTask(reviewId, data)
  }

  /**
   * 设置选中日期
   * @param {string} date - 日期
   */
  function setSelectedDate(date) {
    selectedDate.value = date
  }

  /**
   * 清除当前复盘
   */
  function clearCurrentReview() {
    currentReview.value = null
  }

  return {
    // 状态
    reviews,
    currentReview,
    calendarData,
    loading,
    selectedDate,
    // 计算属性
    calendarMap,
    hasReviewOnSelectedDate,
    // 方法
    fetchReviews,
    fetchByDate,
    fetchCalendar,
    createReview,
    updateReview,
    toTask,
    setSelectedDate,
    clearCurrentReview
  }
})
