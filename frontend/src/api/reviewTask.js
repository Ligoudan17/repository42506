import request from '@/utils/request'

export function getReviewTaskList(query) {
  return request.post('/review-tasks/query', query)
}

export function getReviewTaskById(id) {
  return request.get(`/review-tasks/${id}`)
}

export function createReviewTask(data) {
  return request.post('/review-tasks', data)
}

export function updateReviewTask(id, data) {
  return request.put(`/review-tasks/${id}`, data)
}

export function deleteReviewTask(id) {
  return request.delete(`/review-tasks/${id}`)
}

export function startTask(id) {
  return request.post(`/review-tasks/${id}/start`)
}

export function completeTask(id) {
  return request.post(`/review-tasks/${id}/complete`)
}

export function getAssignedToMe(page, size) {
  return request.get('/review-tasks/assigned-to-me', { params: { page, size } })
}

export function getAssignedByMe(page, size) {
  return request.get('/review-tasks/assigned-by-me', { params: { page, size } })
}

export function getTasksByPatentId(patentId, page, size) {
  return request.get(`/review-tasks/patent/${patentId}`, { params: { page, size } })
}
