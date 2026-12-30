import { describe, it, expect } from 'vitest'
import { MAX_DESCRIPTION, MAX_NOTE, descriptionCutOffAfter, descriptionLines, tinyTextOrNull } from './tinyText'

/** Eight lines on the clock, one more than it has cells: the rhyme's last word would be lost. */
const TOO_LONG =
  'Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, the chip was born, and Unix paved the road'
/** The same rhyme in exactly seven lines. */
const FITS = 'Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, then Unix paved the road'

describe('tinyText', () => {
  it('limits the note to one cell, and the description to the most that could ever fit', () => {
    expect(MAX_NOTE).toBe(16)
    expect(MAX_DESCRIPTION).toBe(118)
  })

  it('trims what is sent, and sends null for blank', () => {
    expect(tinyTextOrNull('  MOCK Share Price ')).toBe('MOCK Share Price')
    expect(tinyTextOrNull('   ')).toBeNull()
    expect(tinyTextOrNull('')).toBeNull()
  })
})

describe('descriptionLines', () => {
  it('lays the description out as the clock does, 16 characters a cell, breaking between words', () => {
    expect(descriptionLines('Coinbase ETH-USD Spot')).toEqual(['Coinbase ETH-USD', 'Spot'])
    expect(descriptionLines(TOO_LONG)).toEqual([
      'Babbage dreamed', 'and Ada wrote,', 'Turing cracked', 'the code, ENIAC', 'hummed, the chip', 'was born, and',
      'Unix paved the', 'road',
    ])
    expect(descriptionLines(FITS)).toHaveLength(7)
  })

  it('has no lines without a description', () => {
    expect(descriptionLines(null)).toEqual([])
    expect(descriptionLines('  ')).toEqual([])
  })
})

describe('descriptionCutOffAfter', () => {
  it('names the last word the clock draws when the description runs past the seventh cell', () => {
    expect(descriptionCutOffAfter(TOO_LONG)).toBe('the')
  })

  it('is null when the description fits', () => {
    expect(descriptionCutOffAfter(FITS)).toBeNull()
    expect(descriptionCutOffAfter('x'.repeat(112))).toBeNull()
    expect(descriptionCutOffAfter(null)).toBeNull()
  })
})
