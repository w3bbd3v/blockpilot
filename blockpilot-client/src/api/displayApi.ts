import { postJson, ensureOk } from './http'

export async function setColor(rgbHex: string): Promise<void> {
  await ensureOk(await postJson('/api/display/color', { color: rgbHex }), 'Failed to set color')
}

export async function showText(text: string): Promise<void> {
  await ensureOk(await postJson('/api/display/text', { text }), 'Failed to show text')
}
