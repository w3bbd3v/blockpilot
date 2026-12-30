import { ref, inject, provide, type InjectionKey, type Ref } from 'vue'
import { getCapabilities, type Capabilities } from './api/capabilitiesApi'
import { useStatusAction } from './useStatusAction'

/** Exported for component tests, which provide the limits without loading them. */
export const capabilitiesKey: InjectionKey<Ref<Capabilities | null>> = Symbol('capabilities')

/**
 * Loads the BlockClock's limits from the server, the one place they're defined. The app shows its
 * panels only once they've arrived, so every panel can rely on them.
 */
export function provideCapabilities() {
  const capabilities = ref<Capabilities | null>(null)
  const { message, working, run } = useStatusAction()
  const load = () => run(async () => {
    capabilities.value = await getCapabilities()
  })
  provide(capabilitiesKey, capabilities)
  return { capabilities, message, working, load }
}

/** The limits, for a panel shown after they've loaded. */
export function useCapabilities(): Capabilities {
  const capabilities = inject(capabilitiesKey)?.value
  if (!capabilities) throw new Error('Show panels only once provideCapabilities() has loaded the limits')
  return capabilities
}
