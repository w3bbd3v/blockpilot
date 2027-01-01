import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest'
import { enableAutoUnmount, mount, flushPromises } from '@vue/test-utils'
import { nextTick } from 'vue'
import App from './App.vue'
import * as displayApi from './api/displayApi'
import * as dataSourceApi from './api/dataSourceApi'
import * as adminApi from './api/adminApi'
import * as capabilitiesApi from './api/capabilitiesApi'
import { TEST_CAPABILITIES } from './testCapabilities'
import { BlockClockBusyError, ServerUnreachableError } from './api/http'

vi.mock('./api/displayApi')
vi.mock('./api/capabilitiesApi')
vi.mock('./api/adminApi', async (importOriginal) => {
  const actual = await importOriginal<typeof import('./api/adminApi')>()
  return {
    ...actual,
    reboot: vi.fn(), powerDown: vi.fn(), pauseUpdates: vi.fn(), resumeUpdates: vi.fn(),
    setUpdateRate: vi.fn(), checkFirmware: vi.fn(),
  }
})
vi.mock('./api/dataSourceApi', async (importOriginal) => {
  const actual = await importOriginal<typeof import('./api/dataSourceApi')>()
  return { ...actual, 
    listDataSources: vi.fn(), createDataSource: vi.fn(), updateDataSource: vi.fn(), deleteDataSource: vi.fn(),
    displayDataSource: vi.fn(),
  }
})

const mockSources: dataSourceApi.DataSource[] = [
  { id: '1', name: 'MOCK Share Price', url: 'https://example.com', fieldPath: 'MOCK.usd', display: {} },
]

const marketPrice: displayApi.BlockClockStatus = {
  version: '1.2.3', showing: 'cm.markets.price', label: 'Market price of Bitcoin',
  cells: ['/BTC/USD', '$', '4', '8', '1', '9', '0'], error: false, menuActive: false,
  tags: ['cm.markets.price', 'coinbase.ETH-USD.spot'],
  description: null,
  note: null,
}

beforeEach(() => {
  vi.mocked(capabilitiesApi.getCapabilities).mockResolvedValue(TEST_CAPABILITIES)
  vi.mocked(displayApi.getStatus).mockResolvedValue(marketPrice)
  vi.mocked(displayApi.setColor).mockResolvedValue(undefined)
  vi.mocked(displayApi.flashLights).mockResolvedValue(true)
  vi.mocked(displayApi.showText).mockResolvedValue(undefined)
  vi.mocked(displayApi.showImage).mockResolvedValue(undefined)
  vi.mocked(displayApi.pickTag).mockResolvedValue(undefined)
  vi.mocked(displayApi.pickNext).mockResolvedValue(undefined)
  vi.mocked(displayApi.redraw).mockResolvedValue(undefined)
  vi.mocked(dataSourceApi.listDataSources).mockResolvedValue([])
  vi.mocked(dataSourceApi.displayDataSource).mockResolvedValue(undefined)
  vi.mocked(adminApi.reboot).mockResolvedValue(undefined)
  vi.mocked(adminApi.powerDown).mockResolvedValue(undefined)
  vi.mocked(adminApi.checkFirmware).mockResolvedValue({
    installed: '1.2.3', latest: '1.2.3', released: '2024-12-11', updateAvailable: false,
    changeLogUrl: 'https://blockclockmini.com/firmware/ChangeLog.html',
  })
  vi.mocked(adminApi.pauseUpdates).mockResolvedValue(undefined)
  vi.mocked(adminApi.resumeUpdates).mockResolvedValue(undefined)
  vi.mocked(adminApi.setUpdateRate).mockResolvedValue(undefined)
})

enableAutoUnmount(afterEach)

async function mountApp() {
  const wrapper = mount(App)
  await flushPromises()
  return wrapper
}

async function submitText(wrapper: ReturnType<typeof mount>, text = 'HODL') {
  await wrapper.find('.text-form input').setValue(text)
  await wrapper.find('.text-form').trigger('submit')
  await flushPromises()
}

