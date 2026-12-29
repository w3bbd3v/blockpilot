import { ref, inject, provide, type InjectionKey, type Ref } from 'vue'
import { getStatus, type BlockClockStatus } from './api/displayApi'
import { useStatusAction, type SuccessMessage } from './useStatusAction'
import type { RateLimit } from './rateLimits'

export interface DisplayStatus {
  status: Ref<BlockClockStatus | null>
  message: Readonly<Ref<string>>
  working: Ref<boolean>
  /** Reads what the BlockClock is showing now; panels call it after they change the display. */
  refresh(): Promise<boolean>
}

const KEY: InjectionKey<DisplayStatus> = Symbol('display status')

export function provideDisplayStatus() {
  const status = ref<BlockClockStatus | null>(null)
  const { message, working, run } = useStatusAction()
  const refresh = () => run(async () => {
    status.value = await getStatus()
  })
  provide(KEY, { status, message, working, refresh })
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
