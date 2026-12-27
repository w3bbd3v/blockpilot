import { postJson, ensureOk } from './http'

export async function reboot(): Promise<void> {
  await ensureOk(await postJson('/api/admin/reboot'), 'Failed to reboot the BlockClock')
}

export async function pauseUpdates(): Promise<void> {
  await ensureOk(await postJson('/api/admin/pause'), 'Failed to pause updates')
}

export async function resumeUpdates(rateMinutes: number): Promise<void> {
  await ensureOk(await postJson('/api/admin/resume', { rateMinutes }), 'Failed to resume updates')
}