describe('Now Showing', () => {
  it('shows what the BlockClock is displaying when the page opens', async () => {
    const wrapper = await mountApp()

    const cells = wrapper.findAll('.now-showing-section .cell')
    expect(cells).toHaveLength(7)
    expect(cells[0].classes()).toContain('pair')
    expect(cells[0].find('.over').text()).toBe('BTC')
    expect(cells[0].find('.under').text()).toBe('USD')
    expect(cells.slice(1).map((c) => c.text())).toEqual(['$', '4', '8', '1', '9', '0'])
    expect(wrapper.find('.now-showing-section .caption').text()).toBe('Market price of Bitcoin · firmware 1.2.3')
  })

  it('shows pictures of images among the text', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({
      ...marketPrice, showing: 'static.api', label: null,
      cells: ['H', '=register', ' ', '=yellow_1', 'h', 'i', '=honey'],
    })

    const wrapper = await mountApp()

    const cells = wrapper.findAll('.now-showing-section .cell')
    expect(cells[1].classes()).toContain('image')
    expect(cells[1].find('img').attributes('alt')).toBe('Register')
    expect(cells[1].find('img').attributes('src')).toContain('register')
    expect(cells[2].classes()).toContain('blank')
    expect(cells[6].find('img').attributes('alt')).toBe('Honey badger')
    expect(wrapper.find('.now-showing-section .caption').text()).toBe('Sent from BlockPilot · firmware 1.2.3')
  })

  it('shows a data source with its label, right-aligned price and small cents', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({
      ...marketPrice, showing: 'static.api', label: null,
      cells: ['/ANT/SHR', ' ', '$', '1', '5', '4', '/.43/'],
    })

    const wrapper = await mountApp()

    const cells = wrapper.findAll('.now-showing-section .cell')
    expect(cells[0].find('.over').text()).toBe('ANT')
    expect(cells[1].classes()).toContain('blank')
    expect(cells.slice(2, 6).map((c) => c.text())).toEqual(['$', '1', '5', '4'])
    expect(cells[6].classes()).toEqual(expect.arrayContaining(['pair', 'over-only']))
    expect(cells[6].find('.over').text()).toBe('.43')
    expect(cells[6].find('.line').exists()).toBe(false)
  })

  it('draws the description small along the top, wrapped over the cells like the clock', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({
      ...marketPrice, showing: 'static.api', label: null, description: 'MOCK Share Price on a much longer line',
      cells: ['/MOCK/SHR', '1', '5', '7.', '4', '3', ' '],
    })

    const wrapper = await mountApp()

    const lines = wrapper.findAll('.now-showing-section .cell').map((c) => c.find('.description-line'))
    expect(lines.slice(0, 3).map((line) => line.text())).toEqual(['MOCK Share Price', 'on a much longer', 'line'])
    expect(lines.slice(3).every((line) => !line.exists())).toBe(true)
    expect(wrapper.find('.now-showing-section .cell .over').text()).toBe('MOCK')
    expect(wrapper.find('.now-showing-section .cells').attributes('title')).toBe('MOCK Share Price on a much longer line')
  })

  it('draws the note small at the bottom of the last cell', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({
      ...marketPrice, showing: 'static.api', label: null, description: 'MOCK Share Price', note: 'Close',
      cells: ['/MOCK/SHR', '1', '5', '7.', '4', '3', ' '],
    })

    const wrapper = await mountApp()

    const cells = wrapper.findAll('.now-showing-section .cell')
    expect(cells[6].find('.note-line').text()).toBe('Close')
    expect(wrapper.findAll('.now-showing-section .note-line')).toHaveLength(1)
    expect(wrapper.find('.now-showing-section .cells').attributes('title')).toBe('MOCK Share Price · Close')
  })

  it('leaves out the note when small cents have redrawn the last cell, as the clock does', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({
      ...marketPrice, showing: 'static.api', label: null, description: 'MOCK Share Price', note: 'Close',
      cells: ['/MOCK/SHR', '$', '1', '5', '7', ' ', '/.43/'],
    })

    const wrapper = await mountApp()

    expect(wrapper.find('.now-showing-section .note-line').exists()).toBe(false)
    expect(wrapper.findAll('.now-showing-section .cell')[6].find('.over').text()).toBe('.43')
    expect(wrapper.find('.now-showing-section .cells').attributes('title')).toBe('MOCK Share Price')
  })

  it('leaves the description out over images drawn after it, as the clock does', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({
      ...marketPrice, description: 'Market price of Bitcoin', cells: ['=bitcoin', '=litecoin', '4', '8', '2', '7', '0'],
    })

    const wrapper = await mountApp()

    expect(wrapper.find('.now-showing-section .description-line').exists()).toBe(false)
    expect(wrapper.findAll('.now-showing-section .cell .image-picture')).toHaveLength(2)
  })

  it('draws no description or note when there is none', async () => {
    const wrapper = await mountApp()

    expect(wrapper.find('.now-showing-section .description-line').exists()).toBe(false)
    expect(wrapper.find('.now-showing-section .note-line').exists()).toBe(false)
    expect(wrapper.find('.now-showing-section .cells').attributes('title')).toBeUndefined()
  })

  it('reads the display again when Refresh is clicked', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.now-showing-section .refresh').trigger('click')
    await flushPromises()

    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
  })

  it('refreshes after text is shown, but not after it fails', async () => {
    const wrapper = await mountApp()
    await submitText(wrapper)
    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)

    vi.mocked(displayApi.showText).mockRejectedValue(new Error('Failed to show text: 500'))
    await submitText(wrapper)
    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
  })

  it('refreshes after an image or a data source is shown', async () => {
    vi.mocked(dataSourceApi.listDataSources).mockResolvedValue(mockSources)
    const wrapper = await mountApp()

    await wrapper.find('.image-form').trigger('submit')
    await flushPromises()
    await wrapper.find('.source-list button').trigger('click')
    await flushPromises()

    expect(displayApi.getStatus).toHaveBeenCalledTimes(3)
  })

  it('refreshes after the clock\'s own data is picked, but not after a pick fails', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.clock-data-section .next').trigger('click')
    await flushPromises()
    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)

    vi.mocked(displayApi.redraw).mockRejectedValue(new Error('Could not reach the BlockClock at http://192.168.1.2'))
    await wrapper.find('.clock-data-section .redraw').trigger('click')
    await flushPromises()
    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
  })

  describe('refreshing by itself', () => {
    let visibility: DocumentVisibilityState
    const ethPrice = { ...marketPrice, cells: ['/ETH/USD', '$', '1', '5', '9', '7', ' '] }
    const setVisibility = async (state: DocumentVisibilityState) => {
      visibility = state
      document.dispatchEvent(new Event('visibilitychange'))
      await flushPromises()
    }
    const label = (wrapper: ReturnType<typeof mount>) => wrapper.find('.now-showing-section .over').text()
    const message = (wrapper: ReturnType<typeof mount>) => wrapper.find('.now-showing-section .status')
    let wrapper: ReturnType<typeof mount>

    beforeEach(async () => {
      vi.useFakeTimers()
      visibility = 'visible'
      vi.spyOn(document, 'visibilityState', 'get').mockImplementation(() => visibility)
      wrapper = await mountApp()
      vi.mocked(displayApi.getStatus).mockClear()
    })

    afterEach(() => {
      vi.useRealTimers()
      vi.restoreAllMocks()
    })

    it('reads the display every 30 seconds', async () => {
      vi.mocked(displayApi.getStatus).mockResolvedValue(ethPrice)

      await vi.advanceTimersByTimeAsync(29_000)
      expect(label(wrapper)).toBe('BTC')

      await vi.advanceTimersByTimeAsync(1_000)
      expect(label(wrapper)).toBe('ETH')

      await vi.advanceTimersByTimeAsync(30_000)
      expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
    })

    it('rests while the page is hidden, then catches up when it is back', async () => {
      await setVisibility('hidden')
      await vi.advanceTimersByTimeAsync(300_000)
      expect(displayApi.getStatus).not.toHaveBeenCalled()

      await setVisibility('visible')
      expect(displayApi.getStatus).toHaveBeenCalledOnce()

      await vi.advanceTimersByTimeAsync(30_000)
      expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
    })

    it('leaves the Refresh button usable, and doesn\'t pile up behind a slow read', async () => {
      vi.mocked(displayApi.getStatus).mockReturnValue(new Promise(() => {}))

      await vi.advanceTimersByTimeAsync(120_000)

      expect(displayApi.getStatus).toHaveBeenCalledOnce()
      expect(wrapper.find('.refresh').attributes('disabled')).toBeUndefined()
    })

    it('says so when the clock goes away, and clears that once it is back', async () => {
      vi.mocked(displayApi.getStatus).mockRejectedValueOnce(new Error('Could not reach the BlockClock'))

      await vi.advanceTimersByTimeAsync(30_000)
      expect(message(wrapper).text()).toBe('Could not reach the BlockClock')
      expect(label(wrapper)).toBe('BTC')

      await vi.advanceTimersByTimeAsync(30_000)
      expect(message(wrapper).exists()).toBe(false)
    })

    it('ignores a slow read that finishes after a newer one', async () => {
      let finishSlowRead!: (status: displayApi.BlockClockStatus) => void
      vi.mocked(displayApi.getStatus).mockReturnValueOnce(new Promise((resolve) => { finishSlowRead = resolve }))
      await vi.advanceTimersByTimeAsync(30_000)

      vi.mocked(displayApi.getStatus).mockResolvedValue(ethPrice)
      await wrapper.find('.refresh').trigger('click')
      await flushPromises()
      finishSlowRead(marketPrice)
      await flushPromises()

      expect(label(wrapper)).toBe('ETH')
    })

    it('stops when the page is closed', async () => {
      wrapper.unmount()
      await setVisibility('visible')
      await vi.advanceTimersByTimeAsync(60_000)

      expect(displayApi.getStatus).not.toHaveBeenCalled()
    })
  })

  it('says why when the display can\'t be read', async () => {
    vi.mocked(displayApi.getStatus).mockRejectedValue(new Error('Could not reach the BlockClock at http://192.168.1.2'))

    const wrapper = await mountApp()

    expect(wrapper.find('.now-showing-section .status').text()).toBe('Could not reach the BlockClock at http://192.168.1.2')
  })
})

