import type { BlockClockStatus } from './api/displayApi'
import type { Capabilities } from './api/capabilitiesApi'
import { imagePicture } from './blockClockImages'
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
export function parseCell(cell: string, images: Capabilities['images']): Cell {
  if (cell.trim() === '') return { kind: 'blank' }
  if (cell.startsWith('=')) {
    const name = cell.slice(1)
    const label = images.find((image) => image.name === name)?.label ?? name
    return { kind: 'image', name, label, picture: imagePicture(name) }
  }
  if (cell.startsWith('/')) {
    const [over = '', under = ''] = cell.slice(1).split('/')
    return { kind: 'pair', over, under }
  }
  return { kind: 'character', text: cell }
}

/** The description as the clock draws it: one line over each cell, and nothing past the last. */
export function wrapDescription(description: string | null, capabilities: Capabilities): string[] {
  return descriptionLines(description, capabilities.descriptionCharsPerCell).slice(0, capabilities.cells)
}

/** Always every cell, so a short reply still lines up with the clock. */
export function parseCells(cells: string[], capabilities: Capabilities): Cell[] {
  return Array.from({ length: capabilities.cells }, (_, i) => parseCell(cells[i] ?? '', capabilities.images))
}

/**
 * Whether the clock drew this cell after the text, which wipes out the tiny text in it (the description's
 * line over the cell, or the note in the last cell) though /api/status still reports it. Images are only
 * ever drawn after the text. Over/under text is too, except a pair label in the first cell, which comes
 * with the text and leaves the description alone.
 */
export function redrawnAfterText(cell: Cell, index: number): boolean {
  return cell.kind === 'image' || (cell.kind === 'pair' && index > 0)
}

/** The description's line over each cell as the clock shows it: '' over a cell redrawn after the text. */
export function visibleDescriptionLines(status: BlockClockStatus, capabilities: Capabilities): string[] {
  const cells = parseCells(status.cells, capabilities)
  return wrapDescription(status.description, capabilities)
    .map((line, i) => (redrawnAfterText(cells[i], i) ? '' : line))
}

/** The note as the clock shows it: gone once the last cell has been redrawn, by small cents for example. */
export function visibleNote(status: BlockClockStatus, capabilities: Capabilities): string | null {
  const last = capabilities.cells - 1
  return redrawnAfterText(parseCell(status.cells[last] ?? '', capabilities.images), last) ? null : status.note
}

export function describeShowing(status: BlockClockStatus): string {
  if (status.menuActive) return "The BlockClock's menu is open"
  const what = status.showing === SENT_FROM_API ? 'Sent from BlockPilot' : (status.label ?? status.showing)
  return [what, status.version && `firmware ${status.version}`].filter(Boolean).join(' · ')
}
