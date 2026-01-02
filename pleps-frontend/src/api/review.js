/**
 * 复盘管理 API 封装
 * 文档参考：FRONTEND_DEVELOPMENT.md 第七阶段
 * 后端接口：BACKEND_DEVELOPMENT.md 第六阶段
 */
import request from './request'

/**
 * 获取复盘列表（分页）
 * @param {Object} params - 分页参数
 * @param {number} params.page - 页码（从0开始）
 * @param {number} params.size - 每页数量
 * @returns {Promise<Object>} 分页数据
 */
export function getReviews(params) {
  return request.get('/reviews', { params })
}

/**
 * 按日期获取复盘
 * @param {string} date - 日期，格式：yyyy-MM-dd
 * @returns {Promise<Object|null>} 复盘数据或null
 */
export function getReviewByDate(date) {
  return request.get(`/reviews/date/${date}`)
}

/**
 * 创建复盘
 * @param {Object} data - 复盘数据
 * @param {string} data.reviewDate - 复盘日期 yyyy-MM-dd
 * @param {string} data.keepContent - Keep内容（换行分隔多条）
 * @param {string} data.problemContent - Problem内容
 * @param {string} data.tryContent - Try内容
 * @param {number} data.mood - 心情 1-5
 * @param {string} data.summary - 今日总结
 * @returns {Promise<Object>} 创建的复盘
 */
export function createReview(data) {
  return request.post('/reviews', data)
}

/**
 * 更新复盘
 * @param {number} id - 复盘ID
 * @param {Object} data - 更新数据
 * @returns {Promise<Object>} 更新后的复盘
 */
export function updateReview(id, data) {
  return request.put(`/reviews/${id}`, data)
}

/**
 * 获取日历数据
 * @param {number} year - 年份
 * @param {number} month - 月份 1-12
 * @returns {Promise<Array>} 日历数据 [{date, hasMood, mood}]
 */
export function getCalendar(year, month) {
  return request.get('/reviews/calendar', { params: { year, month } })
}

/**
 * Try项转任务
 * @param {number} reviewId - 复盘ID
 * @param {Object} data - 任务数据
 * @param {string} data.title - 任务标题
 * @param {string} data.description - 任务描述
 * @param {number} data.priority - 优先级 0-3
 * @param {string} data.dueDate - 截止日期 ISO格式
 * @returns {Promise<Object>} 创建的任务
 */
export function convertToTask(reviewId, data) {
  return request.post(`/reviews/${reviewId}/to-task`, data)
}
