import { describe, it, expect } from 'vitest'
import { descriptionCutOffAfter, descriptionLines, maxDescriptionLength, tinyTextOrNull } from './tinyText'
import { TEST_CAPABILITIES } from './testCapabilities'

/** Eight lines on the clock, one more than it has cells: the rhyme's last word would be lost. */
const TOO_LONG =
  'Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, the chip was born, and Unix paved the road'
/** The same rhyme in exactly seven lines. */
const FITS = 'Babbage dreamed and Ada wrote, Turing cracked the code, ENIAC hummed, then Unix paved the road'

describe('tinyText', () => {
  it('allows a description up to the most that could ever fit: every cell full, and the spaces between', () => {
    expect(maxDescriptionLength(TEST_CAPABILITIES)).toBe(118)
    expect(maxDescriptionLength({ cells: 3, descriptionCharsPerCell: 10 })).toBe(32)
  })

  it('trims what is sent, and sends null for blank', () => {
    expect(tinyTextOrNull('  MOCK Share Price ')).toBe('MOCK Share Price')
    expect(tinyTextOrNull('   ')).toBeNull()
    expect(tinyTextOrNull('')).toBeNull()
  })
})

describe('descriptionLines', () => {
  it('lays the description out as the clock does, 16 characters a cell, breaking between words', () => {
    expect(descriptionLines('Coinbase ETH-USD Spot', 16)).toEqual(['Coinbase ETH-USD', 'Spot'])
    expect(descriptionLines(TOO_LONG, 16)).toEqual([
      'Babbage dreamed', 'and Ada wrote,', 'Turing cracked', 'the code, ENIAC', 'hummed, the chip', 'was born, and',
      'Unix paved the', 'road',
    ])
    expect(descriptionLines(FITS, 16)).toHaveLength(7)
  })

  it('has no lines without a description', () => {
    expect(descriptionLines(null, 16)).toEqual([])
    expect(descriptionLines('  ', 16)).toEqual([])
  })
})

describe('descriptionCutOffAfter', () => {
  it('names the last word the clock draws when the description runs past the seventh cell', () => {
    expect(descriptionCutOffAfter(TOO_LONG, TEST_CAPABILITIES)).toBe('the')
  })

  it('is null when the description fits', () => {
    expect(descriptionCutOffAfter(FITS, TEST_CAPABILITIES)).toBeNull()
    expect(descriptionCutOffAfter('x'.repeat(112), TEST_CAPABILITIES)).toBeNull()
    expect(descriptionCutOffAfter(null, TEST_CAPABILITIES)).toBeNull()
  })
})
