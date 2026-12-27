import { postJson, ensureOk } from './http'

export async function reboot(): Promise<void> {
  await ensureOk(await postJson('/api/admin/reboot'), 'Failed to reboot the BlockClock')
}

/** There is no power-up API: the BlockClock must then be switched on by hand. */
export async function powerDown(): Promise<void> {
  await ensureOk(await postJson('/api/admin/powerdown'), 'Failed to power down the BlockClock')
}

export async function pauseUpdates(): Promise<void> {
  await ensureOk(await postJson('/api/admin/pause'), 'Failed to pause updates')
}

export async function resumeUpdates(): Promise<void> {
  await ensureOk(await postJson('/api/admin/resume'), 'Failed to resume updates')
}

export async function setUpdateRate(rateMinutes: number): Promise<void> {
  await ensureOk(await postJson('/api/admin/update-rate', { rateMinutes }), 'Failed to set the update rate')
}
