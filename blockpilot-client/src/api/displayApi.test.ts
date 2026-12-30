import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setColor, flashLights, showText, showImage, getStatus, pickTag, pickNext, redraw } from './displayApi'
import { BlockClockBusyError, busyMessage } from './http'

function jsonResponse(body: unknown, status: number) {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })
}

describe('setColor', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/display/color with the hex color', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 200 }))

    await setColor('FF0000')

    expect(fetch).toHaveBeenCalledWith('/api/display/color', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ color: 'FF0000' }),
    })
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(setColor('FF0000')).rejects.toThrow('Failed to set color: 500')
  })

  it('throws BlockClockBusyError when the BlockClock is rate limiting', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: 'busy', retryAfterSeconds: 51 }, 429))

    const error = await setColor('FF0000').catch((e) => e)

    expect(error).toBeInstanceOf(BlockClockBusyError)
    expect(error.retryAfterSeconds).toBe(51)
    expect(error.message).toBe('The BlockClock is busy. Try again in 51 seconds.')
  })
})

describe('showText', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/display/text with the text', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await showText('HODL')

    expect(fetch).toHaveBeenCalledWith('/api/display/text', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ text: 'HODL' }),
    })
  })

  it('sends a description and note along with the text, and leaves out empty ones', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await showText('HODL', 'Hold on for dear life', 'Since 2013')
    await showText('HODL', '', '')

    expect(vi.mocked(fetch).mock.calls[0][1]?.body)
      .toBe(JSON.stringify({ text: 'HODL', description: 'Hold on for dear life', note: 'Since 2013' }))
    expect(vi.mocked(fetch).mock.calls[1][1]?.body).toBe(JSON.stringify({ text: 'HODL' }))
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 400 }))

    await expect(showText('HODL')).rejects.toThrow('Failed to show text: 400')
  })

  it('keeps a real server error distinct from rate limiting', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    const error = await showText('HODL').catch((e) => e)

    expect(error).not.toBeInstanceOf(BlockClockBusyError)
    expect(error.message).toBe('Failed to show text: 500')
  })

  it('reports an unknown wait when the response has none', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 429 }))

    const error = await showText('HODL').catch((e) => e)

    expect(error.retryAfterSeconds).toBeNull()
    expect(error.message).toBe('The BlockClock is busy. Try again in a moment.')
  })
})

describe('when the server is not running', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('setColor explains that the server cannot be reached', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response('', { status: 502, headers: { 'Content-Type': 'text/plain' } }))

    await expect(setColor('FF0000')).rejects.toThrow("Can't reach the BlockPilot server. Make sure it's running, then try again.")
  })

  it('showText explains that the server cannot be reached', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response('', { status: 502, headers: { 'Content-Type': 'text/plain' } }))

    await expect(showText('HODL')).rejects.toThrow("Can't reach the BlockPilot server. Make sure it's running, then try again.")
  })
})

describe('busyMessage', () => {
  it('uses the singular for one second', () => {
    expect(busyMessage(1)).toBe('The BlockClock is busy. Try again in 1 second.')
  })
})

describe('flashLights', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/display/flash and reports that the lights flashed', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ flashed: true }, 200))

    await expect(flashLights()).resolves.toBe(true)
    expect(fetch).toHaveBeenCalledWith('/api/display/flash', { method: 'POST' })
  })

  it('reports when flashing is turned off on the BlockClock', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ flashed: false }, 200))

    await expect(flashLights()).resolves.toBe(false)
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(flashLights()).rejects.toThrow('Failed to flash the lights: 500')
  })
})

describe('showImage', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs the position and image to /api/display/image', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await showImage(3, 'bitcoin')

    expect(fetch).toHaveBeenCalledWith('/api/display/image', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ position: 3, image: 'bitcoin' }),
    })
  })

  it('throws BlockClockBusyError when the BlockClock is rate limiting', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: 'busy', retryAfterSeconds: 40 }, 429))

    await expect(showImage(3, 'bitcoin')).rejects.toBeInstanceOf(BlockClockBusyError)
  })
})

describe('getStatus', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('GETs what the BlockClock is showing', async () => {
    const status = { version: '1.2.3', showing: 'static.api', label: null, cells: ['H', 'i'], error: false, menuActive: false,
      tags: ['cm.markets.price'], description: 'Hi there', note: 'Close' }
    vi.mocked(fetch).mockResolvedValue(jsonResponse(status, 200))

    await expect(getStatus()).resolves.toEqual(status)
    expect(fetch).toHaveBeenCalledWith('/api/display/status')
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(getStatus()).rejects.toThrow("Failed to read what the BlockClock is showing: 500")
  })
})

describe('picking the clock\'s own data', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs the tag to /api/display/pick', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await pickTag('coinbase.ETH-USD.spot')

    expect(fetch).toHaveBeenCalledWith('/api/display/pick', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ tag: 'coinbase.ETH-USD.spot' }),
    })
  })

  it('reports why a tag was refused', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: "The BlockClock doesn't list the data tag x.y" }, 400))

    await expect(pickTag('x.y')).rejects.toThrow("The BlockClock doesn't list the data tag x.y")
  })

  it('POSTs to /api/display/pick/next', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await pickNext()

    expect(vi.mocked(fetch).mock.calls[0][0]).toBe('/api/display/pick/next')
  })

  it('POSTs to /api/display/pick/redraw', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await redraw()

    expect(vi.mocked(fetch).mock.calls[0][0]).toBe('/api/display/pick/redraw')
  })

  it('throws BlockClockBusyError when the display is rate limited', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: 'busy', retryAfterSeconds: 42 }, 429))

    await expect(pickNext()).rejects.toBeInstanceOf(BlockClockBusyError)
  })
})
