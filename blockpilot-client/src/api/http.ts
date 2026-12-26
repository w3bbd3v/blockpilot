export class ServerUnreachableError extends Error {
  constructor() {
    super("Can't reach the BlockPilot server. Make sure it's running, then try again.")
    this.name = 'ServerUnreachableError'
  }
}

const GATEWAY_FAILURES = [502, 503, 504]

function isGatewayFailure(response: Response): boolean {
  const contentType = response.headers.get('Content-Type') ?? ''
  return GATEWAY_FAILURES.includes(response.status) && !contentType.includes('application/json')
}

export async function postJson(url: string, body: unknown): Promise<Response> {
  let response: Response
  try {
    response = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body),
    })
  } catch {
    throw new ServerUnreachableError()
  }
  if (isGatewayFailure(response)) throw new ServerUnreachableError()
  return response
}
