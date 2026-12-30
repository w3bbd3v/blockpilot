import type { Capabilities } from './api/capabilitiesApi'

/** The limits as the server serves them today (GET /api/capabilities), for tests. */
export const TEST_CAPABILITIES: Capabilities = {
  cells: 7,
  updateRate: { minMinutes: 5, maxMinutes: 60 },
  images: [
    { name: 'bitcoin', label: 'Bitcoin' },
    { name: 'litecoin', label: 'Litecoin' },
    { name: 'bar', label: 'Bar (divider)' },
    { name: 'od_wordmark', label: 'Opendime wordmark' },
    { name: 'register', label: 'Register' },
    { name: 'honey', label: 'Honey badger' },
    { name: 'yellow_stars', label: 'Yellow stars' },
    { name: 'yellow_1', label: 'Yellow 1' },
    { name: 'comma', label: 'Comma' },
    { name: 'dot', label: 'Dot' },
  ],
  pairLabelMaxLength: 4,
  currencyLength: 1,
  descriptionCharsPerCell: 16,
  noteMaxLength: 16,
}