describe('Display Color', () => {
  it('renders all preset color buttons', async () => {
    const wrapper = await mountApp()
    const buttons = wrapper.findAll('.presets button')

    expect(buttons).toHaveLength(5)
    expect(buttons[0].text()).toBe('Red')
    expect(buttons[4].text()).toBe('Off')
  })

  it('calls setColor with the correct hex when a preset button is clicked', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(displayApi.setColor).toHaveBeenCalledWith('FF0000')
  })

  it('shows a status message after a successful send', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('Sent #FF0000')
  })

  it('shows an error message when setColor throws', async () => {
    vi.mocked(displayApi.setColor).mockRejectedValue(new Error('Network error'))

    const wrapper = await mountApp()
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('Network error')
  })

  it('flashes the lights', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.color-section .flash').trigger('click')
    await flushPromises()

    expect(displayApi.flashLights).toHaveBeenCalledOnce()
    expect(wrapper.find('.color-section .status').text()).toBe('Flashed the lights.')
  })

  it('explains how to turn flashing on when it is off on the BlockClock', async () => {
    vi.mocked(displayApi.flashLights).mockResolvedValue(false)

    const wrapper = await mountApp()
    await wrapper.find('.color-section .flash').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text())
      .toBe('Flashing is off on the BlockClock. Turn on "Flash Lights When Changing" in its settings.')
  })

  it('disables flashing while the lights are rate limited', async () => {
    vi.useFakeTimers({ toFake: ['setInterval', 'clearInterval'] })
    vi.mocked(displayApi.flashLights).mockRejectedValue(new BlockClockBusyError(5))

    const wrapper = await mountApp()
    await wrapper.find('.color-section .flash').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('The BlockClock is busy. Try again in 5 seconds.')
    expect(wrapper.find('.color-section .flash').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.presets button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
    vi.useRealTimers()
  })
})

describe('Display Text', () => {
  it('calls showText with the entered text when the form is submitted', async () => {
    const wrapper = await mountApp()
    await submitText(wrapper)

    expect(displayApi.showText).toHaveBeenCalledWith('HODL', null, null)
  })

  it('sends the optional note with the text', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.text-form input[name="note"]').setValue(' Since 2013 ')
    await submitText(wrapper)

    expect(displayApi.showText).toHaveBeenCalledWith('HODL', null, 'Since 2013')
  })

  it('sends the optional description with the text', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.text-form input[name="description"]').setValue('  Hold on for dear life ')
    await submitText(wrapper)

    expect(displayApi.showText).toHaveBeenCalledWith('HODL', 'Hold on for dear life', null)
  })

  it('shows a status message after a successful send', async () => {
    const wrapper = await mountApp()
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('Showing "HODL"')
  })

  it('shows an error message when showText throws', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new Error('Failed to show text: 400'))

    const wrapper = await mountApp()
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('Failed to show text: 400')
  })
})

describe('Display Text cell limit', () => {
  it('shows how many of the BlockClock\'s cells the text uses', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.text-form input').setValue('$157.05')

    expect(wrapper.find('.text-form .cells').text()).toBe('6/7')
  })

  it('stops the text at the cells the BlockClock can show', async () => {
    const wrapper = await mountApp()
    await submitText(wrapper, 'HODL HODL')

    expect(wrapper.find('.text-form input').element).toHaveProperty('value', 'HODL HO')
    expect(wrapper.find('.text-form .cells').text()).toBe('7/7')
    expect(displayApi.showText).toHaveBeenCalledWith('HODL HO', null, null)
  })

  it('allows a period that shares a cell', async () => {
    const wrapper = await mountApp()
    await submitText(wrapper, '1234.567')

    expect(displayApi.showText).toHaveBeenCalledWith('1234.567', null, null)
  })
})

describe('Display Image', () => {
  it('offers every cell and built-in image', async () => {
    const wrapper = await mountApp()

    const cells = wrapper.findAll('.image-form select[name="position"] option')
    expect(cells.map((c) => c.text())).toEqual(['1 (left)', '2', '3', '4', '5', '6', '7 (right)'])
    expect(wrapper.findAll('.image-form select[name="image"] option')).toHaveLength(10)
  })

  it('shows the chosen image in the chosen cell', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.image-form select[name="position"]').setValue(5)
    await wrapper.find('.image-form select[name="image"]').setValue('od_wordmark')
    await wrapper.find('.image-form').trigger('submit')
    await flushPromises()

    expect(displayApi.showImage).toHaveBeenCalledWith(5, 'od_wordmark')
    expect(wrapper.find('.image-section .status').text()).toBe('Showing Opendime wordmark in cell 6')
  })

  it('offers the undocumented comma and dot images', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.image-form select[name="image"]').setValue('dot')
    await wrapper.find('.image-form').trigger('submit')
    await flushPromises()

    expect(displayApi.showImage).toHaveBeenCalledWith(0, 'dot')
    expect(wrapper.find('.image-section .status').text()).toBe('Showing Dot in cell 1')
    expect(wrapper.find('.image-form select[name="image"] option[value="comma"]').text()).toBe('Comma')
  })

  it('keeps images usable while text updates are rate limited', async () => {
    vi.useFakeTimers({ toFake: ['setInterval', 'clearInterval'] })
    vi.mocked(displayApi.showText).mockRejectedValue(new BlockClockBusyError(30))

    const wrapper = await mountApp()
    await submitText(wrapper)
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.image-form button').attributes('disabled')).toBeUndefined()

    await wrapper.find('.image-form').trigger('submit')
    await flushPromises()

    expect(displayApi.showImage).toHaveBeenCalledWith(0, 'bitcoin')
    expect(wrapper.find('.image-section .status').text()).toBe('Showing Bitcoin in cell 1')
    vi.useRealTimers()
  })
})

