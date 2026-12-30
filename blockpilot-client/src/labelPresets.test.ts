import { describe, it, expect } from 'vitest'
import { LABEL_PRESETS, matchingPreset, presetFields, suggestedDescription } from './labelPresets'

const stock = LABEL_PRESETS.find((preset) => preset.id === 'stock')!

describe('label presets', () => {
  it('has a stock share price preset: SHR under the symbol, dollars, small cents', () => {
    expect(presetFields(stock)).toEqual({ bottomLabel: 'SHR', currency: '$', cents: 'SMALL' })
    expect(stock.topLabelHint).toBe('Symbol, e.g. MOCK')
  })

  it('fits every preset on the clock: labels of 1 to 4 letters or digits, one-character currency', () => {
    for (const preset of LABEL_PRESETS) {
      expect(preset.bottomLabel).toMatch(/^[A-Z0-9]{1,4}$/)
      expect(preset.currency).toHaveLength(1)
    }
  })

  it('recognises labels that match a preset, ignoring case and spaces', () => {
    expect(matchingPreset({ bottomLabel: ' shr ', currency: '$', cents: 'SMALL' })).toBe(stock)
  })

  it('matches no preset once a label differs', () => {
    expect(matchingPreset({ bottomLabel: 'SHR', currency: '$', cents: 'ALWAYS' })).toBeUndefined()
    expect(matchingPreset({ bottomLabel: 'USD', currency: '$', cents: 'SMALL' })).toBeUndefined()
    expect(matchingPreset({ bottomLabel: '', currency: '', cents: 'TRIM' })).toBeUndefined()
  })

  it('clears the preset labels when no preset is chosen', () => {
    expect(presetFields(undefined)).toEqual({ bottomLabel: '', currency: '', cents: 'TRIM' })
  })

  it('suggests "SYMBOL Share Price" for a stock once the symbol is typed', () => {
    const stockLabels = { ...presetFields(stock), topLabel: ' mock ' }
    expect(suggestedDescription(stockLabels)).toBe('MOCK Share Price')
    expect(suggestedDescription({ ...stockLabels, topLabel: '' })).toBe('')
  })

  it('suggests no description without a matching preset', () => {
    expect(suggestedDescription({ topLabel: 'MOCK', bottomLabel: 'USD', currency: '$', cents: 'SMALL' })).toBe('')
  })
})
