import { describe, it, expect } from 'vitest'
import { initialTheme } from './theme'

describe('initialTheme', () => {
  it('uses the saved choice over the system preference', () => {
    expect(initialTheme('light', false)).toBe('light')
    expect(initialTheme('dark', true)).toBe('dark')
  })

  it('follows the system when nothing is saved', () => {
    expect(initialTheme(null, true)).toBe('light')
    expect(initialTheme(null, false)).toBe('dark')
  })

  it('ignores a saved value it does not know', () => {
    expect(initialTheme('sepia', false)).toBe('dark')
  })
})