describe('Data Sources', () => {
  beforeEach(() => {
    vi.mocked(dataSourceApi.listDataSources).mockResolvedValue(mockSources)
    vi.mocked(dataSourceApi.createDataSource).mockResolvedValue(
      { id: '2', name: 'ETH Price', url: 'http://eth.com', fieldPath: 'ethereum.usd', display: {} }
    )
  })

  it('loads and renders data sources on mount', async () => {
    const wrapper = await mountApp()

    expect(wrapper.find('.source-list').text()).toContain(mockSources[0].name)
  })

  it('shows an error when data sources fail to load', async () => {
    vi.mocked(dataSourceApi.listDataSources).mockRejectedValue(new ServerUnreachableError())

    const wrapper = await mountApp()

    expect(wrapper.find('.sources-section .status').text())
      .toBe("Can't reach the BlockPilot server. Make sure it's running, then try again.")
  })

  it('fills in the stock share price labels from the preset, leaving the symbol to type', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')

    const field = (name: string) => wrapper.find(`.source-form [name="${name}"]`).element as HTMLInputElement
    expect(field('bottomLabel').value).toBe('SHR')
    expect(field('currency').value).toBe('$')
    expect(field('cents').value).toBe('SMALL')
    expect(field('topLabel').value).toBe('')
    expect(field('topLabel').placeholder).toBe('Symbol, e.g. MOCK')
    expect(field('topLabel').required).toBe(true)
  })

  it('saves a stock share price source with its symbol', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form input[name="name"]').setValue('MOCK Share Price')
    await wrapper.find('.source-form input[name="url"]').setValue('https://example.com/quote?symbol=MOCK')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('c')
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()

    expect(dataSourceApi.createDataSource).toHaveBeenCalledWith({
      name: 'MOCK Share Price', url: 'https://example.com/quote?symbol=MOCK', fieldPath: 'c',
      display: { topLabel: 'MOCK', bottomLabel: 'SHR', description: 'MOCK Share Price', note: null, currency: '$', cents: 'SMALL' },
    })
    expect((wrapper.find('.source-form select[name="preset"]').element as HTMLSelectElement).value).toBe('')
    expect((wrapper.find('.source-form input[name="description"]').element as HTMLInputElement).value).toBe('')
  })

  it('suggests the stock description from the symbol as it is typed', async () => {
    const wrapper = await mountApp()
    const description = () => (wrapper.find('.source-form input[name="description"]').element as HTMLInputElement).value
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')
    expect(description()).toBe('')

    await wrapper.find('.source-form input[name="topLabel"]').setValue('mo')
    expect(description()).toBe('MO Share Price')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    expect(description()).toBe('MOCK Share Price')
  })

  it('keeps a description typed by hand when the symbol changes', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    await wrapper.find('.source-form input[name="description"]').setValue('My favourite MOCK')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOK')

    expect((wrapper.find('.source-form input[name="description"]').element as HTMLInputElement).value).toBe('My favourite MOCK')
  })

  it('clears the suggested description with the preset when None is chosen', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    await wrapper.find('.source-form select[name="preset"]').setValue('')

    expect((wrapper.find('.source-form input[name="description"]').element as HTMLInputElement).value).toBe('')
  })

  it('turns the note off while small cents are chosen, and doesn\'t send it', async () => {
    const wrapper = await mountApp()
    const note = () => wrapper.find('.source-form input[name="note"]').element as HTMLInputElement
    await wrapper.find('.source-form input[name="note"]').setValue('Close')
    expect(note().disabled).toBe(false)

    await wrapper.find('.source-form select[name="cents"]').setValue('SMALL')
    expect(note().disabled).toBe(true)
    expect(note().placeholder).toBe('No note with small cents: they use the same cell')

    await wrapper.find('.source-form input[name="name"]').setValue('MOCK Share Price')
    await wrapper.find('.source-form input[name="url"]').setValue('https://example.com')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('c')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()
    expect(dataSourceApi.createDataSource).toHaveBeenCalledWith(expect.objectContaining({ display: expect.objectContaining({ cents: 'SMALL', note: null }) }))
  })

  it('shows the preset as None once a preset label is changed by hand', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')
    await wrapper.find('.source-form select[name="cents"]').setValue('ALWAYS')

    expect((wrapper.find('.source-form select[name="preset"]').element as HTMLSelectElement).value).toBe('')
    expect((wrapper.find('.source-form input[name="bottomLabel"]').element as HTMLInputElement).value).toBe('SHR')
  })

  it('clears the preset labels but keeps the symbol when None is chosen', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form select[name="preset"]').setValue('stock')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    await wrapper.find('.source-form select[name="preset"]').setValue('')

    const field = (name: string) => wrapper.find(`.source-form [name="${name}"]`).element as HTMLInputElement
    expect(field('topLabel').value).toBe('MOCK')
    expect(field('bottomLabel').value).toBe('')
    expect(field('currency').value).toBe('')
    expect(field('cents').value).toBe('TRIM')
  })

  it('adds a new data source when the form is submitted', async () => {
    const wrapper = await mountApp()

    await wrapper.find('.source-form input[name="name"]').setValue('MOCK Share Price')
    await wrapper.find('.source-form input[name="url"]').setValue('https://example.com')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('MOCK.usd')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()

    expect(dataSourceApi.createDataSource).toHaveBeenCalledWith({
      name: 'MOCK Share Price', url: 'https://example.com', fieldPath: 'MOCK.usd',
      display: { topLabel: null, bottomLabel: null, description: null, note: null, currency: null, cents: 'TRIM' },
    })
    expect(wrapper.find('.source-list').text()).toContain('ETH Price')
  })

  it('doesn\'t read the display again for loading or adding data sources, which don\'t change it', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.source-form input[name="name"]').setValue('MOCK Share Price')
    await wrapper.find('.source-form input[name="url"]').setValue('https://example.com')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('MOCK.usd')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()

    expect(dataSourceApi.createDataSource).toHaveBeenCalledOnce()
    expect(displayApi.getStatus).toHaveBeenCalledOnce()
  })

  it('sends the optional clock labels with a new data source', async () => {
    const wrapper = await mountApp()

    await wrapper.find('.source-form input[name="name"]').setValue('Mock')
    await wrapper.find('.source-form input[name="url"]').setValue('https://finnhub.io/api/v1/quote?symbol=MOCK')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('c')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    await wrapper.find('.source-form input[name="bottomLabel"]').setValue('USD')
    await wrapper.find('.source-form input[name="currency"]').setValue('$')
    await wrapper.find('.source-form select[name="cents"]').setValue('ALWAYS')
    await wrapper.find('.source-form input[name="description"]').setValue(' MOCK in dollars ')
    await wrapper.find('.source-form input[name="note"]').setValue(' Close ')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()

    expect(dataSourceApi.createDataSource).toHaveBeenCalledWith({
      name: 'Mock', url: 'https://finnhub.io/api/v1/quote?symbol=MOCK', fieldPath: 'c',
      display: { topLabel: 'MOCK', bottomLabel: 'USD', description: 'MOCK in dollars', note: 'Close', currency: '$', cents: 'ALWAYS' },
    })
    expect(wrapper.find('.source-form input[name="description"]').element).toHaveProperty('value', '')
    expect(wrapper.find('.source-form input[name="note"]').element).toHaveProperty('value', '')
    expect(wrapper.find('.source-form input[name="topLabel"]').element).toHaveProperty('value', '')
    expect(wrapper.find('.source-form select[name="cents"]').element).toHaveProperty('value', 'TRIM')
  })

  it('sends the small cents style', async () => {
    const wrapper = await mountApp()

    await wrapper.find('.source-form input[name="name"]').setValue('Mock')
    await wrapper.find('.source-form input[name="url"]').setValue('https://finnhub.io/api/v1/quote?symbol=MOCK')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('c')
    await wrapper.find('.source-form select[name="cents"]').setValue('SMALL')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()

    expect(dataSourceApi.createDataSource).toHaveBeenCalledWith(expect.objectContaining({ display: expect.objectContaining({ cents: 'SMALL' }) }))
  })

  it('keeps the entered values when adding a source fails', async () => {
    vi.mocked(dataSourceApi.createDataSource).mockRejectedValue(new Error('URL must be an absolute http or https URL'))

    const wrapper = await mountApp()
    await wrapper.find('.source-form input[name="name"]').setValue('Mock')
    await wrapper.find('.source-form input[name="url"]').setValue('https://example.com')
    await wrapper.find('.source-form input[name="fieldPath"]').setValue('c')
    await wrapper.find('.source-form input[name="topLabel"]').setValue('MOCK')
    await wrapper.find('.source-form').trigger('submit')
    await flushPromises()

    expect(wrapper.find('.sources-section .status').text()).toBe('URL must be an absolute http or https URL')
    expect(wrapper.find('.source-form input[name="name"]').element).toHaveProperty('value', 'Mock')
    expect(wrapper.find('.source-form input[name="topLabel"]').element).toHaveProperty('value', 'MOCK')
  })

  it('shows each source\'s clock labels and cents in the list', async () => {
    vi.mocked(dataSourceApi.listDataSources).mockResolvedValue([
      { id: '3', name: 'Mock', url: 'https://example.com', fieldPath: 'c', display: { topLabel: 'MOCK', bottomLabel: 'USD', currency: '$', cents: 'ALWAYS' } },
    ])

    const wrapper = await mountApp()

    expect(wrapper.find('.source-list .format-summary').text()).toBe('MOCK/USD $ · always cents')
  })

  it('offers every cents style in the form', async () => {
    const wrapper = await mountApp()

    const options = wrapper.findAll('.source-form select[name="cents"] option')
    expect(options.map((o) => o.attributes('value'))).toEqual(['TRIM', 'ALWAYS', 'SMALL'])
    expect(options[2].text()).toBe("Small in the last cell, like the clock's own prices")
  })

  describe('editing', () => {
    const saved: dataSourceApi.DataSource = {
      id: '1', name: 'MOCK Price', url: 'https://example.com/quote?symbol=MOCK', fieldPath: 'c',
      display: { topLabel: 'MOCK', bottomLabel: 'SHR', description: 'MOCK Share Price', note: null, currency: '$', cents: 'SMALL' },
    }
    const other: dataSourceApi.DataSource = { id: '2', name: 'MOCK Index', url: 'https://example.com/i', fieldPath: 'v', display: {} }
    const field = (wrapper: ReturnType<typeof mount>, name: string) =>
      (wrapper.find(`.edit-card [name="${name}"]`).element as HTMLInputElement).value
    const names = (wrapper: ReturnType<typeof mount>) =>
      wrapper.findAll('.source-list .source-name').map((name) => name.element.firstChild!.textContent!.trim())

    beforeEach(() => {
      vi.mocked(dataSourceApi.listDataSources).mockResolvedValue([saved, other])
      vi.mocked(dataSourceApi.updateDataSource).mockImplementation(async (id, source) => ({ id, ...source }))
      vi.mocked(dataSourceApi.deleteDataSource).mockResolvedValue(undefined)
    })

    it('opens a source with everything it was saved with', async () => {
      const wrapper = await mountApp()
      await wrapper.find('.source-list .edit').trigger('click')

      expect(wrapper.find('.edit-card h2').text()).toBe('Edit MOCK Price')
      expect(['name', 'url', 'fieldPath', 'preset', 'topLabel', 'bottomLabel', 'description', 'note', 'currency', 'cents']
        .map((name) => field(wrapper, name)))
        .toEqual(['MOCK Price', saved.url, 'c', 'stock', 'MOCK', 'SHR', 'MOCK Share Price', '', '$', 'SMALL'])
    })

    it('saves the changes in place and closes the form', async () => {
      const wrapper = await mountApp()
      await wrapper.find('.source-list .edit').trigger('click')
      await wrapper.find('.edit-card [name="name"]').setValue('Renamed')
      await wrapper.find('.edit-card form').trigger('submit')
      await flushPromises()

      const { id, ...unchanged } = saved
      expect(dataSourceApi.updateDataSource).toHaveBeenCalledWith(id, { ...unchanged, name: 'Renamed' })
      expect(names(wrapper)).toEqual(['Renamed', 'MOCK Index'])
      expect(wrapper.find('.edit-card').exists()).toBe(false)
      expect(wrapper.find('.sources-section .status').text()).toBe('Saved Renamed')
    })

    it('keeps the form open with what was typed when saving fails', async () => {
      vi.mocked(dataSourceApi.updateDataSource).mockRejectedValue(new Error('URL must be an absolute http or https URL'))

      const wrapper = await mountApp()
      await wrapper.find('.source-list .edit').trigger('click')
      await wrapper.find('.edit-card [name="name"]').setValue('Renamed')
      await wrapper.find('.edit-card form').trigger('submit')
      await flushPromises()

      expect(field(wrapper, 'name')).toBe('Renamed')
      expect(names(wrapper)).toEqual(['MOCK Price', 'MOCK Index'])
      expect(wrapper.find('.sources-section .status').text()).toBe('URL must be an absolute http or https URL')
    })

    it('changes nothing when cancelled, and keeps a half-typed new source', async () => {
      const wrapper = await mountApp()
      await wrapper.find('.add-card [name="name"]').setValue('Half typed')
      await wrapper.find('.source-list .edit').trigger('click')
      await wrapper.find('.edit-card [name="name"]').setValue('Renamed')
      await wrapper.find('.edit-card .cancel').trigger('click')

      expect(dataSourceApi.updateDataSource).not.toHaveBeenCalled()
      expect(names(wrapper)).toEqual(['MOCK Price', 'MOCK Index'])
      expect(wrapper.find('.add-card [name="name"]').element).toHaveProperty('value', 'Half typed')
    })

    it('shows the other source when Edit is clicked on it while one is open', async () => {
      const wrapper = await mountApp()
      await wrapper.findAll('.source-list .edit')[0].trigger('click')
      await wrapper.findAll('.source-list .edit')[1].trigger('click')

      expect(field(wrapper, 'name')).toBe('MOCK Index')
      expect(field(wrapper, 'topLabel')).toBe('')
    })

    it('asks before deleting', async () => {
      const wrapper = await mountApp()
      await wrapper.find('.source-list .delete').trigger('click')

      expect(wrapper.find('.source-list').text()).toContain('Delete MOCK Price?')
      await wrapper.find('.source-list .cancel-delete').trigger('click')

      expect(dataSourceApi.deleteDataSource).not.toHaveBeenCalled()
      expect(names(wrapper)).toEqual(['MOCK Price', 'MOCK Index'])
    })

    it('deletes the source once confirmed, closing its form if it was open', async () => {
      const wrapper = await mountApp()
      await wrapper.find('.source-list .edit').trigger('click')
      await wrapper.find('.source-list .delete').trigger('click')
      await wrapper.find('.source-list .confirm-delete').trigger('click')
      await flushPromises()

      expect(dataSourceApi.deleteDataSource).toHaveBeenCalledWith('1')
      expect(names(wrapper)).toEqual(['MOCK Index'])
      expect(wrapper.find('.edit-card').exists()).toBe(false)
      expect(wrapper.find('.sources-section .status').text()).toBe('Deleted MOCK Price')
    })

    it('keeps the source and says why when deleting fails', async () => {
      vi.mocked(dataSourceApi.deleteDataSource).mockRejectedValue(new ServerUnreachableError())

      const wrapper = await mountApp()
      await wrapper.find('.source-list .delete').trigger('click')
      await wrapper.find('.source-list .confirm-delete').trigger('click')
      await flushPromises()

      expect(names(wrapper)).toEqual(['MOCK Price', 'MOCK Index'])
      expect(wrapper.find('.sources-section .status').text()).toContain("Can't reach the BlockPilot server")
    })
  })

  it('calls displayDataSource with the source id when Display is clicked', async () => {
    const wrapper = await mountApp()

    await wrapper.find('.source-list button').trigger('click')
    await flushPromises()

    expect(dataSourceApi.displayDataSource).toHaveBeenCalledWith('1')
    expect(wrapper.find('.sources-section .status').text()).toBe('Displaying on BlockClock')
  })

  it('shows the error message when displaying a source fails', async () => {
    vi.mocked(dataSourceApi.displayDataSource).mockRejectedValue(new Error('Field path not found in response: bitcoin.usd'))

    const wrapper = await mountApp()
    await wrapper.find('.source-list button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.sources-section .status').text()).toBe('Field path not found in response: bitcoin.usd')
  })
})

