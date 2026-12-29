import { describe, it, expect, vi, beforeEach } from 'vitest'
import { listDataSources, createDataSource, displayDataSource, describeLabels } from './dataSourceApi'
import { BlockClockBusyError, ServerUnreachableError } from './http'

const source = { id: '1', name: 'MOCK Share Price', url: 'https://example.com', fieldPath: 'MOCK.usd' }

function jsonResponse(body: unknown, status = 200) {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': 'application/json' } })
}

describe('dataSourceApi', () => {
  beforeEach(() => {
    vi.stubGlobal('fetch', vi.fn())
  })

  it('lists data sources', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse([source]))

    await expect(listDataSources()).resolves.toEqual([source])
    expect(fetch).toHaveBeenCalledWith('/api/data-sources')
  })

  it('POSTs a new data source and returns it', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse(source, 201))

    const newSource = {
      name: 'MOCK Share Price', url: 'https://example.com', fieldPath: 'MOCK.usd',
      topLabel: 'MOCK', bottomLabel: 'USD', currency: '$', cents: 'ALWAYS' as const,
    }

    await expect(createDataSource(newSource)).resolves.toEqual(source)
    expect(fetch).toHaveBeenCalledWith('/api/data-sources', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(newSource),
    })
  })

  it('POSTs to the display endpoint for the source id', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await displayDataSource('1')

    expect(fetch).toHaveBeenCalledWith('/api/data-sources/1/display', { method: 'POST' })
  })

  it('uses the server error message when one is returned', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: 'Field path not found in response: bitcoin.eur' }, 422))

    await expect(displayDataSource('1')).rejects.toThrow('Field path not found in response: bitcoin.eur')
  })

  it('throws BlockClockBusyError when displaying hits the BlockClock rate limit', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse({ message: 'busy', retryAfterSeconds: 42 }, 429))

    const error = await displayDataSource('1').catch((e) => e)

    expect(error).toBeInstanceOf(BlockClockBusyError)
    expect(error.retryAfterSeconds).toBe(42)
  })

  it('explains when the server is not running', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response('', { status: 502, headers: { 'Content-Type': 'text/plain' } }))

    await expect(listDataSources()).rejects.toBeInstanceOf(ServerUnreachableError)
  })

  it('falls back to the status code when the error body is empty', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 500 }))

    await expect(listDataSources()).rejects.toThrow('Failed to fetch data sources: 500')
  })
})

describe('describeLabels', () => {
  it('summarises the pair and currency', () => {
    expect(describeLabels({ topLabel: 'MOCK', bottomLabel: 'USD', currency: '$' })).toBe('MOCK/USD $')
  })

  it('summarises the pair alone', () => {
    expect(describeLabels({ topLabel: 'MOCK', bottomLabel: 'USD' })).toBe('MOCK/USD')
  })

  it('shows a single top label', () => {
    expect(describeLabels({ topLabel: 'MOCK', bottomLabel: null })).toBe('MOCK')
  })

  it('is empty without labels', () => {
    expect(describeLabels({})).toBe('')
  })
})
