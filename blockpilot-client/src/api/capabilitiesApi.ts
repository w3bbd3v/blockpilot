import { getJson, ensureOk } from './http'

/** What the BlockClock can show and accept, as the server enforces it (GET /api/capabilities). */
export interface Capabilities {
  /** Cells across the display. */
  cells: number
  /** How often the clock may refresh its own data. */
  updateRate: { minMinutes: number, maxMinutes: number }
  /** The built-in images, in the order to offer them. */
  images: { name: string, label: string }[]
  /** Longest top or bottom label of a pair. */
  pairLabelMaxLength: number
  /** Length of a currency symbol. */
  currencyLength: number
  /** How much of the description the clock fits over each cell. */
  descriptionCharsPerCell: number
  /** Longest note. */
  noteMaxLength: number
}

export async function getCapabilities(): Promise<Capabilities> {
  const response = await getJson('/api/capabilities')
  await ensureOk(response, "Failed to read what the BlockClock can show")
  return response.json()
}
