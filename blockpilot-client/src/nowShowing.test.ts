import { describe, it, expect } from 'vitest'
import { describeShowing, parseCell, parseCells, redrawnAfterText, visibleDescriptionLines, visibleNote, wrapDescription } from './nowShowing'
import type { BlockClockStatus } from './api/displayApi'
import { TEST_CAPABILITIES } from './testCapabilities'

const images = TEST_CAPABILITIES.images

const status = (overrides: Partial<BlockClockStatus>): BlockClockStatus => ({
  version: '1.2.3', showing: null, label: null, cells: [], error: false, menuActive: false, tags: [], description: null, note: null, ...overrides,
})

describe('parseCell', () => {
  it('reads characters, including a dot sharing the cell', () => {
    expect(parseCell('4', images)).toEqual({ kind: 'character', text: '4' })
    expect(parseCell('7.', images)).toEqual({ kind: 'character', text: '7.' })
  })

  it('reads spaces and empty cells as blank', () => {
    expect(parseCell(' ', images)).toEqual({ kind: 'blank' })
    expect(parseCell('', images)).toEqual({ kind: 'blank' })
  })

  it('reads a label pair as top over bottom', () => {
    expect(parseCell('/BTC/USD', images)).toEqual({ kind: 'pair', over: 'BTC', under: 'USD' })
  })

  it('reads over/under text with an empty under part', () => {
    expect(parseCell('/.90/', images)).toEqual({ kind: 'pair', over: '.90', under: '' })
  })

  it('reads images by name, with their label and picture', () => {
    expect(parseCell('=honey', images)).toEqual({ kind: 'image', name: 'honey', label: 'Honey badger', picture: expect.stringContaining('honey') })
    expect(parseCell('=yellow_1', images)).toEqual({ kind: 'image', name: 'yellow_1', label: 'Yellow 1', picture: expect.stringContaining('yellow_1') })
  })

  it('keeps an image we have no label or picture for by its name', () => {
    expect(parseCell('=moon', images)).toEqual({ kind: 'image', name: 'moon', label: 'moon', picture: undefined })
  })
})

describe('parseCells', () => {
  it('always gives seven cells', () => {
    expect(parseCells(['H', 'i'], TEST_CAPABILITIES)).toHaveLength(7)
    expect(parseCells(['H', 'i'], TEST_CAPABILITIES)[6]).toEqual({ kind: 'blank' })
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

describe('wrapDescription', () => {
  it('wraps between words, 16 characters over each cell, as the clock does', () => {
    expect(wrapDescription('Coinbase ETH-USD Spot', TEST_CAPABILITIES)).toEqual(['Coinbase ETH-USD', 'Spot'])
    expect(wrapDescription('MOCK Share Price on a much longer line', TEST_CAPABILITIES)).toEqual(['MOCK Share Price', 'on a much longer', 'line'])
  })

  it('cuts a word too long for one cell', () => {
    expect(wrapDescription('Supercalifragilisticexpialidocious', TEST_CAPABILITIES)).toEqual(['Supercalifragili', 'sticexpialidocio', 'us'])
  })

  it('drops whatever runs past the seventh cell', () => {
    const lines = wrapDescription('word '.repeat(40), TEST_CAPABILITIES)
    expect(lines).toHaveLength(7)
    expect(lines[6]).toBe('word word word')
  })

  it('has no lines without a description', () => {
    expect(wrapDescription(null, TEST_CAPABILITIES)).toEqual([])
    expect(wrapDescription('   ', TEST_CAPABILITIES)).toEqual([])
  })
})

describe('visibleNote', () => {
  const sevenCells = (last: string) => ['/MOCK/SHR', '$', '1', '5', '7', ' ', last]

  it('shows the note under a blank or a character in the last cell', () => {
    expect(visibleNote(status({ note: 'Close', cells: sevenCells(' ') }), TEST_CAPABILITIES)).toBe('Close')
    expect(visibleNote(status({ note: 'Close', cells: ['1', '2', '3', '4', '5', '6', '7'] }), TEST_CAPABILITIES)).toBe('Close')
  })

  it('drops the note when small cents have redrawn the last cell, though status still reports it', () => {
    expect(visibleNote(status({ note: 'Close', cells: sevenCells('/.43/') }), TEST_CAPABILITIES)).toBeNull()
  })

  it('shows the note when the reply has fewer than seven cells, since the last cell is then blank', () => {
    expect(visibleNote(status({ note: 'Close', cells: ['H', 'i'] }), TEST_CAPABILITIES)).toBe('Close')
  })

  it('drops the note under an image drawn into the last cell', () => {
    expect(visibleNote(status({ note: 'Close', cells: sevenCells('=honey') }), TEST_CAPABILITIES)).toBeNull()
  })

  it('has no note when the clock reports none', () => {
    expect(visibleNote(status({ note: null, cells: sevenCells(' ') }), TEST_CAPABILITIES)).toBeNull()
  })
})

describe('redrawnAfterText', () => {
  it('counts every image cell, since images are drawn after the text', () => {
    expect(redrawnAfterText(parseCell('=bitcoin', images), 0)).toBe(true)
    expect(redrawnAfterText(parseCell('=honey', images), 4)).toBe(true)
  })

  it('counts over/under text after the first cell, but not the pair label drawn with the text', () => {
    expect(redrawnAfterText(parseCell('/.43/', images), 6)).toBe(true)
    expect(redrawnAfterText(parseCell('/MOCK/SHR', images), 0)).toBe(false)
  })

  it('leaves characters and blanks alone', () => {
    expect(redrawnAfterText(parseCell('4', images), 2)).toBe(false)
    expect(redrawnAfterText(parseCell(' ', images), 6)).toBe(false)
  })
})

describe('visibleDescriptionLines', () => {
  it('drops the description over images drawn after the text, keeping the rest', () => {
    const bitcoinPrice = status({
      description: 'Market price of Bitcoin', cells: ['=bitcoin', '=litecoin', '4', '8', '2', '7', '0'],
    })
    expect(visibleDescriptionLines(bitcoinPrice, TEST_CAPABILITIES)).toEqual(['', ''])

    const oneImage = status({ description: 'MOCK Share Price on a much longer line', cells: ['/MOCK/SHR', '=honey', '5', '7', ' ', ' ', ' '] })
    expect(visibleDescriptionLines(oneImage, TEST_CAPABILITIES)).toEqual(['MOCK Share Price', '', 'line'])
  })

  it('keeps the description over the pair label, which is drawn with the text', () => {
    const price = status({ description: 'MOCK Share Price', cells: ['/MOCK/SHR', '$', '1', '5', '7', ' ', ' '] })
    expect(visibleDescriptionLines(price, TEST_CAPABILITIES)).toEqual(['MOCK Share Price'])
  })
})
