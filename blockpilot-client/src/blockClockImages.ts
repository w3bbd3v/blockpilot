/** The images built into the BlockClock firmware, by the name its API uses. */
export const BLOCKCLOCK_IMAGES = [
  { name: 'bitcoin', label: 'Bitcoin' },
  { name: 'litecoin', label: 'Litecoin' },
  { name: 'bar', label: 'Bar (divider)' },
  { name: 'od_wordmark', label: 'Opendime wordmark' },
  { name: 'register', label: 'Register' },
  { name: 'honey', label: 'Honey badger' },
  { name: 'yellow_stars', label: 'Yellow stars' },
  { name: 'yellow_1', label: 'Yellow 1' },
] as const

export type BlockClockImageName = (typeof BLOCKCLOCK_IMAGES)[number]['name']

export function imageLabel(name: BlockClockImageName): string {
  return BLOCKCLOCK_IMAGES.find((image) => image.name === name)!.label
}
