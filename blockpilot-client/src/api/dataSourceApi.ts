import { getJson, postJson, ensureOk } from './http'

/**
 * How a number's cents are shown: TRIM drops trailing zeros (157.1), ALWAYS keeps two decimals
 * (157.10), SMALL draws them small in the last cell, like the BlockClock's own prices.
 */
export type CentsStyle = 'TRIM' | 'ALWAYS' | 'SMALL'

export interface DataSourceLabels {
  topLabel?: string | null
  bottomLabel?: string | null
  currency?: string | null
}

export interface DataSource extends DataSourceLabels {
  id: string
  name: string
  url: string
  fieldPath: string
  cents?: CentsStyle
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

export async function displayDataSource(id: string): Promise<void> {
  await ensureOk(await postJson(`/api/data-sources/${id}/display`), 'Failed to display data source')
}

export function describeLabels({ topLabel, bottomLabel, currency }: DataSourceLabels): string {
  const pair = [topLabel, bottomLabel].filter(Boolean).join('/')
  return [pair, currency].filter(Boolean).join(' ')
}
