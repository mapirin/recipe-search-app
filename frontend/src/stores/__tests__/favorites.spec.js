import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useFavoritesStore } from '../favorites'

vi.mock('@/api/favorites', () => ({
  getFavorites: vi.fn(),
  addFavorite: vi.fn(),
  removeFavorite: vi.fn(),
}))
vi.mock('@/api/session', () => ({ getOrCreateSessionId: () => 'session-001' }))

import { getFavorites, addFavorite, removeFavorite } from '@/api/favorites'

const makeFav = (favoriteId, recipeId) => ({
  favoriteId,
  recipe: { recipeId, title: `レシピ${recipeId}`, categoryName: '和食', difficultyName: '初級', durationMin: 30 },
})

describe('useFavoritesStore', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('fetchFavorites — APIから取得したデータをstoreに保存する', async () => {
    getFavorites.mockResolvedValue([makeFav(1, 10)])
    const store = useFavoritesStore()
    await store.fetchFavorites()
    expect(store.favorites).toHaveLength(1)
    expect(store.favorites[0].favoriteId).toBe(1)
  })

  it('isFavorite — お気に入り登録済みのrecipeIdでtrueを返す', async () => {
    getFavorites.mockResolvedValue([makeFav(1, 10)])
    const store = useFavoritesStore()
    await store.fetchFavorites()
    expect(store.isFavorite(10)).toBe(true)
    expect(store.isFavorite(99)).toBe(false)
  })

  it('toggleFavorite — 未登録の場合はaddFavoriteを呼んでstoreに追加する', async () => {
    getFavorites.mockResolvedValue([])
    addFavorite.mockResolvedValue(makeFav(5, 20))
    const store = useFavoritesStore()
    await store.fetchFavorites()
    await store.toggleFavorite(20)
    expect(addFavorite).toHaveBeenCalledWith({ recipeId: 20, sessionId: 'session-001' })
    expect(store.favorites).toHaveLength(1)
  })

  it('toggleFavorite — 登録済みの場合はremoveFavoriteを呼んでstoreから削除する', async () => {
    getFavorites.mockResolvedValue([makeFav(1, 10)])
    removeFavorite.mockResolvedValue(undefined)
    const store = useFavoritesStore()
    await store.fetchFavorites()
    await store.toggleFavorite(10)
    expect(removeFavorite).toHaveBeenCalledWith(1)
    expect(store.favorites).toHaveLength(0)
  })
})
