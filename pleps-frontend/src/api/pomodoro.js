/**
 * 番茄钟API封装（预留）
 * 后端完成后启用
 * 文档参考：FRONTEND_DEVELOPMENT.md 第六阶段
 */
import request from './request'

// 开始番茄钟
export function startPomodoro(data) {
  return request.post('/pomodoro/start', data)
}

// 暂停
export function pausePomodoro(id) {
  return request.put(`/pomodoro/${id}/pause`)
}

// 继续
export function resumePomodoro(id) {
  return request.put(`/pomodoro/${id}/resume`)
}

// 结束（完成/中断）
export function stopPomodoro(id, data) {
  return request.put(`/pomodoro/${id}/stop`, data)
}

// 获取今日记录
export function getTodayRecords() {
  return request.get('/pomodoro/today')
}

// 获取历史记录
export function getHistory(params) {
  return request.get('/pomodoro/history', { params })
}
