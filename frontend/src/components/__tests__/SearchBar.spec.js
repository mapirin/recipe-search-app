import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import SearchBar from '../SearchBar.vue'

describe('SearchBar', () => {
  it('初期表示でキーワードタブが選択されている', () => {
    const wrapper = mount(SearchBar)
    const activeBtn = wrapper.find('.type-tabs button.active')
    expect(activeBtn.text()).toBe('キーワード')
  })

  it('「食材から」タブをクリックするとプレースホルダーが変わる', async () => {
    const wrapper = mount(SearchBar)
    await wrapper.findAll('.type-tabs button')[1].trigger('click')
    const input = wrapper.find('input')
    expect(input.attributes('placeholder')).toContain('カンマ区切り')
  })

  it('キーワード入力して検索ボタンを押すとsearchイベントが発火する', async () => {
    const wrapper = mount(SearchBar)
    await wrapper.find('input').setValue('唐揚げ')
    await wrapper.find('.btn-search').trigger('click')
    expect(wrapper.emitted('search')).toBeTruthy()
    expect(wrapper.emitted('search')[0][0].keyword).toBe('唐揚げ')
  })

  it('Enterキーで検索できる', async () => {
    const wrapper = mount(SearchBar)
    const input = wrapper.find('input')
    await input.setValue('カレー')
    await input.trigger('keyup.enter')
    expect(wrapper.emitted('search')).toBeTruthy()
  })

  it('クリアボタンで入力がリセットされsearchイベントが発火する', async () => {
    const wrapper = mount(SearchBar)
    await wrapper.find('input').setValue('唐揚げ')
    await wrapper.find('.btn-reset').trigger('click')
    expect(wrapper.find('input').element.value).toBe('')
    expect(wrapper.emitted('search')).toBeTruthy()
  })

  it('食材検索でカンマ区切りの配列に変換される', async () => {
    const wrapper = mount(SearchBar)
    await wrapper.findAll('.type-tabs button')[1].trigger('click')
    await wrapper.find('input').setValue('鶏肉, 醤油, にんにく')
    await wrapper.find('.btn-search').trigger('click')
    const payload = wrapper.emitted('search')[0][0]
    expect(payload.ingredients).toEqual(['鶏肉', '醤油', 'にんにく'])
  })
})
