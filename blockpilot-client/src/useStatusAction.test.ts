import { describe, it, expect, vi } from 'vitest'
import { ref } from 'vue'
import { useStatusAction } from './useStatusAction'
import type { RateLimit } from './rateLimits'

describe('useStatusAction', () => {
  it('shows the success message and resolves to true', async () => {
    const { status, run } = useStatusAction()

    await expect(run(async () => {}, 'Sent #FF0000')).resolves.toBe(true)
    expect(status.value).toBe('Sent #FF0000')
  })

  it('builds the success message from what the action returned', async () => {
    const { status, run } = useStatusAction()

    await run(async () => false, (flashed) => (flashed ? 'Flashed' : 'Flashing is off'))

    expect(status.value).toBe('Flashing is off')
  })

  it('leaves the status clear when there is no success message', async () => {
    const { status, run } = useStatusAction()
    status.value = 'Old message'

    await run(async () => {})

    expect(status.value).toBe('')
  })

  it('shows the error and resolves to false', async () => {
    const { status, run } = useStatusAction()

    await expect(run(async () => { throw new Error('Network error') }, 'Sent')).resolves.toBe(false)
    expect(status.value).toBe('Network error')
  })

  it('starts the rate limit countdown and shows the shared wait instead of its own status', async () => {
    const rateLimit: RateLimit = { busy: ref(false), message: ref(''), startCountdown: vi.fn(() => true) }
    const { status, message, run } = useStatusAction(rateLimit)
    const busy = new Error('busy')

    await run(async () => { throw busy })
    rateLimit.busy.value = true
    rateLimit.message.value = 'The BlockClock is busy. Try again in 41 seconds.'

    expect(rateLimit.startCountdown).toHaveBeenCalledWith(busy)
    expect(status.value).toBe('')
    expect(message.value).toBe('The BlockClock is busy. Try again in 41 seconds.')

    rateLimit.busy.value = false
    expect(message.value).toBe('')
  })

  it('shows the error itself when the rate limit has no countdown for it', async () => {
    const rateLimit: RateLimit = { busy: ref(false), message: ref(''), startCountdown: vi.fn(() => false) }
    const { message, run } = useStatusAction(rateLimit)

    await run(async () => { throw new Error('Failed to show text: 500') })

    expect(message.value).toBe('Failed to show text: 500')
  })

  it('is working only while the action runs', async () => {
    const { working, run } = useStatusAction()
    let finish!: () => void
    const pending = run(() => new Promise<void>((resolve) => { finish = resolve }))

    expect(working.value).toBe(true)
    finish()
    await pending
    expect(working.value).toBe(false)
  })
})
