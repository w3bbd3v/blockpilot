import type { BlockClockStatus } from './api/displayApi'
import { BLOCKCLOCK_IMAGES, imagePicture } from './blockClockImages'
import { DISPLAY_CELLS } from './displayCells'

/** One cell as the BlockClock reports it in /api/status. */
export type Cell =
  | { kind: 'blank' }
  | { kind: 'character', text: string }
  | { kind: 'pair', over: string, under: string }
  | { kind: 'image', name: string, label: string, picture?: string }

/** The tag the BlockClock reports while it shows something BlockPilot sent. */
const SENT_FROM_API = 'static.api'

/**
 * Reads a cell from the device's encoding: "=honey" is an image, "/BTC/USD" a label pair
 * (top over bottom), anything else a character such as "4", "7." or " ".
 */
export function parseCell(cell: string): Cell {
  if (cell.trim() === '') return { kind: 'blank' }
  if (cell.startsWith('=')) {
    const name = cell.slice(1)
    const label = BLOCKCLOCK_IMAGES.find((image) => image.name === name)?.label ?? name
    return { kind: 'image', name, label, picture: imagePicture(name) }
  }
  if (cell.startsWith('/')) {
    const [over = '', under = ''] = cell.slice(1).split('/')
    return { kind: 'pair', over, under }
  }
  return { kind: 'character', text: cell }
}

/** How many characters of the tiny top-left text the BlockClock fits over one cell. */
export const DESCRIPTION_CHARS_PER_CELL = 16

/**
 * Splits the description the way the BlockClock draws it: one line over each cell, left to right,
 * breaking between words (a word too long for a cell is cut). "Coinbase ETH-USD Spot" becomes
 * "Coinbase ETH-USD" over the first cell and "Spot" over the second. Lines past the last cell are dropped.
 */
export function wrapDescription(description: string | null, perCell = DESCRIPTION_CHARS_PER_CELL): string[] {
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
  return lines.slice(0, DISPLAY_CELLS)
}

/** Always seven cells, so a short reply still lines up with the clock. */
export function parseCells(cells: string[]): Cell[] {
  return Array.from({ length: DISPLAY_CELLS }, (_, i) => parseCell(cells[i] ?? ''))
}

/**
 * The note as the clock actually shows it. Over/under text in the last cell, such as small cents,
 * redraws that cell and wipes the note out, yet /api/status still reports the note, so it's dropped here.
 */
export function visibleNote(status: BlockClockStatus): string | null {
  const lastCell = parseCell(status.cells[DISPLAY_CELLS - 1] ?? '')
  return lastCell.kind === 'pair' ? null : status.note
}

export function describeShowing(status: BlockClockStatus): string {
  if (status.menuActive) return "The BlockClock's menu is open"
  const what = status.showing === SENT_FROM_API ? 'Sent from BlockPilot' : (status.label ?? status.showing)
  return [what, status.version && `firmware ${status.version}`].filter(Boolean).join(' · ')
}
