import type { BlockClockStatus } from './api/displayApi'
import { BLOCKCLOCK_IMAGES, imagePicture } from './blockClockImages'
import { DISPLAY_CELLS } from './displayCells'
import { descriptionLines } from './tinyText'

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

/** The description as the clock draws it: one line over each cell, and nothing past the last. */
export function wrapDescription(description: string | null): string[] {
  return descriptionLines(description).slice(0, DISPLAY_CELLS)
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
