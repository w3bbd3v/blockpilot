import { ref } from 'vue'
import { errorMessage } from './errorMessage'
import type { RateLimit } from './rateLimits'

/** A fixed success message, or one built from what the action returned. */
export type SuccessMessage<T> = string | ((result: T) => string)

/**
 * A panel's status line and the steps every action follows: clear the status, run the action,
 * then report success or the error. When a rate limit is given, a busy BlockClock starts its countdown.
 */
export function useStatusAction(rateLimit?: RateLimit) {
  const status = ref('')
  const working = ref(false)

  /** Resolves to whether the action worked. Without a success message, the status stays clear. */
  async function run<T>(action: () => Promise<T>, success?: SuccessMessage<T>): Promise<boolean> {
    status.value = ''
    working.value = true
    try {
      const result = await action()
      if (success !== undefined) status.value = typeof success === 'function' ? success(result) : success
      return true
    } catch (e) {
      if (rateLimit) rateLimit.showError(e, status)
      else status.value = errorMessage(e)
      return false
    } finally {
      working.value = false
    }
  }

  return { status, working, run }
}
