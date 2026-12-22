import { describe, it, expect, vi, beforeEach } from 'vitest'
import { setColor, showText } from './displayApi'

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

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 400 }))

    await expect(showText('HODL')).rejects.toThrow('Failed to show text: 400')
  })
})