describe('BlockClock Data', () => {
  it('lists the clock\'s own data tags, starting with the one it is showing', async () => {
    const wrapper = await mountApp()

    const options = wrapper.findAll('.clock-data-section option')
    expect(options.map((o) => o.text())).toEqual(['cm.markets.price (showing)', 'coinbase.ETH-USD.spot'])
    expect((wrapper.find('.clock-data-section select').element as HTMLSelectElement).value).toBe('cm.markets.price')
  })

  it('shows the chosen tag, then reads what the clock is showing', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.clock-data-section select').setValue('coinbase.ETH-USD.spot')
    await wrapper.find('.clock-data-form').trigger('submit')
    await flushPromises()

    expect(displayApi.pickTag).toHaveBeenCalledWith('coinbase.ETH-USD.spot')
    expect(wrapper.find('.clock-data-section .status').text()).toBe('Showing coinbase.ETH-USD.spot')
    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
  })

  it('moves on to the next tag', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.clock-data-section .next').trigger('click')
    await flushPromises()

    expect(displayApi.pickNext).toHaveBeenCalledOnce()
    expect(wrapper.find('.clock-data-section .status').text()).toBe('Showing the next data tag')
    expect(displayApi.getStatus).toHaveBeenCalledTimes(2)
  })

  it('redraws the current tag', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.clock-data-section .redraw').trigger('click')
    await flushPromises()

    expect(displayApi.redraw).toHaveBeenCalledOnce()
    expect(wrapper.find('.clock-data-section .status').text()).toBe('Redrawing the current data tag')
  })

  it('says so when the clock lists no tags', async () => {
    vi.mocked(displayApi.getStatus).mockResolvedValue({ ...marketPrice, tags: [] })

    const wrapper = await mountApp()

    expect(wrapper.find('.clock-data-form').exists()).toBe(false)
    expect(wrapper.find('.clock-data-section .no-tags').text()).toBe("The BlockClock hasn't listed any data tags.")
    expect(wrapper.find('.clock-data-section .next').attributes('disabled')).toBeUndefined()
  })

  it('shares the display countdown with text updates', async () => {
    vi.mocked(displayApi.pickNext).mockRejectedValue(new BlockClockBusyError(30))

    const wrapper = await mountApp()
    await wrapper.find('.clock-data-section .next').trigger('click')
    await flushPromises()

    expect(wrapper.find('.clock-data-section .status').text()).toBe('The BlockClock is busy. Try again in 30 seconds.')
    expect(wrapper.find('.clock-data-section .redraw').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeDefined()
  })

  it('shows why a pick failed', async () => {
    vi.mocked(displayApi.pickTag).mockRejectedValue(new Error("The BlockClock doesn't list the data tag cm.markets.price"))

    const wrapper = await mountApp()
    await wrapper.find('.clock-data-form').trigger('submit')
    await flushPromises()

    expect(wrapper.find('.clock-data-section .status').text()).toBe("The BlockClock doesn't list the data tag cm.markets.price")
  })
})

