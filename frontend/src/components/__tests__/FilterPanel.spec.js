import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import FilterPanel from '../FilterPanel.vue'

vi.mock('@/api/master', () => ({
  getCategories: vi.fn().mockResolvedValue([
    { id: 1, name: '和食' },
    { id: 2, name: '洋食' },
  ]),
  getDifficulties: vi.fn().mockResolvedValue([
    { id: 1, name: '初級' },
    { id: 2, name: '中級' },
  ]),
}))

describe('FilterPanel', () => {
  beforeEach(() => vi.clearAllMocks())

  it('マウント後にカテゴリと難易度が表示される', async () => {
    const wrapper = mount(FilterPanel)
    await flushPromises()
    expect(wrapper.text()).toContain('和食')
    expect(wrapper.text()).toContain('洋食')
    expect(wrapper.text()).toContain('初級')
    expect(wrapper.text()).toContain('中級')
  })

  it('適用ボタンをクリックするとfilterイベントが発火する', async () => {
    const wrapper = mount(FilterPanel)
    await flushPromises()
    await wrapper.find('.btn-apply').trigger('click')
    expect(wrapper.emitted('filter')).toBeTruthy()
    expect(wrapper.emitted('filter')[0][0]).toEqual({
      categoryId: null,
      difficultyId: null,
      maxDuration: null,
    })
  })

  it('リセットボタンをクリックすると空のfilterイベントが発火する', async () => {
    const wrapper = mount(FilterPanel)
    await flushPromises()
    await wrapper.find('.btn-reset').trigger('click')
    const emitted = wrapper.emitted('filter')
    expect(emitted).toBeTruthy()
    expect(emitted[0][0]).toEqual({})
  })

  it('カテゴリ選択後にapplyするとcategoryIdが含まれる', async () => {
    const wrapper = mount(FilterPanel)
    await flushPromises()
    const radios = wrapper.findAll('input[type="radio"]')
    await radios[0].setValue(true)
    wrapper.vm.selectedCategory = 1
    await wrapper.find('.btn-apply').trigger('click')
    const payload = wrapper.emitted('filter')[0][0]
    expect(payload.categoryId).toBe(1)
  })
})
