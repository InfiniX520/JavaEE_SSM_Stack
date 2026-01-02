import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as courseApi from '@/api/course'

export const useCourseStore = defineStore('course', () => {
  // 状态
  const courses = ref([])
  const schedule = ref([])
  const loading = ref(false)
  const currentTerm = ref('2024-Fall')
  const currentWeek = ref(1)

  // 计算属性
  const courseCount = computed(() => courses.value.length)

  // 获取课程列表
  async function fetchCourses(term) {
    loading.value = true
    try {
      const params = term ? { term } : { term: currentTerm.value }
      courses.value = await courseApi.getCourses(params)
      return courses.value
    } finally {
      loading.value = false
    }
  }

  // 获取周课表
  async function fetchSchedule(term, week) {
    loading.value = true
    try {
      const params = {
        term: term || currentTerm.value,
        week: week || currentWeek.value
      }
      schedule.value = await courseApi.getSchedule(params)
      return schedule.value
    } finally {
      loading.value = false
    }
  }

  // 创建课程
  async function createCourse(data) {
    const course = await courseApi.createCourse(data)
    courses.value.push(course)
    return course
  }

  // 更新课程
  async function updateCourse(id, data) {
    const course = await courseApi.updateCourse(id, data)
    const index = courses.value.findIndex(c => c.id === id)
    if (index !== -1) {
      courses.value[index] = course
    }
    return course
  }

  // 删除课程
  async function deleteCourse(id) {
    await courseApi.deleteCourse(id)
    courses.value = courses.value.filter(c => c.id !== id)
  }

  // 设置当前学期
  function setCurrentTerm(term) {
    currentTerm.value = term
  }

  // 设置当前周次
  function setCurrentWeek(week) {
    currentWeek.value = week
  }

  // 导入课表
  async function importCourses(file, term) {
    loading.value = true
    try {
      const result = await courseApi.importCourses(file, term)
      // 导入成功后，将新课程添加到列表
      if (result.courses && result.courses.length > 0) {
        // 避免重复添加（根据id去重）
        const existingIds = new Set(courses.value.map(c => c.id))
        const newCourses = result.courses.filter(c => !existingIds.has(c.id))
        courses.value = [...courses.value, ...newCourses]
      }
      return result
    } finally {
      loading.value = false
    }
  }

  return {
    courses,
    schedule,
    loading,
    currentTerm,
    currentWeek,
    courseCount,
    fetchCourses,
    fetchSchedule,
    createCourse,
    updateCourse,
    deleteCourse,
    setCurrentTerm,
    setCurrentWeek,
    importCourses
  }
})
