import { vi } from 'vitest'

// axios をモック化
vi.mock('axios')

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
