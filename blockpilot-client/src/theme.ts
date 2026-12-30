import { ref, watch, type Ref } from 'vue'

export type Theme = 'dark' | 'light'

const STORAGE_KEY = 'blockpilot.theme'

/** The saved choice if there is one, else the system's preference; Flight Deck is dark by default. */
export function initialTheme(saved: string | null, prefersLight: boolean): Theme {
  if (saved === 'dark' || saved === 'light') return saved
  return prefersLight ? 'light' : 'dark'
}

// Browser storage can be missing or refuse writes (private windows); the theme then lasts until the page closes.
function readSaved(): string | null {
  try {
    return localStorage.getItem(STORAGE_KEY)
  } catch {
    return null
  }
}

function save(theme: Theme) {
  try {
    localStorage.setItem(STORAGE_KEY, theme)
  } catch {
    // Not remembered this time.
  }
}

/**
 * The page's theme, applied as <html data-theme>. It follows the system until the person picks one,
 * and is remembered from then on.
 */
export function useTheme(): Ref<Theme> {
  const prefersLight = window.matchMedia?.('(prefers-color-scheme: light)').matches ?? false
  const theme = ref<Theme>(initialTheme(readSaved(), prefersLight))
  watch(theme, (value) => {
    document.documentElement.dataset.theme = value
  }, { immediate: true })
  watch(theme, save)
  return theme
}
