import http from './http'

export function getFavorites() {
  return http.get('/favorites')
}

export function deleteFavorite(id) {
  return http.delete(`/favorites/${id}`)
}

export function createFavorite(data)
{
  return http.post('/favorites',data)
}

export function updateFavorite(id, data) 
{
  return http.put(`/favorites/${id}`, data)
}