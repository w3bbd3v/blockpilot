import { getJson, postJson, ensureOk } from './http'

export interface DataSource {
  id: string
  name: string
  url: string
  fieldPath: string
}

export async function listDataSources(): Promise<DataSource[]> {
  const response = await getJson('/api/data-sources')
  await ensureOk(response, 'Failed to fetch data sources')
  return response.json()
}

export async function createDataSource(name: string, url: string, fieldPath: string): Promise<DataSource> {
  const response = await postJson('/api/data-sources', { name, url, fieldPath })
  await ensureOk(response, 'Failed to create data source')
  return response.json()
}

export async function displayDataSource(id: string): Promise<void> {
  await ensureOk(await postJson(`/api/data-sources/${id}/display`), 'Failed to display data source')
}