describe('BlockClock rate limiting', () => {
  beforeEach(() => {
    vi.useFakeTimers({ toFake: ['setInterval', 'clearInterval'] })
    vi.mocked(dataSourceApi.listDataSources).mockResolvedValue(mockSources)
  })

  afterEach(() => {
    vi.useRealTimers()
  })

  it('counts down the wait, disables display updates, then clears the message when the BlockClock is ready', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new BlockClockBusyError(3))

    const wrapper = await mountApp()
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 3 seconds.')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.source-list button').attributes('disabled')).toBeDefined()

    vi.advanceTimersByTime(2000)
    await nextTick()
    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 1 second.')

    vi.advanceTimersByTime(1000)
    await nextTick()
    expect(wrapper.find('.text-section .status').exists()).toBe(false)
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
    expect(wrapper.find('.source-list button').attributes('disabled')).toBeUndefined()
  })

  it('shows the shared wait in every panel it disables, with no stale messages', async () => {
    vi.mocked(displayApi.showText).mockRejectedValueOnce(new BlockClockBusyError(2))
    vi.mocked(dataSourceApi.displayDataSource).mockRejectedValue(new BlockClockBusyError(41))

    const wrapper = await mountApp()
    await submitText(wrapper)
    vi.advanceTimersByTime(2000)
    await nextTick()
    await wrapper.find('.source-list button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.text-form button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 41 seconds.')
    expect(wrapper.find('.sources-section .status').text()).toBe('The BlockClock is busy. Try again in 41 seconds.')

    vi.advanceTimersByTime(41000)
    await nextTick()
    expect(wrapper.find('.text-section .status').exists()).toBe(false)
    expect(wrapper.find('.sources-section .status').exists()).toBe(false)
  })

  it('pauses showing text when displaying a data source is rate limited', async () => {
    vi.mocked(dataSourceApi.displayDataSource).mockRejectedValue(new BlockClockBusyError(5))

    const wrapper = await mountApp()
    await wrapper.find('.source-list button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.sources-section .status').text()).toBe('The BlockClock is busy. Try again in 5 seconds.')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.presets button').attributes('disabled')).toBeUndefined()
  })

  it('keeps color controls usable while display updates are rate limited', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new BlockClockBusyError(3))

    const wrapper = await mountApp()
    await submitText(wrapper)
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(displayApi.setColor).toHaveBeenCalledWith('FF0000')
    expect(wrapper.find('.color-section .status').text()).toBe('Sent #FF0000')
    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in 3 seconds.')
  })

  it('disables only color controls when setting a color is rate limited', async () => {
    vi.mocked(displayApi.setColor).mockRejectedValue(new BlockClockBusyError(5))

    const wrapper = await mountApp()
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text()).toBe('The BlockClock is busy. Try again in 5 seconds.')
    expect(wrapper.find('.presets button').attributes('disabled')).toBeDefined()
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
    expect(wrapper.find('.source-list button').attributes('disabled')).toBeUndefined()
  })

  it('shows the busy message without a countdown when the wait is unknown', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new BlockClockBusyError(null))

    const wrapper = await mountApp()
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('The BlockClock is busy. Try again in a moment.')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
  })

  it('shows a real server error as a failure, not as busy', async () => {
    vi.mocked(displayApi.showText).mockRejectedValue(new Error('Failed to show text: 500'))

    const wrapper = await mountApp()
    await submitText(wrapper)

    expect(wrapper.find('.text-section .status').text()).toBe('Failed to show text: 500')
    expect(wrapper.find('.text-form button').attributes('disabled')).toBeUndefined()
  })
})

