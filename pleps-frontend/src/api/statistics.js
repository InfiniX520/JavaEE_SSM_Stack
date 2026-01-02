/**
 * 统计模块 API
 */
import request from './request'

/**
 * 获取热力图数据
 * @param {number} year - 年份（可选，默认当年）
 */
export function getHeatmap(year) {
  return request.get('/statistics/heatmap', { params: { year } })
}

/**
 * 获取每日统计
 * @param {string} date - 日期（可选，默认今天）格式：yyyy-MM-dd
 */
export function getDailyStats(date) {
  return request.get('/statistics/daily', { params: { date } })
}

/**
 * 获取周统计
 * @param {number} year - 年份（可选）
 * @param {number} week - 周次（可选）
 */
export function getWeeklyStats(year, week) {
  return request.get('/statistics/weekly', { params: { year, week } })
}

/**
 * 获取月统计
 * @param {number} year - 年份（可选）
 * @param {number} month - 月份（可选）
 */
export function getMonthlyStats(year, month) {
  return request.get('/statistics/monthly', { params: { year, month } })
}

/**
 * 获取总览数据
 */
export function getOverview() {
  return request.get('/statistics/overview')
}
