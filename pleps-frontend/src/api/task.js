/**
 * 任务管理 API 封装
 * 文档参考：FRONTEND_DEVELOPMENT.md 第五阶段
 * 后端接口：BACKEND_DEVELOPMENT.md 第四阶段
 */
import request from './request'

/**
 * 获取任务列表
 * @param {Object} params - 筛选参数
 * @param {string} params.status - 状态筛选：TODO/DOING/DONE
 * @param {number} params.priority - 优先级筛选：0-3
 * @param {number} params.quadrant - 四象限筛选：1-4
 * @returns {Promise<Array>} 任务列表（含子任务）
 */
export function getTasks(params) {
  return request.get('/tasks', { params })
}

/**
 * 获取任务详情
 * @param {number} id - 任务ID
 * @returns {Promise<Object>} 任务详情（含子任务）
 */
export function getTaskById(id) {
  return request.get(`/tasks/${id}`)
}

/**
 * 创建任务
 * @param {Object} data - 任务数据
 * @param {string} data.title - 任务标题（必填）
 * @param {string} data.description - 任务描述
 * @param {number} data.priority - 优先级 0-3
 * @param {number} data.quadrant - 四象限 1-4
 * @param {number} data.estPomodoros - 预估番茄数
 * @param {string} data.dueDate - 截止日期 ISO格式
 * @param {number} data.parentId - 父任务ID（创建子任务时）
 * @returns {Promise<Object>} 创建的任务
 */
export function createTask(data) {
  return request.post('/tasks', data)
}

/**
 * 更新任务
 * @param {number} id - 任务ID
 * @param {Object} data - 更新数据
 * @returns {Promise<Object>} 更新后的任务
 */
export function updateTask(id, data) {
  return request.put(`/tasks/${id}`, data)
}

/**
 * 删除任务（级联删除子任务）
 * @param {number} id - 任务ID
 * @returns {Promise<void>}
 */
export function deleteTask(id) {
  return request.delete(`/tasks/${id}`)
}

/**
 * 更新任务状态
 * @param {number} id - 任务ID
 * @param {string} status - 新状态：TODO/DOING/DONE
 * @returns {Promise<Object>} 更新后的任务
 */
export function updateTaskStatus(id, status) {
  return request.put(`/tasks/${id}/status`, { status })
}

/**
 * 获取今日任务
 * 返回截止日期为今天或已过期未完成的任务
 * @returns {Promise<Array>} 今日任务列表
 */
export function getTodayTasks() {
  return request.get('/tasks/today')
}
