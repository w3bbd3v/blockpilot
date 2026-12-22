import { describe, it, expect, vi, beforeEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import App from './App.vue'
import * as displayApi from './api/displayApi'

vi.mock('./api/displayApi')

describe('Display Color', () => {
  beforeEach(() => {
    vi.mocked(displayApi.setColor).mockResolvedValue(undefined)
  })

  it('renders all preset color buttons', () => {
    const wrapper = mount(App)
    const buttons = wrapper.findAll('.presets button')

    expect(buttons).toHaveLength(5)
    expect(buttons[0].text()).toBe('Red')
    expect(buttons[4].text()).toBe('Off')
  })

  it('calls setColor with the correct hex when a preset button is clicked', async () => {
    const wrapper = mount(App)
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(displayApi.setColor).toHaveBeenCalledWith('FF0000')
  })

  it('shows a status message after a successful send', async () => {
    const wrapper = mount(App)
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('Sent #FF0000')
  })

  it('shows an error message when setColor throws', async () => {
    vi.mocked(displayApi.setColor).mockRejectedValue(new Error('Network error'))

    const wrapper = mount(App)
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('Network error')
  })
})

describe('Display Text', () => {
  beforeEach(() => {
    vi.mocked(displayApi.showText).mockResolvedValue(undefined)
  })

  it('calls showText with the entered text when the form is submitted', async () => {
    const wrapper = mount(App)
    await wrapper.find('.text-form input').setValue('HODL')
    await wrapper.find('.text-form').trigger('submit')
    await flushPromises()

    expect(displayApi.showText).toHaveBeenCalledWith('HODL')
  })

  it('shows a status message after a successful send', async () => {
    const wrapper = mount(App)
    await wrapper.find('.text-form input').setValue('HODL')
    await wrapper.find('.text-form').trigger('submit')
    await flushPromises()

    expect(wrapper.find('.text-section .status').text()).toBe('Showing "HODL"')
  })

  it('shows an error message when showText throws', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new Error('Failed to show text: 400'))

    const wrapper = mount(App)
    await wrapper.find('.text-form input').setValue('HODL')
    await wrapper.find('.text-form').trigger('submit')
    await flushPromises()

    expect(wrapper.find('.text-section .status').text()).toBe('Failed to show text: 400')
  })
})
