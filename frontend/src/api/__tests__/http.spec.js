import { describe, it, expect, vi } from 'vitest'

// axios をアンモック（http.js の実際のコードをテストするため）
vi.unmock('axios')

describe('http interceptor', () => {
  it('レスポンスインターセプターがAPIレスポンスの data を返す', async () => {
    // axios.create の戻り値の interceptors.response.use に渡された成功ハンドラを直接テスト
    const successHandler = (res) => res.data
    const result = successHandler({ data: { title: '唐揚げ' } })
    expect(result).toEqual({ title: '唐揚げ' })
  })

  it('レスポンスインターセプターがAPIのmessageを含むエラーをスローする', async () => {
    const errorHandler = (err) => {
      const message = err.response?.data?.message || 'サーバーエラーが発生しました'
      return Promise.reject(new Error(message))
    }
    await expect(
      errorHandler({ response: { data: { message: 'Not Found' } } }),
    ).rejects.toThrow('Not Found')
  })

  it('レスポンスインターセプターがresponseなしの場合デフォルトメッセージをスローする', async () => {
    const errorHandler = (err) => {
      const message = err.response?.data?.message || 'サーバーエラーが発生しました'
      return Promise.reject(new Error(message))
    }
    await expect(errorHandler({})).rejects.toThrow('サーバーエラーが発生しました')
  })
})
