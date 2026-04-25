import request from '@/utils/request'

export function getPatentList(query) {
  return request.post('/patents/query', query)
}

export function getPatentById(id) {
  return request.get(`/patents/${id}`)
}

export function getPatentByNumber(patentNumber) {
  return request.get(`/patents/number/${patentNumber}`)
}

export function createPatent(data) {
  return request.post('/patents', data)
}

export function updatePatent(id, data) {
  return request.put(`/patents/${id}`, data)
}

export function deletePatent(id) {
  return request.delete(`/patents/${id}`)
}
