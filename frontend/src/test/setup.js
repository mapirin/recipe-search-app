import { vi } from 'vitest'

// axios をモック化（create() が interceptors を持つオブジェクトを返すようにする）
vi.mock('axios', () => {
  const mockHttp = {
    interceptors: {
      response: { use: vi.fn() },
    },
    get: vi.fn(),
    post: vi.fn(),
    delete: vi.fn(),
  }
  return {
    default: {
      create: vi.fn(() => mockHttp),
    },
  }
})

// localStorage のモック
const localStorageMock = (() => {
  let store = {}
  return {
    getItem: (key) => store[key] ?? null,
    setItem: (key, value) => (store[key] = String(value)),
    removeItem: (key) => delete store[key],
    clear: () => (store = {}),
  }
})()

Object.defineProperty(window, 'localStorage', { value: localStorageMock })
