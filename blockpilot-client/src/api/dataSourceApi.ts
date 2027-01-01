import { getJson, postJson, putJson, deleteResource, ensureOk } from './http'

/**
 * How a number's cents are shown: TRIM drops trailing zeros (157.1), ALWAYS keeps two decimals
 * (157.10), SMALL draws them small in the last cell, like the BlockClock's own prices.
 */
export type CentsStyle = 'TRIM' | 'ALWAYS' | 'SMALL'

/** Each cents style's choice in the form and its short summary in the list of sources. */
export const CENTS_STYLES: readonly { value: CentsStyle, label: string, summary: string }[] = [
  { value: 'TRIM', label: 'Only when not zero (157.1)', summary: 'cents when not zero' },
  { value: 'ALWAYS', label: 'Always (157.10)', summary: 'always cents' },
  { value: 'SMALL', label: "Small in the last cell, like the clock's own prices", summary: 'small cents' },
]

/** How a data source's value is shown on the BlockClock; sent and received as its "display". */
export interface DisplaySettings {
  topLabel?: string | null
  bottomLabel?: string | null
  /** Tiny text along the top left of the clock, such as "MOCK Share Price". */
  description?: string | null
  /** Tiny text at the bottom right of the clock, such as "Close". */
  note?: string | null
  currency?: string | null
  cents?: CentsStyle
}

export interface DataSource {
  id: string
  name: string
  url: string
  fieldPath: string
  display: DisplaySettings
}

export type NewDataSource = Omit<DataSource, 'id'>

export async function listDataSources(): Promise<DataSource[]> {
  const response = await getJson('/api/data-sources')
  await ensureOk(response, 'Failed to fetch data sources')
  return response.json()
}

export async function createDataSource(source: NewDataSource): Promise<DataSource> {
  const response = await postJson('/api/data-sources', source)
  await ensureOk(response, 'Failed to create data source')
  return response.json()
}

export async function updateDataSource(id: string, source: NewDataSource): Promise<DataSource> {
  const response = await putJson(`/api/data-sources/${id}`, source)
  await ensureOk(response, 'Failed to update data source')
  return response.json()
}

export async function deleteDataSource(id: string): Promise<void> {
  await ensureOk(await deleteResource(`/api/data-sources/${id}`), 'Failed to delete data source')
}

export async function displayDataSource(id: string): Promise<void> {
  await ensureOk(await postJson(`/api/data-sources/${id}/display`), 'Failed to display data source')
}

/** A one-line summary such as "MOCK/USD $ · small cents". Sources saved without cents use the server's TRIM. */
export function describeFormat({ topLabel, bottomLabel, currency, cents = 'TRIM' }: DisplaySettings): string {
  const pair = [topLabel, bottomLabel].filter(Boolean).join('/')
  const labels = [pair, currency].filter(Boolean).join(' ')
  const centsSummary = CENTS_STYLES.find((style) => style.value === cents)!.summary
  return [labels, centsSummary].filter(Boolean).join(' · ')
}
