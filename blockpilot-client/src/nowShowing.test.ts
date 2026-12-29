import { describe, it, expect } from 'vitest'
import { describeShowing, parseCell, parseCells } from './nowShowing'
import type { BlockClockStatus } from './api/displayApi'

const status = (overrides: Partial<BlockClockStatus>): BlockClockStatus => ({
  version: '1.2.3', showing: null, label: null, cells: [], error: false, menuActive: false, tags: [], ...overrides,
})

describe('parseCell', () => {
  it('reads characters, including a dot sharing the cell', () => {
    expect(parseCell('4')).toEqual({ kind: 'character', text: '4' })
    expect(parseCell('7.')).toEqual({ kind: 'character', text: '7.' })
  })

  it('reads spaces and empty cells as blank', () => {
    expect(parseCell(' ')).toEqual({ kind: 'blank' })
    expect(parseCell('')).toEqual({ kind: 'blank' })
  })

  it('reads a label pair as top over bottom', () => {
    expect(parseCell('/BTC/USD')).toEqual({ kind: 'pair', over: 'BTC', under: 'USD' })
  })

  it('reads over/under text with an empty under part', () => {
    expect(parseCell('/.90/')).toEqual({ kind: 'pair', over: '.90', under: '' })
  })

  it('reads images by name, with their label and picture', () => {
    expect(parseCell('=honey')).toEqual({ kind: 'image', name: 'honey', label: 'Honey badger', picture: expect.stringContaining('honey') })
    expect(parseCell('=yellow_1')).toEqual({ kind: 'image', name: 'yellow_1', label: 'Yellow 1', picture: expect.stringContaining('yellow_1') })
  })

  it('keeps an image we have no label or picture for by its name', () => {
    expect(parseCell('=moon')).toEqual({ kind: 'image', name: 'moon', label: 'moon', picture: undefined })
  })
})

describe('parseCells', () => {
  it('always gives seven cells', () => {
    expect(parseCells(['H', 'i'])).toHaveLength(7)
    expect(parseCells(['H', 'i'])[6]).toEqual({ kind: 'blank' })
  })
})

describe('describeShowing', () => {
  it('uses the label of the clock\'s own data', () => {
    expect(describeShowing(status({ showing: 'cm.markets.price', label: 'Market price of Bitcoin' })))
      .toBe('Market price of Bitcoin · firmware 1.2.3')
  })

  it('says when BlockPilot sent what is shown', () => {
    expect(describeShowing(status({ showing: 'static.api' }))).toBe('Sent from BlockPilot · firmware 1.2.3')
  })

  it('falls back to the tag without a label', () => {
    expect(describeShowing(status({ showing: 'coinbase.ETH-USD.spot', version: null }))).toBe('coinbase.ETH-USD.spot')
  })

  it('says when the clock\'s menu is open', () => {
    expect(describeShowing(status({ menuActive: true, showing: 'static.api' }))).toBe("The BlockClock's menu is open")
  })
})
