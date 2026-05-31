import { describe, it, expect, vi, beforeEach } from 'vitest'

const { mockGet } = vi.hoisted(() => ({ mockGet: vi.fn() }))

vi.mock('../http', () => ({ default: { get: mockGet, post: vi.fn(), delete: vi.fn() } }))

import { getCategories, getDifficulties } from '../master'

describe('master API', () => {
  beforeEach(() => mockGet.mockReset())

  it('getCategories — /api/master/categories にGETリクエストを送る', async () => {
    mockGet.mockResolvedValue([{ id: 1, name: '和食' }])
    await getCategories()
    expect(mockGet).toHaveBeenCalledWith('/api/master/categories')
  })

  it('getDifficulties — /api/master/difficulties にGETリクエストを送る', async () => {
    mockGet.mockResolvedValue([{ id: 1, name: '初級' }])
    await getDifficulties()
    expect(mockGet).toHaveBeenCalledWith('/api/master/difficulties')
  })
})
