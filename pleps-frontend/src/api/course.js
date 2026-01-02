import request from './request'

// 获取课程列表
export function getCourses(params) {
  return request.get('/courses', { params })
}

// 获取单个课程
export function getCourseById(id) {
  return request.get(`/courses/${id}`)
}

// 创建课程
export function createCourse(data) {
  return request.post('/courses', data)
}

// 更新课程
export function updateCourse(id, data) {
  return request.put(`/courses/${id}`, data)
}

// 删除课程
export function deleteCourse(id) {
  return request.delete(`/courses/${id}`)
}

// 获取周课表
export function getSchedule(params) {
  return request.get('/courses/schedule', { params })
}

// 导入Excel课表
export function importCourses(file, term) {
  const formData = new FormData()
  formData.append('file', file)
  if (term) {
    formData.append('term', term)
  }
  return request.post('/courses/import', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
