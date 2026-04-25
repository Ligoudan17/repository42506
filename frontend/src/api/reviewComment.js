import request from '@/utils/request'

export function getCommentsByTaskId(taskId) {
  return request.get(`/review-comments/task/${taskId}`)
}

export function createComment(data) {
  return request.post('/review-comments', data)
}

export function updateComment(id, data) {
  return request.put(`/review-comments/${id}`, data)
}

export function deleteComment(id) {
  return request.delete(`/review-comments/${id}`)
}
