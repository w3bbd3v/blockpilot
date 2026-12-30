import { DISPLAY_CELLS } from './displayCells'

/**
 * The clock's tiny text: a description along the top left and a note at the bottom right.
 * The rules match the server's Decoration.
 */

/** How many characters of the description the clock fits over one cell. */
export const DESCRIPTION_CHARS_PER_CELL = 16

/**
 * The longest description that could fit: seven full cells and the spaces between them. Most
 * descriptions stop fitting sooner, because lines break between words; see descriptionCutOffAfter.
 */
export const MAX_DESCRIPTION = DISPLAY_CELLS * DESCRIPTION_CHARS_PER_CELL + DISPLAY_CELLS - 1

/** One cell's width: the note sits at the bottom of the last cell. */
export const MAX_NOTE = 16

/** What to send for a tiny-text field: trimmed, and null when blank. */
export function tinyTextOrNull(text: string): string | null {
  return text.trim() || null
}

/**
 * The description as the clock lays it out: one line per cell, left to right, breaking between words,
 * with a word too long for a cell cut. "Coinbase ETH-USD Spot" is "Coinbase ETH-USD", "Spot".
 * Lines past the seventh aren't drawn by the clock.
 */
export function descriptionLines(description: string | null): string[] {
  const perCell = DESCRIPTION_CHARS_PER_CELL
  const lines: string[] = []
  let line = ''
  for (const word of (description ?? '').trim().split(/\s+/).filter(Boolean)) {
    for (let rest = word; rest; rest = rest.slice(perCell)) {
      const piece = rest.slice(0, perCell)
      if (!line) line = piece
      else if (line.length + 1 + piece.length <= perCell) line += ` ${piece}`
      else {
        lines.push(line)
        line = piece
      }
    }
  }
  if (line) lines.push(line)
  return lines
}

/** The last word the clock would draw, when the description runs past the last cell; otherwise null. */
export function descriptionCutOffAfter(description: string | null): string | null {
  const lines = descriptionLines(description)
  if (lines.length <= DISPLAY_CELLS) return null
  const lastShown = lines[DISPLAY_CELLS - 1]
  return lastShown.slice(lastShown.lastIndexOf(' ') + 1)
}
