import { getJson, postJson, ensureOk } from './http'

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
  showCents?: boolean
  /** Cents drawn small at the top of the last cell, like the BlockClock's own prices. */
  smallCents?: boolean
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