describe('Admin', () => {
  it('pauses the BlockClock\'s own updates without asking', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .pause').trigger('click')
    await flushPromises()

    expect(adminApi.pauseUpdates).toHaveBeenCalledOnce()
    expect(wrapper.find('.admin-section .status').text())
      .toBe('Updates paused. The BlockClock now changes only when you send it something.')
  })

  it('shows the error when pausing fails', async () => {
    vi.mocked(adminApi.pauseUpdates).mockRejectedValue(new Error('BlockClock responded 500 to /api/action/pause: '))

    const wrapper = await mountApp()
    await wrapper.find('.admin-section .pause').trigger('click')
    await flushPromises()

    expect(wrapper.find('.admin-section .status').text()).toBe('BlockClock responded 500 to /api/action/pause:')
    expect(wrapper.find('.admin-section .pause').attributes('disabled')).toBeUndefined()
  })

  it('resumes updates at the BlockClock\'s current rate', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .resume').trigger('click')
    await flushPromises()

    expect(adminApi.resumeUpdates).toHaveBeenCalledOnce()
    expect(adminApi.setUpdateRate).not.toHaveBeenCalled()
    expect(wrapper.find('.admin-section .status').text()).toBe('Updates resumed.')
  })

  it('sets the update rate to 60 minutes by default', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .rate-form').trigger('submit')
    await flushPromises()

    expect(adminApi.setUpdateRate).toHaveBeenCalledWith(60)
    expect(wrapper.find('.admin-section .status').text()).toBe('Updates every 60 minutes.')
  })

  it('sets the chosen update rate', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section input[name="rateMinutes"]').setValue('15')
    await wrapper.find('.admin-section .rate-form').trigger('submit')
    await flushPromises()

    expect(adminApi.setUpdateRate).toHaveBeenCalledWith(15)
    expect(wrapper.find('.admin-section .status').text()).toBe('Updates every 15 minutes.')
  })

  it('shows the reason when the rate is rejected', async () => {
    vi.mocked(adminApi.setUpdateRate).mockRejectedValue(new Error('Update rate must be between 5 and 60 minutes'))

    const wrapper = await mountApp()
    await wrapper.find('.admin-section input[name="rateMinutes"]').setValue('1')
    await wrapper.find('.admin-section .rate-form').trigger('submit')
    await flushPromises()

    expect(wrapper.find('.admin-section .status').text()).toBe('Update rate must be between 5 and 60 minutes')
  })

  it('shows no firmware warning until a check has returned', async () => {
    const wrapper = await mountApp()

    expect(wrapper.find('.admin-section .firmware-warning').exists()).toBe(false)
  })

  it('shows no firmware warning when the check fails', async () => {
    vi.mocked(adminApi.checkFirmware).mockRejectedValue(new Error("Couldn't read the firmware releases"))

    const wrapper = await mountApp()
    await wrapper.find('.admin-section .firmware').trigger('click')
    await flushPromises()

    expect(wrapper.find('.admin-section .firmware-warning').exists()).toBe(false)
  })

  it('closes the firmware warning with its ×, until the next check', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .firmware').trigger('click')
    await flushPromises()

    await wrapper.find('.admin-section .firmware-warning .close').trigger('click')

    expect(wrapper.find('.admin-section .firmware-warning').exists()).toBe(false)
    expect(wrapper.find('.admin-section .status').text()).toBe('Firmware 1.2.3 is up to date (latest released 2024-12-11).')

    await wrapper.find('.admin-section .firmware').trigger('click')
    await flushPromises()

    expect(wrapper.find('.admin-section .firmware-warning').exists()).toBe(true)
  })

  it('says when the firmware is up to date', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .firmware').trigger('click')
    await flushPromises()

    expect(adminApi.checkFirmware).toHaveBeenCalledOnce()
    expect(wrapper.find('.admin-section .status').text()).toBe('Firmware 1.2.3 is up to date (latest released 2024-12-11).')
    expect(wrapper.find('.admin-section .changelog').exists()).toBe(false)
    expect(wrapper.find('.admin-section .firmware-warning').text()).toContain('Before installing any firmware, verify its signature')
  })

  it('says when newer firmware is available, with a link to what changed', async () => {
    vi.mocked(adminApi.checkFirmware).mockResolvedValue({
      installed: '1.2.2', latest: '1.2.3', released: '2024-12-11', updateAvailable: true,
      changeLogUrl: 'https://blockclockmini.com/firmware/ChangeLog.html',
    })

    const wrapper = await mountApp()
    await wrapper.find('.admin-section .firmware').trigger('click')
    await flushPromises()

    expect(wrapper.find('.admin-section .status').text()).toContain('Firmware 1.2.3 is available')
    expect(wrapper.find('.admin-section .changelog').attributes('href')).toBe('https://blockclockmini.com/firmware/ChangeLog.html')
    expect(wrapper.find('.admin-section .firmware-warning').exists()).toBe(true)
  })

  it('asks for confirmation before rebooting', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .reboot').trigger('click')

    expect(wrapper.find('.admin-section .confirm').text()).toContain('Reboot the BlockClock?')
    expect(adminApi.reboot).not.toHaveBeenCalled()
  })

  it('reboots the BlockClock once confirmed', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .reboot').trigger('click')
    await wrapper.find('.admin-section .confirm-reboot').trigger('click')
    await flushPromises()

    expect(adminApi.reboot).toHaveBeenCalledOnce()
    expect(wrapper.find('.admin-section .status').text()).toBe('Rebooting. The BlockClock will be back in a moment.')
    expect(wrapper.find('.admin-section .confirm').exists()).toBe(false)
  })

  it('does nothing when the reboot is cancelled', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .reboot').trigger('click')
    await wrapper.find('.admin-section .cancel').trigger('click')

    expect(adminApi.reboot).not.toHaveBeenCalled()
    expect(wrapper.find('.admin-section .reboot').exists()).toBe(true)
  })

  it('shows the error when the reboot fails', async () => {
    vi.mocked(adminApi.reboot).mockRejectedValue(new Error('Could not reach the BlockClock at http://192.0.2.1'))

    const wrapper = await mountApp()
    await wrapper.find('.admin-section .reboot').trigger('click')
    await wrapper.find('.admin-section .confirm-reboot').trigger('click')
    await flushPromises()

    expect(wrapper.find('.admin-section .status').text()).toBe('Could not reach the BlockClock at http://192.0.2.1')
  })

  it('warns that powering down can only be undone by hand', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .powerdown').trigger('click')

    expect(wrapper.find('.admin-section .confirm').text())
      .toContain("Power down the BlockClock? BlockPilot can't turn it back on. You'll need to switch it on by hand.")
    expect(adminApi.powerDown).not.toHaveBeenCalled()
  })

  it('powers down the BlockClock once confirmed', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .powerdown').trigger('click')
    await wrapper.find('.admin-section .confirm-powerdown').trigger('click')
    await flushPromises()

    expect(adminApi.powerDown).toHaveBeenCalledOnce()
    expect(adminApi.reboot).not.toHaveBeenCalled()
    expect(wrapper.find('.admin-section .status').text())
      .toBe('Powering down. Switch the BlockClock on by hand to use it again.')
  })

  it('does not power down when cancelled', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.admin-section .powerdown').trigger('click')
    await wrapper.find('.admin-section .cancel').trigger('click')

    expect(adminApi.powerDown).not.toHaveBeenCalled()
    expect(wrapper.find('.admin-section .powerdown').exists()).toBe(true)
  })
})

describe('Server not running', () => {
  it('shows an intelligible message instead of a status code', async () => {
    vi.mocked(displayApi.setColor).mockRejectedValue(new ServerUnreachableError())

    const wrapper = await mountApp()
    await wrapper.find('.presets button').trigger('click')
    await flushPromises()

    expect(wrapper.find('.color-section .status').text())
      .toBe("Can't reach the BlockPilot server. Make sure it's running, then try again.")
    expect(wrapper.find('.presets button').attributes('disabled')).toBeUndefined()
  })
})

