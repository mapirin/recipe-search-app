import { describe, it, expect } from 'vitest'
import { mount } from '@vue/test-utils'
import Pagination from '../Pagination.vue'

describe('Pagination', () => {
  it('totalPagesが1以下の場合は非表示', () => {
    const wrapper = mount(Pagination, {
      props: { page: 0, totalPages: 1, totalElements: 5 },
    })
    expect(wrapper.find('.pagination').exists()).toBe(false)
  })

  it('件数情報が正しく表示される', () => {
    const wrapper = mount(Pagination, {
      props: { page: 0, totalPages: 3, totalElements: 25 },
    })
    expect(wrapper.text()).toContain('1–10 / 25件')
  })

  it('次ページボタンクリックでchangeイベントが発火する', async () => {
    const wrapper = mount(Pagination, {
      props: { page: 0, totalPages: 3, totalElements: 25 },
    })
    const buttons = wrapper.findAll('.page-btn')
    const nextBtn = buttons[buttons.length - 1]
    await nextBtn.trigger('click')
    expect(wrapper.emitted('change')).toBeTruthy()
    expect(wrapper.emitted('change')[0][0]).toBe(1)
  })

  it('前ページボタンは最初のページで無効化される', () => {
    const wrapper = mount(Pagination, {
      props: { page: 0, totalPages: 3, totalElements: 25 },
    })
    const prevBtn = wrapper.findAll('.page-btn')[0]
    expect(prevBtn.element.disabled).toBe(true)
  })

  it('現在ページのボタンにactiveクラスが付与される', () => {
    const wrapper = mount(Pagination, {
      props: { page: 1, totalPages: 5, totalElements: 50 },
    })
    const activeBtns = wrapper.findAll('.page-btn.active')
    expect(activeBtns.length).toBe(1)
    expect(activeBtns[0].text()).toBe('2')
  })
})
