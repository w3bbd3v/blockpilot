import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { mount, flushPromises } from '@vue/test-utils'
import { nextTick } from 'vue'
import App from './App.vue'
import * as displayApi from './api/displayApi'

vi.mock('./api/displayApi', async (importOriginal) => {
  const actual = await importOriginal<typeof import('./api/displayApi')>()
  return { ...actual, setColor: vi.fn(), showText: vi.fn() }
})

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

describe('BlockClock rate limiting', () => {
  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['setInterval', 'clearInterval'] })
    vi.mocked(displayApi.setColor).mockResolvedValue(undefined)
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  async function submitText(wrapper: ReturnType<typeof mount>) {
    await wrapper.find('.text-form input').setValue('HODL')
    await wrapper.find('.text-form').trigger('submit')
    await flushPromises()
  }

  it('counts down the wait and disables showing text until the BlockClock is ready', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new displayApi.BlockClockBusyError(3))

    const wrapper = mount(App)
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 3 seconds.')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeDefined()

    vi.advanceTimersByTime(2000)
    await nextTick()
    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 1 second.')

    vi.advanceTimersByTime(1000)
    await nextTick()
    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is ready. Try again.')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
  })

  it('keeps color controls usable while text is rate limited', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new displayApi.BlockClockBusyError(3))

    const wrapper = mount(App)
    await submitText(wrapper)

    expect(wrapper.find('.presets button').attributes('disabled')).toBeUndefined()
    expect(wrapper.find('.custom button').attributes('disabled')).toBeUndefined()

    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(displayApi.setColor).toHaveBeenCalledWith('FF0000')
    expect(wrapper.find('.color-section .status').text()).toBe('Sent #FF0000')
    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 3 seconds.')
  })

  it('disables only color controls when setting a color is rate limited', async () => {
    vi.mocked(displayApi.setColor).mockRejectedValue(new displayApi.BlockClockBusyError(5))

    const wrapper = mount(App)
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('The BlockClock is busy. Try again in 5 seconds.')
    expect(wrapper.find('.presets button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
  })

  it('shows the busy message without a countdown when the wait is unknown', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new displayApi.BlockClockBusyError(null))

    const wrapper = mount(App)
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in a moment.')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
  })

  it('shows a real server error as a failure, not as busy', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new Error('Failed to show text: 500'))

    const wrapper = mount(App)
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('Failed to show text: 500')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
  })
})

describe('Server not running', () => {
  it('shows an intelligible message instead of a status code', async () => {
    const { ServerUnreachableError } = await import('./api/http')
    vi.mocked(displayApi.setColor).mockRejectedValue(new ServerUnreachableError())

    const wrapper = mount(App)
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text())
      .toBe("Can't reach the BlockPilot server. Make sure it's running, then try again.")
    expect(wrapper.find('.presets button').attributes('disabled')).toBeUndefined()
  })
})
