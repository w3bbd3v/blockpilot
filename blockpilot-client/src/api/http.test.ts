import { describe, it, expect, vi, beforeEach } from 'vitest'
import { getJson, postJson, ensureOk, ServerUnreachableError, BlockClockBusyError } from './http'

const UNREACHABLE = "Can't reach the BlockPilot server. Make sure it's running, then try again."

describe('postJson', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('POSTs the body as JSON and returns the response', async () => {
    const ok = new Response(null, { status: 204 })
    vi.mocked(fetch).mockResolvedValue(ok)

    await expect(postJson('/api/x', { a: 1 })).resolves.toBe(ok)
    expect(fetch).toHaveBeenCalledWith('/api/x', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ a: 1 }),
    })
  })

  it('reports the server as unreachable when the dev proxy answers 502', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response('', { status: 502, headers: { 'Content-Type': 'text/plain' } }))

    const error = await postJson('/api/x', {}).catch((e) => e)

    expect(error).toBeInstanceOf(ServerUnreachableError)
    expect(error.message).toBe(UNREACHABLE)
  })

  it.each([503, 504])('reports the server as unreachable on a %i without a JSON body', async (status) => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status }))

    await expect(postJson('/api/x', {})).rejects.toThrow(UNREACHABLE)
  })

  it('reports the server as unreachable when the request fails on the network', async () => {
    vi.mocked(fetch).mockRejectedValue(new TypeError('Failed to fetch'))

    await expect(postJson('/api/x', {})).rejects.toBeInstanceOf(ServerUnreachableError)
  })

  it("passes through the server's own JSON error responses", async () => {
    const serverError = new Response('{"message":"bad gateway upstream"}', {
      status: 502, headers: { 'Content-Type': 'application/json' },
    })
    vi.mocked(fetch).mockResolvedValue(serverError)

    await expect(postJson('/api/x', {})).resolves.toBe(serverError)
  })
})

describe('postJson without a body', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('sends a bare POST', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await postJson('/api/x')

    expect(fetch).toHaveBeenCalledWith('/api/x', { method: 'POST' })
  })
})

describe('getJson', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('GETs the url', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response('[]', { status: 200 }))

    await getJson('/api/x')

    expect(fetch).toHaveBeenCalledWith('/api/x')
  })

  it('reports the server as unreachable when the dev proxy answers 502', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response('', { status: 502, headers: { 'Content-Type': 'text/plain' } }))

    await expect(getJson('/api/x')).rejects.toBeInstanceOf(ServerUnreachableError)
  })
})

describe('ensureOk', () => {
  function json(body: unknown, status: number) {
    return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })
  }

  it('accepts a successful response', async () => {
    await expect(ensureOk(new Response(null, { status: 204 }), 'Failed')).resolves.toBeUndefined()
  })

  it('turns a 429 into BlockClockBusyError with the wait', async () => {
    const error = await ensureOk(json({ message: 'busy', retryAfterSeconds: 7 }, 429), 'Failed').catch((e) => e)

    expect(error).toBeInstanceOf(BlockClockBusyError)
    expect(error.retryAfterSeconds).toBe(7)
  })

  it("uses the server's message when it sends one", async () => {
    await expect(ensureOk(json({ message: 'Text must not be blank' }, 400), 'Failed to show text'))
      .rejects.toThrow('Text must not be blank')
  })

  it('falls back to the status code without a message', async () => {
    await expect(ensureOk(new Response(null, { status: 500 }), 'Failed to show text'))
      .rejects.toThrow('Failed to show text: 500')
  })
})
