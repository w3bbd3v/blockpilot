import type { Capabilities } from './api/capabilitiesApi'

/** The clock's tiny text: a description along the top left and a note at the bottom right. */

type DescriptionLayout = Pick<Capabilities, 'cells' | 'descriptionCharsPerCell'>

/**
 * The longest description that could fit: every cell full, and the spaces between them. Most
 * descriptions stop fitting sooner, because lines break between words; see descriptionCutOffAfter.
 */
export function maxDescriptionLength({ cells, descriptionCharsPerCell }: DescriptionLayout): number {
  return cells * descriptionCharsPerCell + cells - 1
}

/** What to send for a tiny-text field: trimmed, and null when blank. */
export function tinyTextOrNull(text: string): string | null {
  return text.trim() || null
}

/**
 * The description as the clock lays it out: one line per cell, left to right, breaking between words,
 * with a word too long for a cell cut. "Coinbase ETH-USD Spot" is "Coinbase ETH-USD", "Spot".
 * Lines past the last cell aren't drawn by the clock.
 */
export function descriptionLines(description: string | null, charsPerCell: number): string[] {
  const lines: string[] = []
  let line = ''
  for (const word of (description ?? '').trim().split(/\s+/).filter(Boolean)) {
    for (let rest = word; rest; rest = rest.slice(charsPerCell)) {
      const piece = rest.slice(0, charsPerCell)
      if (!line) line = piece
      else if (line.length + 1 + piece.length <= charsPerCell) line += ` ${piece}`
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
export function descriptionCutOffAfter(description: string | null, layout: DescriptionLayout): string | null {
  const lines = descriptionLines(description, layout.descriptionCharsPerCell)
  if (lines.length <= layout.cells) return null
  const lastShown = lines[layout.cells - 1]
  return lastShown.slice(lastShown.lastIndexOf(' ') + 1)
}
