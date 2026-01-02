/**
 * 任务状态管理
 * 文档参考：FRONTEND_DEVELOPMENT.md 第五阶段
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as taskApi from '@/api/task'

export const useTaskStore = defineStore('task', () => {
  // ========== 状态 ==========
  const tasks = ref([])           // 任务列表（主任务，含children）
  const todayTasks = ref([])      // 今日任务
  const loading = ref(false)      // 加载状态
  const currentFilter = ref({     // 当前筛选条件
    status: null,
    priority: null,
    quadrant: null
  })

  // ========== 计算属性 ==========
  
  // 待办任务
  const todoTasks = computed(() => 
    tasks.value.filter(t => t.status === 'TODO')
  )
  
  // 进行中任务
  const doingTasks = computed(() => 
    tasks.value.filter(t => t.status === 'DOING')
  )
  
  // 已完成任务
  const doneTasks = computed(() => 
    tasks.value.filter(t => t.status === 'DONE')
  )
  
  // 任务总数（不含子任务）
  const taskCount = computed(() => tasks.value.length)
  
  // 待办数量
  const todoCount = computed(() => todoTasks.value.length)
  
  // 进行中数量
  const doingCount = computed(() => doingTasks.value.length)
  
  // 已完成数量
  const doneCount = computed(() => doneTasks.value.length)

  // 按四象限分组
  const tasksByQuadrant = computed(() => ({
    1: tasks.value.filter(t => t.quadrant === 1 && t.status !== 'DONE'),
    2: tasks.value.filter(t => t.quadrant === 2 && t.status !== 'DONE'),
    3: tasks.value.filter(t => t.quadrant === 3 && t.status !== 'DONE'),
    4: tasks.value.filter(t => t.quadrant === 4 && t.status !== 'DONE')
  }))

  // 可作为父任务的列表（排除已完成的）
  const parentOptions = computed(() => 
    tasks.value.filter(t => t.status !== 'DONE' && !t.parentId)
  )

  // ========== 方法 ==========

  /**
   * 获取任务列表
   * @param {Object} filter - 筛选条件
   */
  async function fetchTasks(filter = {}) {
    loading.value = true
    try {
      // 合并筛选条件，过滤掉null值
      const params = {}
      const mergedFilter = { ...currentFilter.value, ...filter }
      
      if (mergedFilter.status) params.status = mergedFilter.status
      if (mergedFilter.priority !== null && mergedFilter.priority !== undefined) {
        params.priority = mergedFilter.priority
      }
      if (mergedFilter.quadrant) params.quadrant = mergedFilter.quadrant
      
      tasks.value = await taskApi.getTasks(params)
      return tasks.value
    } finally {
      loading.value = false
    }
  }

  /**
   * 获取今日任务
   */
  async function fetchTodayTasks() {
    loading.value = true
    try {
      todayTasks.value = await taskApi.getTodayTasks()
      return todayTasks.value
    } finally {
      loading.value = false
    }
  }

  /**
   * 创建任务
   * @param {Object} data - 任务数据
   */
  async function createTask(data) {
    const task = await taskApi.createTask(data)
    
    // 如果是子任务，需要更新父任务的children
    if (data.parentId) {
      const parent = findTaskById(data.parentId)
      if (parent) {
        if (!parent.children) parent.children = []
        parent.children.push(task)
      }
    } else {
      // 主任务添加到列表开头
      tasks.value.unshift(task)
    }
    
    return task
  }

  /**
   * 更新任务
   * @param {number} id - 任务ID
   * @param {Object} data - 更新数据
   */
  async function updateTask(id, data) {
    const task = await taskApi.updateTask(id, data)
    updateTaskInList(task)
    return task
  }

  /**
   * 删除任务
   * @param {number} id - 任务ID
   */
  async function deleteTask(id) {
    await taskApi.deleteTask(id)
    removeTaskFromList(id)
  }

  /**
   * 更新任务状态
   * @param {number} id - 任务ID
   * @param {string} status - 新状态
   */
  async function updateStatus(id, status) {
    const task = await taskApi.updateTaskStatus(id, status)
    updateTaskInList(task)
    return task
  }

  /**
   * 设置筛选条件
   * @param {Object} filter - 筛选条件
   */
  function setFilter(filter) {
    currentFilter.value = { ...currentFilter.value, ...filter }
  }

  /**
   * 清除筛选条件
   */
  function clearFilter() {
    currentFilter.value = {
      status: null,
      priority: null,
      quadrant: null
    }
  }

  // ========== 辅助方法 ==========

  /**
   * 在列表中查找任务（包括子任务）
   */
  function findTaskById(id) {
    for (const task of tasks.value) {
      if (task.id === id) return task
      if (task.children) {
        const child = task.children.find(c => c.id === id)
        if (child) return child
      }
    }
    return null
  }

  /**
   * 更新列表中的任务
   */
  function updateTaskInList(updatedTask) {
    // 先检查是否是主任务
    const index = tasks.value.findIndex(t => t.id === updatedTask.id)
    if (index !== -1) {
      // 保留原有的children
      const oldChildren = tasks.value[index].children
      tasks.value[index] = { ...updatedTask, children: updatedTask.children || oldChildren }
      return
    }
    
    // 检查是否是子任务
    for (const task of tasks.value) {
      if (task.children) {
        const childIndex = task.children.findIndex(c => c.id === updatedTask.id)
        if (childIndex !== -1) {
          task.children[childIndex] = updatedTask
          return
        }
      }
    }
  }

  /**
   * 从列表中移除任务
   */
  function removeTaskFromList(id) {
    // 先检查是否是主任务
    const index = tasks.value.findIndex(t => t.id === id)
    if (index !== -1) {
      tasks.value.splice(index, 1)
      return
    }
    
    // 检查是否是子任务
    for (const task of tasks.value) {
      if (task.children) {
        const childIndex = task.children.findIndex(c => c.id === id)
        if (childIndex !== -1) {
          task.children.splice(childIndex, 1)
          return
        }
      }
    }
  }

  return {
    // 状态
    tasks,
    todayTasks,
    loading,
    currentFilter,
    // 计算属性
    todoTasks,
    doingTasks,
    doneTasks,
    taskCount,
    todoCount,
    doingCount,
    doneCount,
    tasksByQuadrant,
    parentOptions,
    // 方法
    fetchTasks,
    fetchTodayTasks,
    createTask,
    updateTask,
    deleteTask,
    updateStatus,
    setFilter,
    clearFilter,
    findTaskById
  }
})
