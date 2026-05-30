import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import { createRouter, createWebHistory } from 'vue-router'
import FavoritesView from '../FavoritesView.vue'
import { useFavoritesStore } from '@/stores/favorites'

const router = createRouter({
  history: createWebHistory(),
  routes: [{ path: '/', component: { template: '<div/>' } }],
})

describe('FavoritesView', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('ローディング中はスピナーが表示される', async () => {
    const store = useFavoritesStore()
    store.fetchFavorites = vi.fn(() => new Promise(() => {}))
    store.loading = true

    const wrapper = mount(FavoritesView, {
      global: { plugins: [router] },
    })
    expect(wrapper.find('.spinner').exists()).toBe(true)
  })

  it('お気に入りが空の場合メッセージが表示される', async () => {
    const store = useFavoritesStore()
    store.fetchFavorites = vi.fn().mockResolvedValue([])
    store.favorites = []
    store.loading = false

    const wrapper = mount(FavoritesView, {
      global: { plugins: [router] },
    })
    await wrapper.vm.$nextTick()
    expect(wrapper.text()).toContain('お気に入りはまだありません')
  })
})
