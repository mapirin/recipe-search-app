import { describe, it, expect, beforeEach, vi } from 'vitest'
import { mount } from '@vue/test-utils'
import { createPinia, setActivePinia } from 'pinia'
import RecipeCard from '../RecipeCard.vue'
import { useFavoritesStore } from '@/stores/favorites'

const sampleRecipe = {
  recipeId: 1,
  title: '唐揚げ',
  imageUrl: null,
  categoryName: '和食',
  difficultyName: '初級',
  durationMin: 30,
}

describe('RecipeCard', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
  })

  it('レシピタイトルが表示される', () => {
    const wrapper = mount(RecipeCard, { props: { recipe: sampleRecipe } })
    expect(wrapper.text()).toContain('唐揚げ')
  })

  it('カテゴリと難易度が表示される', () => {
    const wrapper = mount(RecipeCard, { props: { recipe: sampleRecipe } })
    expect(wrapper.text()).toContain('和食')
    expect(wrapper.text()).toContain('初級')
  })

  it('調理時間が表示される', () => {
    const wrapper = mount(RecipeCard, { props: { recipe: sampleRecipe } })
    expect(wrapper.text()).toContain('30分')
  })

  it('画像URLがない場合プレースホルダーが表示される', () => {
    const wrapper = mount(RecipeCard, { props: { recipe: sampleRecipe } })
    expect(wrapper.find('.card-img-placeholder').exists()).toBe(true)
    expect(wrapper.find('img').exists()).toBe(false)
  })

  it('画像URLがある場合imgタグが表示される', () => {
    const recipe = { ...sampleRecipe, imageUrl: 'https://example.com/img.jpg' }
    const wrapper = mount(RecipeCard, { props: { recipe } })
    expect(wrapper.find('img').exists()).toBe(true)
    expect(wrapper.find('.card-img-placeholder').exists()).toBe(false)
  })

  it('カードクリックで別タブが開く', async () => {
    const openSpy = vi.spyOn(window, 'open').mockImplementation(() => {})
    const wrapper = mount(RecipeCard, { props: { recipe: sampleRecipe } })
    await wrapper.find('.card').trigger('click')
    expect(openSpy).toHaveBeenCalledWith('/recipes/1', '_blank')
    openSpy.mockRestore()
  })

  it('お気に入りボタンクリックでtoggleFavoriteが呼ばれる', async () => {
    const store = useFavoritesStore()
    store.toggleFavorite = vi.fn()
    const wrapper = mount(RecipeCard, { props: { recipe: sampleRecipe } })
    await wrapper.find('.fav-btn').trigger('click')
    expect(store.toggleFavorite).toHaveBeenCalledWith(1)
  })
})
