import { describe, it, expect, vi, beforeEach } from 'vitest'
import { reboot, pauseUpdates } from './adminApi'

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
