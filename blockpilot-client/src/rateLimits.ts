import { ref, computed, inject, provide, onBeforeUnmount, type InjectionKey, type Ref } from 'vue'
import { BlockClockBusyError, busyMessage } from './api/http'

export interface RateLimit {
  busy: Ref<boolean>
  /** The wait, for every panel that shares this limit to show while it's busy. */
  message: Ref<string>
  /** Starts the countdown when the error says how long the BlockClock is busy; otherwise returns false. */
  startCountdown(e: unknown): boolean
}

/**
 * The BlockClock rate-limits display updates (text and data sources) together; its
 * lights are not limited by them. Panels that share a limit share one countdown and all show
 * its wait, so no panel is left with an old message once the wait is over.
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
  const message = computed(() => (busy.value ? busyMessage(remaining.value) : ''))
  let timer: ReturnType<typeof setInterval> | undefined

  function stop() {
    clearInterval(timer)
    timer = undefined
    remaining.value = 0
  }

  function start(seconds: number) {
    stop()
    remaining.value = seconds
    timer = setInterval(() => {
      remaining.value -= 1
      if (remaining.value <= 0) stop()
    }, 1000)
  }

  function startCountdown(e: unknown): boolean {
    if (!(e instanceof BlockClockBusyError) || e.retryAfterSeconds === null) return false
    start(e.retryAfterSeconds)
    return true
  }

  onBeforeUnmount(stop)

  return { busy, message, startCountdown }
}
