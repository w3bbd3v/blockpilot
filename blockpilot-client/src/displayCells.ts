export const DISPLAY_CELLS = 7

/** The BlockClock draws a "." in the same cell as the character before it. */
const sharesCell = (text: string, i: number) => text[i] === '.' && i > 0 && text[i - 1] !== '.'

export function countCells(text: string): number {
  let cells = 0
  for (let i = 0; i < text.length; i++) {
    if (!sharesCell(text, i)) cells++
  }
  return cells
}

export function fitToCells(text: string, cells = DISPLAY_CELLS): string {
  let used = 0
  for (let i = 0; i < text.length; i++) {
    if (sharesCell(text, i)) continue
    if (++used > cells) return text.slice(0, i)
  }
  return text
}
