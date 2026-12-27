import { ref, computed, inject, provide, onBeforeUnmount, type InjectionKey, type Ref } from 'vue'
import { BlockClockBusyError, busyMessage } from './api/http'
import { errorMessage } from './errorMessage'

export interface RateLimit {
  busy: Ref<boolean>
  showError(e: unknown, status: Ref<string>): void
}

/**
 * The BlockClock rate-limits display updates (text and data sources) together; its
 * lights are not limited by them. Panels that share a limit share one countdown, which
 * reports in the status line of the panel that hit it.
 */
const LIGHTS: InjectionKey<RateLimit> = Symbol('lights rate limit')
const DISPLAY: InjectionKey<RateLimit> = Symbol('display rate limit')

export function provideRateLimits() {
  provide(LIGHTS, createCountdown())
  provide(DISPLAY, createCountdown())
}

export const useLightsRateLimit = () => injectRateLimit(LIGHTS)
export const useDisplayRateLimit = () => injectRateLimit(DISPLAY)

function injectRateLimit(key: InjectionKey<RateLimit>): RateLimit {
  const limit = inject(key)
  if (!limit) throw new Error('Call provideRateLimits() in a parent component first')
  return limit
}

function createCountdown(): RateLimit {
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
      status.value = errorMessage(e)
    }
  }

  onBeforeUnmount(stop)

  return { busy, showError }
}
