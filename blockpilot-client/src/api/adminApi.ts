import { getJson, postJson, ensureOk } from './http'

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

/** The BlockClock's firmware against the newest one Coinkite has published. */
export interface FirmwareCheck {
  /** What the BlockClock reports, or null if it didn't say. */
  installed: string | null
  latest: string
  /** When the newest version was published, e.g. "2024-12-11". */
  released: string
  updateAvailable: boolean
  changeLogUrl: string
}

export async function checkFirmware(): Promise<FirmwareCheck> {
  const response = await getJson('/api/admin/firmware')
  await ensureOk(response, 'Failed to check for firmware updates')
  return response.json()
}

export function describeFirmware({ installed, latest, released, updateAvailable }: FirmwareCheck): string {
  if (updateAvailable) {
    return `Firmware ${latest} is available (released ${released}); this BlockClock has ${installed}. `
      + "Install it from the BlockClock's System Settings page."
  }
  if (installed === null) {
    return `The newest firmware is ${latest} (released ${released}); the BlockClock didn't report its version.`
  }
  return `Firmware ${installed} is up to date (latest released ${released}).`
}
