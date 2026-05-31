import { describe, it, expect, vi, beforeEach } from 'vitest'

const { mockGet, mockPost, mockDelete } = vi.hoisted(() => ({
  mockGet: vi.fn(),
  mockPost: vi.fn(),
  mockDelete: vi.fn(),
}))

vi.mock('../http', () => ({ default: { get: mockGet, post: mockPost, delete: mockDelete } }))

import { getFavorites, addFavorite, removeFavorite } from '../favorites'

describe('favorites API', () => {
  beforeEach(() => {
    mockGet.mockReset()
    mockPost.mockReset()
    mockDelete.mockReset()
  })

  it('getFavorites — sessionIdをパラメータでGETリクエストを送る', async () => {
    mockGet.mockResolvedValue([])
    await getFavorites('session-001')
    expect(mockGet).toHaveBeenCalledWith('/api/favorites', { params: { sessionId: 'session-001' } })
  })

  it('addFavorite — recipeIdとsessionIdをbodyにPOSTリクエストを送る', async () => {
    mockPost.mockResolvedValue({ favoriteId: 1 })
    await addFavorite({ recipeId: 1, sessionId: 'session-001' })
    expect(mockPost).toHaveBeenCalledWith('/api/favorites', { recipeId: 1, sessionId: 'session-001' })
  })

  it('removeFavorite — favoriteIdのDELETEリクエストを送る', async () => {
    mockDelete.mockResolvedValue(undefined)
    await removeFavorite(10)
    expect(mockDelete).toHaveBeenCalledWith('/api/favorites/10')
  })
})
