import { describe, it, expect } from 'vitest'
import { countCells, fitToCells } from './displayCells'

describe('countCells', () => {
  it('counts one cell per character', () => {
    expect(countCells('A pear')).toBe(6)
  })

  it('draws a period in the cell before it', () => {
    expect(countCells('$157.05')).toBe(6)
    expect(countCells('1234.567')).toBe(7)
  })

  it('gives a period its own cell at the start or after another period', () => {
    expect(countCells('.5')).toBe(2)
    expect(countCells('1..2')).toBe(3)
  })
})

describe('fitToCells', () => {
  it('leaves text that fits unchanged', () => {
    expect(fitToCells('1234.567', 7)).toBe('1234.567')
  })

  it('cuts text after the last cell', () => {
    expect(fitToCells('HODL HODL', 7)).toBe('HODL HO')
  })

  it('keeps a period that shares the last cell', () => {
    expect(fitToCells('1234567.89', 7)).toBe('1234567.')
  })
})
