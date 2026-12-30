/**
 * The clock's tiny text: a description along the top left and a note at the bottom right.
 * The limits match the server's Decoration.MAX_DESCRIPTION and Decoration.MAX_NOTE.
 */
export const MAX_DESCRIPTION = 100

/** One cell's width: the note sits at the bottom of the last cell. */
export const MAX_NOTE = 16

/** What to send for a tiny-text field: trimmed, and null when blank. */
export function tinyTextOrNull(text: string): string | null {
  return text.trim() || null
}
