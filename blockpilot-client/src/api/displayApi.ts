import { getJson, postJson, ensureOk } from './http'
import type { BlockClockImageName } from '../blockClockImages'

export async function setColor(rgbHex: string): Promise<void> {
  await ensureOk(await postJson('/api/display/color', { color: rgbHex }), 'Failed to set color')
}

/** Resolves to false when "Flash Lights When Changing" is Off on the BlockClock, so nothing flashed. */
export async function flashLights(): Promise<boolean> {
  const response = await postJson('/api/display/flash')
  await ensureOk(response, 'Failed to flash the lights')
  const { flashed } = await response.json()
  return flashed
}

export async function showText(text: string): Promise<void> {
  await ensureOk(await postJson('/api/display/text', { text }), 'Failed to show text')
}

/** Positions run from 0 (far left) to 6 (far right). */
export async function showImage(position: number, image: BlockClockImageName): Promise<void> {
  await ensureOk(await postJson('/api/display/image', { position, image }), 'Failed to show the image')
}

/** What the BlockClock says it's showing; see nowShowing.ts for how cells are written. */
export interface BlockClockStatus {
  version: string | null
  /** The clock's own data tag on screen, or "static.api" for something BlockPilot sent. */
  showing: string | null
  label: string | null
  cells: string[]
  error: boolean
  menuActive: boolean
}

export async function getStatus(): Promise<BlockClockStatus> {
  const response = await getJson('/api/display/status')
  await ensureOk(response, "Failed to read what the BlockClock is showing")
  return response.json()
}
