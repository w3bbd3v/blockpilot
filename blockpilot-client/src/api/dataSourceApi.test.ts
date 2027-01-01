import { describe, it, expect, vi, beforeEach } from 'vitest'
import {
  listDataSources, createDataSource, updateDataSource, deleteDataSource, displayDataSource, describeFormat,
} from './dataSourceApi'
import { BlockClockBusyError, ServerUnreachableError } from './http'

const source = { id: '1', name: 'MOCK Share Price', url: 'https://example.com', fieldPath: 'MOCK.usd', display: {} }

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
      display: { topLabel: 'MOCK', bottomLabel: 'USD', currency: '$', cents: 'ALWAYS' as const },
    }

    await expect(createDataSource(newSource)).resolves.toEqual(source)
    expect(fetch).toHaveBeenCalledWith('/api/data-sources', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(newSource),
    })
  })

  it('PUTs the changes to a data source and returns it', async () => {
    vi.mocked(fetch).mockResolvedValue(jsonResponse(source))
    const { id, ...changes } = source

    await expect(updateDataSource(id, changes)).resolves.toEqual(source)
    expect(fetch).toHaveBeenCalledWith('/api/data-sources/1', {
      method: 'PUT',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(changes),
    })
  })

  it('DELETEs a data source', async () => {
    vi.mocked(fetch).mockResolvedValue(new Response(null, { status: 204 }))

    await deleteDataSource('1')

    expect(fetch).toHaveBeenCalledWith('/api/data-sources/1', { method: 'DELETE' })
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

describe('describeFormat', () => {
  it('summarises the pair, currency and cents', () => {
    expect(describeFormat({ topLabel: 'MOCK', bottomLabel: 'USD', currency: '$', cents: 'SMALL' })).toBe('MOCK/USD $ · small cents')
  })

  it('summarises the pair alone with its cents', () => {
    expect(describeFormat({ topLabel: 'MOCK', bottomLabel: 'USD', cents: 'ALWAYS' })).toBe('MOCK/USD · always cents')
  })

  it('shows a single top label', () => {
    expect(describeFormat({ topLabel: 'MOCK', bottomLabel: null, cents: 'TRIM' })).toBe('MOCK · cents when not zero')
  })

  it('shows just the cents without labels', () => {
    expect(describeFormat({ cents: 'SMALL' })).toBe('small cents')
  })

  it('treats a source saved without cents as the server default', () => {
    expect(describeFormat({})).toBe('cents when not zero')
  })
})
