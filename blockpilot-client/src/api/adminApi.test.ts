import { describe, it, expect, vi, beforeEach } from 'vitest'
import { reboot, powerDown, pauseUpdates, resumeUpdates, setUpdateRate } from './adminApi'

describe('reboot', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/admin/reboot', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await reboot()

    expect(fetch).toHaveBeenCalledWith('/api/admin/reboot', { method: 'POST' })
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(reboot()).rejects.toThrow('Failed to reboot the BlockClock: 500')
  })
})

describe('pauseUpdates', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/admin/pause', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await pauseUpdates()

    expect(fetch).toHaveBeenCalledWith('/api/admin/pause', { method: 'POST' })
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(pauseUpdates()).rejects.toThrow('Failed to pause updates: 500')
  })
})

describe('resumeUpdates', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/admin/resume', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await resumeUpdates()

    expect(fetch).toHaveBeenCalledWith('/api/admin/resume', { method: 'POST' })
  })
})

describe('setUpdateRate', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs the rate to /api/admin/update-rate', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await setUpdateRate(15)

    expect(fetch).toHaveBeenCalledWith('/api/admin/update-rate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ rateMinutes: 15 }),
    })
  })

  it('shows the server\'s reason when the rate is rejected', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(
      JSON.stringify({ message: 'Update rate must be between 5 and 60 minutes' }),
      { status: 400, headers: { 'Content-Type': 'application/json' } },
    ))

    await expect(setUpdateRate(1)).rejects.toThrow('Update rate must be between 5 and 60 minutes')
  })
})

describe('powerDown', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs to /api/admin/powerdown', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await powerDown()

    expect(fetch).toHaveBeenCalledWith('/api/admin/powerdown', { method: 'POST' })
  })

  it('throws when response is not ok', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(powerDown()).rejects.toThrow('Failed to power down the BlockClock: 500')
  })
})
