export class BlockClockBusyError extends Error {
  readonly retryAfterSeconds: number | null

  constructor(retryAfterSeconds: number | null) {
    super(busyMessage(retryAfterSeconds))
    this.name = 'BlockClockBusyError'
    this.retryAfterSeconds = retryAfterSeconds
  }
}

export function busyMessage(seconds: number | null): string {
  if (seconds === null) return 'The BlockClock is busy. Try again in a moment.'
  return `The BlockClock is busy. Try again in ${seconds} ${seconds === 1 ? 'second' : 'seconds'}.`
}

async function retryAfterSeconds(response: Response): Promise<number | null> {
  try {
    const body = await response.json()
    return typeof body?.retryAfterSeconds === 'number' ? body.retryAfterSeconds : null
  } catch {
    return null
  }
}

async function ensureOk(response: Response, failure: string): Promise<void> {
  if (response.ok) return
  if (response.status === 429) throw new BlockClockBusyError(await retryAfterSeconds(response))
  throw new Error(`${failure}: ${response.status}`)
}

export async function setColor(rgbHex: string): Promise<void> {
  const response = await fetch('/api/display/color', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ color: rgbHex }),
  })
  await ensureOk(response, 'Failed to set color')
}

export async function showText(text: string): Promise<void> {
  const response = await fetch('/api/display/text', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ text }),
  })
  await ensureOk(response, 'Failed to show text')
}
