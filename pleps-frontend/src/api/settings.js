/**
 * 用户设置 API 封装
 * 文档参考：FRONTEND_CONFIG.md 用户设置模块
 * 后端接口：BACKEND_DEVELOPMENT.md 第八阶段
 */
import request from './request'

/**
 * 获取用户设置
 * @returns {Promise<Object>} 用户设置对象
 */
export function getSettings() {
  return request.get('/settings')
}

/**
 * 更新用户设置（支持部分更新）
 * @param {Object} data - 设置数据
 * @param {boolean} data.darkMode - 暗黑模式
 * @param {number} data.pomodoroDuration - 番茄钟时长（分钟，1-60）
 * @param {number} data.shortBreak - 短休息时长（分钟，1-30）
 * @param {number} data.longBreak - 长休息时长（分钟，1-60）
 * @param {string} data.whiteNoise - 白噪音类型（none/rain/guqin/teahouse/bamboo/temple）
 * @param {string} data.semesterStart - 学期开始日期（yyyy-MM-dd）
 * @returns {Promise<Object>} 更新后的设置
 */
export function updateSettings(data) {
  return request.put('/settings', data)
}