describe('BlockClock limits', () => {
  it('loads the limits from the server before showing the panels', async () => {
    const wrapper = await mountApp()

    expect(capabilitiesApi.getCapabilities).toHaveBeenCalledOnce()
    expect(wrapper.find('.text-section').exists()).toBe(true)
    expect(wrapper.find('.loading').exists()).toBe(false)
  })

  it('says it is loading until the limits arrive', async () => {
    vi.mocked(capabilitiesApi.getCapabilities).mockReturnValue(new Promise(() => {}))

    const wrapper = await mountApp()

    expect(wrapper.find('.loading .status').text()).toBe('Loading…')
    expect(wrapper.find('.loading .retry').exists()).toBe(false)
    expect(wrapper.find('.text-section').exists()).toBe(false)
  })

  it('shows one message and a Retry button when the server can\'t be reached, instead of the panels', async () => {
    vi.mocked(capabilitiesApi.getCapabilities).mockRejectedValue(new ServerUnreachableError())

    const wrapper = await mountApp()

    expect(wrapper.find('.loading .status').text()).toBe("Can't reach the BlockPilot server. Make sure it's running, then try again.")
    expect(wrapper.find('.now-showing-section').exists()).toBe(false)
    expect(displayApi.getStatus).not.toHaveBeenCalled()

    vi.mocked(capabilitiesApi.getCapabilities).mockResolvedValue(TEST_CAPABILITIES)
    await wrapper.find('.loading .retry').trigger('click')
    await flushPromises()

    expect(wrapper.find('.now-showing-section').exists()).toBe(true)
    expect(displayApi.getStatus).toHaveBeenCalledOnce()
  })

  it('offers the images and limits the server sends', async () => {
    vi.mocked(capabilitiesApi.getCapabilities).mockResolvedValue({
      ...TEST_CAPABILITIES,
      images: [{ name: 'honey', label: 'Honey badger' }, { name: 'moon', label: 'Moon' }],
      updateRate: { minMinutes: 10, maxMinutes: 30 },
      noteMaxLength: 12,
    })

    const wrapper = await mountApp()

    expect(wrapper.findAll('.image-form select[name="image"] option').map((o) => o.text())).toEqual(['Honey badger', 'Moon'])
    const rate = wrapper.find('input[name="rateMinutes"]').element as HTMLInputElement
    expect([rate.min, rate.max, rate.value]).toEqual(['10', '30', '30'])
    expect((wrapper.find('.text-form input[name="note"]').element as HTMLInputElement).maxLength).toBe(12)
  })
})

describe('Tabs', () => {
  const hidden = (wrapper: ReturnType<typeof mount>, id: string) =>
    (wrapper.find(`#panel-${id}`).attributes('style') ?? '').includes('display: none')

  it('opens on Display, with the other tabs hidden and Now Showing above them', async () => {
    const wrapper = await mountApp()

    const tabs = wrapper.findAll('[role="tab"]')
    expect(tabs.map((tab) => tab.text())).toEqual(['Display', 'Data sources', 'BlockClock data', 'Admin'])
    expect(tabs[0].attributes('aria-selected')).toBe('true')
    expect(hidden(wrapper, 'display')).toBe(false)
    expect(['sources', 'clock', 'admin'].map((id) => hidden(wrapper, id))).toEqual([true, true, true])
    expect(wrapper.find('.now-showing-bar .now-showing-section').exists()).toBe(true)
  })

  it('shows the chosen tab, keeping Now Showing in view', async () => {
    const wrapper = await mountApp()

    await wrapper.find('#tab-admin').trigger('click')

    expect(wrapper.find('#tab-admin').attributes('aria-selected')).toBe('true')
    expect(wrapper.find('#tab-admin').attributes('tabindex')).toBe('0')
    expect(wrapper.find('#tab-display').attributes('tabindex')).toBe('-1')
    expect(hidden(wrapper, 'admin')).toBe(false)
    expect(hidden(wrapper, 'display')).toBe(true)
    expect(wrapper.find('#panel-admin h1').text()).toBe('Admin')
    expect(wrapper.find('.now-showing-bar').attributes('style')).toBeUndefined()
  })

  it('moves between tabs with the arrow, Home and End keys', async () => {
    const wrapper = await mountApp()
    const selected = () => wrapper.find('[role="tab"][aria-selected="true"]').text()

    await wrapper.find('#tab-display').trigger('keydown', { key: 'ArrowDown' })
    expect(selected()).toBe('Data sources')

    await wrapper.find('#tab-sources').trigger('keydown', { key: 'ArrowUp' })
    await wrapper.find('#tab-display').trigger('keydown', { key: 'ArrowUp' })
    expect(selected()).toBe('Admin')

    await wrapper.find('#tab-admin').trigger('keydown', { key: 'Home' })
    expect(selected()).toBe('Display')

    await wrapper.find('#tab-display').trigger('keydown', { key: 'End' })
    expect(selected()).toBe('Admin')
  })

  it('keeps what was typed when switching tabs and back', async () => {
    const wrapper = await mountApp()
    await wrapper.find('.text-form input').setValue('HODL')

    await wrapper.find('#tab-sources').trigger('click')
    await wrapper.find('#tab-display').trigger('click')

    expect(wrapper.find('.text-form input').element).toHaveProperty('value', 'HODL')
  })

  it('loads the data sources once, not each time their tab opens', async () => {
    const wrapper = await mountApp()

    await wrapper.find('#tab-sources').trigger('click')
    await wrapper.find('#tab-display').trigger('click')
    await wrapper.find('#tab-sources').trigger('click')
    await flushPromises()

    expect(dataSourceApi.listDataSources).toHaveBeenCalledOnce()
  })

  it('shows no tabs until the limits arrive', async () => {
    vi.mocked(capabilitiesApi.getCapabilities).mockReturnValue(new Promise(() => {}))

    const wrapper = await mountApp()

    expect(wrapper.find('[role="tablist"]').exists()).toBe(false)
    expect(wrapper.find('.theme-toggle').exists()).toBe(true)
  })
})

describe('Theme', () => {
  const systemPrefersLight = (light: boolean) =>
    vi.stubGlobal('matchMedia', (query: string) => ({ matches: light && query.includes('light'), media: query }))

  beforeEach(() => localStorage.clear())
  afterEach(() => {
    localStorage.clear()
    vi.unstubAllGlobals()
    delete document.documentElement.dataset.theme
  })

  it('follows a light system setting until a theme is picked', async () => {
    systemPrefersLight(true)

    await mountApp()

    expect(document.documentElement.dataset.theme).toBe('light')
    expect(localStorage.getItem('blockpilot.theme')).toBeNull()
  })

  it('starts dark and remembers a switch to light', async () => {
    systemPrefersLight(false)

    const wrapper = await mountApp()
    expect(document.documentElement.dataset.theme).toBe('dark')
    expect(wrapper.find('.theme-toggle').text()).toContain('Light mode')

    await wrapper.find('.theme-toggle').trigger('click')

    expect(document.documentElement.dataset.theme).toBe('light')
    expect(wrapper.find('.theme-toggle').text()).toContain('Dark mode')
    expect(localStorage.getItem('blockpilot.theme')).toBe('light')
  })

  it('opens in the theme chosen last time', async () => {
    systemPrefersLight(false)
    localStorage.setItem('blockpilot.theme', 'light')

    await mountApp()

    expect(document.documentElement.dataset.theme).toBe('light')
  })
})
