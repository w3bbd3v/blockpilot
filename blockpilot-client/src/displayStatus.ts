import { ref, inject, provide, type InjectionKey, type Ref } from 'vue'
import { getStatus, type BlockClockStatus } from './api/displayApi'
import { useStatusAction } from './useStatusAction'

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
