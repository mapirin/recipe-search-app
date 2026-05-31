import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { setActivePinia, createPinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'

vi.mock('@/api/recipes', () => ({ getRecipeDetail: vi.fn() }))
vi.mock('@/api/favorites', () => ({
  getFavorites: vi.fn().mockResolvedValue([]),
  addFavorite: vi.fn(),
  removeFavorite: vi.fn(),
}))
vi.mock('@/api/session', () => ({ getOrCreateSessionId: () => 'session-001' }))

import { getRecipeDetail } from '@/api/recipes'
import DetailView from '../DetailView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/recipes/:recipeId', component: DetailView },
    { path: '/', component: { template: '<div/>' } },
  ],
})

const sampleDetail = {
  recipeId: 1,
  title: '唐揚げ',
  imageUrl: null,
  categoryName: '和食',
  difficultyName: '初級',
  durationMin: 30,
  description: 'サクサクの唐揚げ',
  ingredients: [{ name: '鶏もも肉', amount: '300g' }],
  steps: [{ stepOrder: 1, description: '鶏肉を切る' }],
}

describe('DetailView', () => {
  beforeEach(async () => {
    setActivePinia(createPinia())
    vi.clearAllMocks()
    await router.push('/recipes/1')
  })

  it('レシピ詳細が正常に表示される', async () => {
    getRecipeDetail.mockResolvedValue(sampleDetail)
    const wrapper = mount(DetailView, { global: { plugins: [router] } })
    await flushPromises()
    expect(wrapper.text()).toContain('唐揚げ')
    expect(wrapper.text()).toContain('和食')
    expect(wrapper.text()).toContain('30 分')
  })

  it('材料が表示される', async () => {
    getRecipeDetail.mockResolvedValue(sampleDetail)
    const wrapper = mount(DetailView, { global: { plugins: [router] } })
    await flushPromises()
    expect(wrapper.text()).toContain('鶏もも肉')
    expect(wrapper.text()).toContain('300g')
  })

  it('手順が表示される', async () => {
    getRecipeDetail.mockResolvedValue(sampleDetail)
    const wrapper = mount(DetailView, { global: { plugins: [router] } })
    await flushPromises()
    expect(wrapper.text()).toContain('鶏肉を切る')
  })

  it('APIエラー時はエラーが表示される', async () => {
    getRecipeDetail.mockRejectedValue(new Error('Not Found'))
    const wrapper = mount(DetailView, { global: { plugins: [router] } })
    await flushPromises()
    expect(wrapper.find('.state-box.error').exists()).toBe(true)
  })

  it('お気に入りボタンをクリックするとtoggleFavoriteが呼ばれる', async () => {
    const { useFavoritesStore } = await import('@/stores/favorites')
    getRecipeDetail.mockResolvedValue(sampleDetail)
    const wrapper = mount(DetailView, { global: { plugins: [router] } })
    await flushPromises()
    const store = useFavoritesStore()
    store.toggleFavorite = vi.fn()
    await wrapper.find('.fav-btn').trigger('click')
    expect(store.toggleFavorite).toHaveBeenCalledWith(1)
  })
})
