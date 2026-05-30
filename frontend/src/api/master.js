import http from './http'

export function getCategories() {
  return http.get('/api/master/categories')
}

export function getDifficulties() {
  return http.get('/api/master/difficulties')
}
