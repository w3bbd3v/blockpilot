import { onBeforeUnmount, onMounted } from 'vue'

/**
 * Runs the action every so often while the component is mounted and its page is in view. A hidden
 * page does nothing, then catches up as soon as it's in view again.
 */
export function useAutoRefresh(action: () => void, intervalMs: number) {
  let timer: ReturnType<typeof setInterval> | undefined

  const inView = () => document.visibilityState === 'visible'

  function stop() {
    clearInterval(timer)
    timer = undefined
  }

  function start() {
    stop()
    timer = setInterval(action, intervalMs)
  }

  function onVisibilityChange() {
    if (!inView()) return stop()
    action()
    start()
  }

  onMounted(() => {
    document.addEventListener('visibilitychange', onVisibilityChange)
    if (inView()) start()
  })

  onBeforeUnmount(() => {
    document.removeEventListener('visibilitychange', onVisibilityChange)
    stop()
  })
}
