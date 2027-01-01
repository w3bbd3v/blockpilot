export class ServerUnreachableError extends Error {
  constructor() {
    super("Can't reach the BlockPilot server. Make sure it's running, then try again.")
    this.name = 'ServerUnreachableError'
  }
}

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

const GATEWAY_FAILURES = [502, 503, 504]

function isGatewayFailure(response: Response): boolean {
  const contentType = response.headers.get('Content-Type') ?? ''
  return GATEWAY_FAILURES.includes(response.status) && !contentType.includes('application/json')
}

async function request(url: string, init?: RequestInit): Promise<Response> {
  let response: Response
  try {
    response = init ? await fetch(url, init) : await fetch(url)
  } catch {
    throw new ServerUnreachableError()
  }
  if (isGatewayFailure(response)) throw new ServerUnreachableError()
  return response
}

export function getJson(url: string): Promise<Response> {
  return request(url)
}

export function postJson(url: string, body?: unknown): Promise<Response> {
  return body === undefined ? request(url, { method: 'POST' }) : sendJson('POST', url, body)
}

export function putJson(url: string, body: unknown): Promise<Response> {
  return sendJson('PUT', url, body)
}

export function deleteResource(url: string): Promise<Response> {
  return request(url, { method: 'DELETE' })
}

function sendJson(method: string, url: string, body: unknown): Promise<Response> {
  return request(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
}

async function readJson(response: Response): Promise<Record<string, unknown> | null> {
  try {
    return await response.json()
  } catch {
    return null
  }
}

export async function ensureOk(response: Response, failure: string): Promise<void> {
  if (response.ok) return
  const body = await readJson(response)
  if (response.status === 429) {
    throw new BlockClockBusyError(typeof body?.retryAfterSeconds === 'number' ? body.retryAfterSeconds : null)
  }
  if (typeof body?.message === 'string' && body.message) throw new Error(body.message)
  throw new Error(`${failure}: ${response.status}`)
}
