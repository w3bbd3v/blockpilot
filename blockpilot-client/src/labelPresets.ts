import type { CentsStyle } from './api/dataSourceApi'

/**
 * Ready-made clock labels for a kind of data source. A preset fills in everything but the top label,
 * which is what changes from one source to the next, such as a stock symbol.
 */
export interface LabelPreset {
  id: string
  name: string
  bottomLabel: string
  currency: string
  cents: CentsStyle
  /** Placeholder for the top label the preset leaves to you. */
  topLabelHint: string
  /** The description to suggest once the top label is filled in. */
  describe?: (topLabel: string) => string
}

export const LABEL_PRESETS: readonly LabelPreset[] = [
  { id: 'stock', name: 'Stock share price', bottomLabel: 'SHR', currency: '$', cents: 'SMALL', topLabelHint: 'Symbol, e.g. MOCK',
    describe: (symbol) => `${symbol} Share Price` },
]

export interface PresetFields {
  bottomLabel: string
  currency: string
  cents: CentsStyle
}

/** The preset the form's labels already match, so the choice follows edits made by hand. */
export function matchingPreset({ bottomLabel, currency, cents }: PresetFields): LabelPreset | undefined {
  return LABEL_PRESETS.find((preset) =>
    preset.bottomLabel === bottomLabel.trim().toUpperCase() && preset.currency === currency.trim() && preset.cents === cents)
}

/** The labels a preset sets; with no preset, the labels it would have set are cleared. */
export function presetFields(preset: LabelPreset | undefined): PresetFields {
  return preset
    ? { bottomLabel: preset.bottomLabel, currency: preset.currency, cents: preset.cents }
    : { bottomLabel: '', currency: '', cents: 'TRIM' }
}

/** The description a matching preset suggests for these labels, or '' when there's none to suggest. */
export function suggestedDescription(fields: PresetFields & { topLabel: string }): string {
  const symbol = fields.topLabel.trim().toUpperCase()
  const describe = matchingPreset(fields)?.describe
  return describe && symbol ? describe(symbol) : ''
}
