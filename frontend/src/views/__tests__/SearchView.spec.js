import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { setActivePinia, createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import SearchView from '../SearchView.vue'

vi.mock('@/api/recipes', () => ({
  searchRecipes: vi.fn(),
}))
vi.mock('@/api/master', () => ({
  getCategories: vi.fn().mockResolvedValue([]),
  getDifficulties: vi.fn().mockResolvedValue([]),
}))
vi.mock('@/api/favorites', () => ({
  getFavorites: vi.fn().mockResolvedValue([]),
  addFavorite: vi.fn(),
  removeFavorite: vi.fn(),
}))
vi.mock('@/api/session', () => ({ getOrCreateSessionId: () => 'session-001' }))

import { searchRecipes } from '@/api/recipes'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: SearchView },
    { path: '/recipes/:recipeId', component: { template: '<div/>' } },
  ],
})

const makeResult = (overrides = {}) => ({
  content: [],
  page: 0,
  totalPages: 0,
  totalElements: 0,
  ...overrides,
})

describe('SearchView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
  })

  it('初期表示でヒントメッセージが表示される', () => {
    const wrapper = mount(SearchView, { global: { plugins: [router] } })
    expect(wrapper.text()).toContain('キーワード・食材・カテゴリで検索してください')
  })

  it('searchイベント受信後にsearchRecipesを呼ぶ', async () => {
    searchRecipes.mockResolvedValue(makeResult())
    const wrapper = mount(SearchView, { global: { plugins: [router] } })
    await wrapper.findComponent({ name: 'SearchBar' }).vm.$emit('search', { keyword: '唐揚げ' })
    await flushPromises()
    expect(searchRecipes).toHaveBeenCalledWith(expect.objectContaining({ keyword: '唐揚げ' }))
  })

  it('検索結果0件の場合はメッセージが表示される', async () => {
    searchRecipes.mockResolvedValue(makeResult({ content: [] }))
    const wrapper = mount(SearchView, { global: { plugins: [router] } })
    await wrapper.findComponent({ name: 'SearchBar' }).vm.$emit('search', { keyword: '存在しない' })
    await flushPromises()
    expect(wrapper.text()).toContain('該当するレシピが見つかりませんでした')
  })

  it('APIエラー時はエラーメッセージが表示される', async () => {
    searchRecipes.mockRejectedValue(new Error('サーバーエラーが発生しました'))
    const wrapper = mount(SearchView, { global: { plugins: [router] } })
    await wrapper.findComponent({ name: 'SearchBar' }).vm.$emit('search', { keyword: 'test' })
    await flushPromises()
    expect(wrapper.text()).toContain('サーバーエラーが発生しました')
  })

  it('検索後にFilterPanelでfilterを適用するとsearchRecipesが再実行される', async () => {
    searchRecipes.mockResolvedValue(makeResult())
    const wrapper = mount(SearchView, { global: { plugins: [router] } })
    // 先に検索を実行してsearched=trueにする
    await wrapper.findComponent({ name: 'SearchBar' }).vm.$emit('search', { keyword: '唐揚げ' })
    await flushPromises()
    searchRecipes.mockClear()
    // フィルタを適用
    await wrapper.findComponent({ name: 'FilterPanel' }).vm.$emit('filter', { categoryId: 1 })
    await flushPromises()
    expect(searchRecipes).toHaveBeenCalledWith(expect.objectContaining({ categoryId: 1, page: 0 }))
  })

  it('検索前にFilterPanelでfilterを適用してもsearchRecipesは呼ばれない', async () => {
    const wrapper = mount(SearchView, { global: { plugins: [router] } })
    await wrapper.findComponent({ name: 'FilterPanel' }).vm.$emit('filter', { categoryId: 2 })
    await flushPromises()
    expect(searchRecipes).not.toHaveBeenCalled()
  })
})
