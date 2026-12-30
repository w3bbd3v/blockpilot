import { describe, it, expect } from 'vitest'
import { MAX_DESCRIPTION, MAX_NOTE, tinyTextOrNull } from './tinyText'

describe('tinyText', () => {
  it('matches the server limits: 100 characters of description, one cell (16) of note', () => {
    expect(MAX_DESCRIPTION).toBe(100)
    expect(MAX_NOTE).toBe(16)
  })

  it('trims what is sent, and sends null for blank', () => {
    expect(tinyTextOrNull('  MOCK Share Price ')).toBe('MOCK Share Price')
    expect(tinyTextOrNull('   ')).toBeNull()
    expect(tinyTextOrNull('')).toBeNull()
  })
})
