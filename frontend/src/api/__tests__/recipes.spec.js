import { describe, it, expect, vi, beforeEach } from 'vitest'

const { mockGet } = vi.hoisted(() => ({ mockGet: vi.fn() }))

vi.mock('../http', () => ({ default: { get: mockGet, post: vi.fn(), delete: vi.fn() } }))

import { searchRecipes, getRecipeDetail } from '../recipes'

describe('recipes API', () => {
  beforeEach(() => mockGet.mockReset())

  it('searchRecipes — キーワードを指定してGETリクエストを送る', async () => {
    mockGet.mockResolvedValue({ content: [], totalElements: 0 })
    await searchRecipes({ keyword: '唐揚げ', page: 0, size: 10 })
    expect(mockGet).toHaveBeenCalledWith(
      '/api/recipes/search',
      expect.objectContaining({ params: expect.objectContaining({ keyword: '唐揚げ' }) }),
    )
  })

  it('searchRecipes — 空の食材配列はパラメータから除去する', async () => {
    mockGet.mockResolvedValue({ content: [] })
    await searchRecipes({ ingredients: [], page: 0, size: 10 })
    const params = mockGet.mock.calls[0][1].params
    expect(params.ingredients).toBeUndefined()
  })

  it('searchRecipes — 食材はカンマ区切り文字列に変換する', async () => {
    mockGet.mockResolvedValue({ content: [] })
    await searchRecipes({ ingredients: ['鶏肉', '醤油'], page: 0 })
    const params = mockGet.mock.calls[0][1].params
    expect(params.ingredients).toBe('鶏肉,醤油')
  })

  it('searchRecipes — nullや空文字のパラメータは除去する', async () => {
    mockGet.mockResolvedValue({ content: [] })
    await searchRecipes({ keyword: '', categoryId: null, page: 0 })
    const params = mockGet.mock.calls[0][1].params
    expect(params.keyword).toBeUndefined()
    expect(params.categoryId).toBeUndefined()
  })

  it('getRecipeDetail — 正しいエンドポイントにGETリクエストを送る', async () => {
    mockGet.mockResolvedValue({ recipeId: 1, title: '唐揚げ' })
    await getRecipeDetail(1)
    expect(mockGet).toHaveBeenCalledWith('/api/recipes/1')
  })
})
