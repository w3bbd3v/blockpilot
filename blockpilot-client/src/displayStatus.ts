import { ref, inject, provide, type InjectionKey, type Ref } from 'vue'
import { getStatus, type BlockClockStatus } from './api/displayApi'
import { errorMessage } from './errorMessage'
import { useStatusAction, type SuccessMessage } from './useStatusAction'
import type { RateLimit } from './rateLimits'

export interface DisplayStatus {
  status: Ref<BlockClockStatus | null>
  message: Readonly<Ref<string>>
  working: Ref<boolean>
  /** Reads what the BlockClock is showing now; panels call it after they change the display. */
  refresh(): Promise<boolean>
  /** The same, in the background: it leaves the buttons alone and only speaks up when it fails. */
  refreshQuietly(): Promise<void>
}

const KEY: InjectionKey<DisplayStatus> = Symbol('display status')

export function provideDisplayStatus() {
  const status = ref<BlockClockStatus | null>(null)
  const { status: outcome, message, working, run } = useStatusAction()
  let latestRead = 0
  let readingQuietly = false

  // A slow read can finish after a newer one, and would then put an old display back.
  async function read() {
    const thisRead = ++latestRead
    const current = await getStatus()
    if (thisRead === latestRead) status.value = current
  }

  const refresh = () => run(read)

  async function refreshQuietly() {
    if (working.value || readingQuietly) return
    readingQuietly = true
    let failure = ''
    try {
      await read()
    } catch (e) {
      failure = errorMessage(e)
    } finally {
      readingQuietly = false
    }
    if (!working.value) outcome.value = failure
  }

  provide(KEY, { status, message, working, refresh, refreshQuietly })
}

export function useDisplayStatus(): DisplayStatus {
  const displayStatus = inject(KEY)
  if (!displayStatus) throw new Error('Call provideDisplayStatus() in a parent component first')
  return displayStatus
}

/**
 * A panel's status action (see useStatusAction) with one more step for changes to the display:
 * once a change works, Now Showing reads the BlockClock again, so no panel can forget to.
 * Use run for anything that doesn't change the display, such as loading a list.
 */
export function useDisplayAction(rateLimit?: RateLimit) {
  const { refresh } = useDisplayStatus()
  const statusAction = useStatusAction(rateLimit)

  async function changeDisplay<T>(action: () => Promise<T>, success?: SuccessMessage<T>): Promise<boolean> {
    const changed = await statusAction.run(action, success)
    if (changed) await refresh()
    return changed
  }

  return { ...statusAction, changeDisplay }
}
