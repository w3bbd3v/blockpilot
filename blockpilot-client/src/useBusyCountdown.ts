import { ref, computed, onBeforeUnmount, type Ref } from 'vue'
import { BlockClockBusyError, busyMessage } from './api/http'

/**
 * One countdown per BlockClock rate limit. Sections that share a limit share an
 * instance; the countdown reports in the status line of the section that hit it.
 */
export function useBusyCountdown() {
  const remaining = ref(0)
  const busy = computed(() => remaining.value > 0)
  let timer: ReturnType<typeof setInterval> | undefined

  function stop() {
    clearInterval(timer)
    timer = undefined
    remaining.value = 0
  }

  function start(seconds: number, status: Ref<string>) {
    stop()
    remaining.value = seconds
    status.value = busyMessage(seconds)
    timer = setInterval(() => {
      remaining.value -= 1
      if (remaining.value > 0) {
        status.value = busyMessage(remaining.value)
      } else {
        stop()
        status.value = 'The BlockClock is ready. Try again.'
      }
    }, 1000)
  }

  function showError(e: unknown, status: Ref<string>) {
    if (e instanceof BlockClockBusyError && e.retryAfterSeconds !== null) {
      start(e.retryAfterSeconds, status)
    } else {
      status.value = e instanceof Error ? e.message : 'Error'
    }
  }

  onBeforeUnmount(stop)

  return { busy, showError }
}
