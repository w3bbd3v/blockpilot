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

/** The description and note, if any, are drawn in tiny type at the clock's top left and bottom right. */
export async function showText(text: string, description?: string | null, note?: string | null): Promise<void> {
  const body = { text, description: description || undefined, note: note || undefined }
  await ensureOk(await postJson('/api/display/text', body), 'Failed to show text')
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
  /** The clock's own data tags, in its programmed sequence, such as "cm.markets.price". */
  tags: string[]
  /** The tiny text along the top left (the device's tl_text), or null. */
  description: string | null
  /** The tiny text at the bottom right (the device's br_text), or null. */
  note: string | null
}

export async function getStatus(): Promise<BlockClockStatus> {
  const response = await getJson('/api/display/status')
  await ensureOk(response, "Failed to read what the BlockClock is showing")
  return response.json()
}

/** Shows one of the clock's own data tags; the server only picks tags the clock lists. */
export async function pickTag(tag: string): Promise<void> {
  await ensureOk(await postJson('/api/display/pick', { tag }), 'Failed to show the data tag')
}

/** Moves the clock on to the next data tag in its programmed sequence. */
export async function pickNext(): Promise<void> {
  await ensureOk(await postJson('/api/display/pick/next'), 'Failed to show the next data tag')
}

/** Redraws the clock's current data tag, such as after a failed pick left "-------" on the display. */
export async function redraw(): Promise<void> {
  await ensureOk(await postJson('/api/display/pick/redraw'), 'Failed to redraw the display')
}
