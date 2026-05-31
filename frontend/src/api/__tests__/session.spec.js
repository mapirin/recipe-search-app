import { describe, it, expect, beforeEach } from 'vitest'
import { getOrCreateSessionId } from '../session'

describe('session', () => {
  beforeEach(() => {
    localStorage.clear()
  })

  it('セッションIDが存在しない場合は新規生成して返す', () => {
    const id = getOrCreateSessionId()
    expect(id).toBeTruthy()
    expect(typeof id).toBe('string')
  })

  it('生成したセッションIDをlocalStorageに保存する', () => {
    const id = getOrCreateSessionId()
    expect(localStorage.getItem('recipe_session_id')).toBe(id)
  })

  it('2回呼んでも同じIDを返す', () => {
    const id1 = getOrCreateSessionId()
    const id2 = getOrCreateSessionId()
    expect(id1).toBe(id2)
  })
})
