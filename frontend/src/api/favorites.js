import http from './http'

export function getFavorites(sessionId) {
  return http.get('/api/favorites', { params: { sessionId } })
}

export function addFavorite({ recipeId, sessionId }) {
  return http.post('/api/favorites', { recipeId, sessionId })
}

export function removeFavorite(favoriteId) {
  return http.delete(`/api/favorites/${favoriteId}`)
}
