/**
 * The images built into the BlockClock firmware, by the name its API uses. `comma` and `dot`
 * work on firmware 1.2.3 but aren't in the API docs.
 */
export const BLOCKCLOCK_IMAGES = [
  { name: 'bitcoin', label: 'Bitcoin' },
  { name: 'litecoin', label: 'Litecoin' },
  { name: 'bar', label: 'Bar (divider)' },
  { name: 'od_wordmark', label: 'Opendime wordmark' },
  { name: 'register', label: 'Register' },
  { name: 'honey', label: 'Honey badger' },
  { name: 'yellow_stars', label: 'Yellow stars' },
  { name: 'yellow_1', label: 'Yellow 1' },
  { name: 'comma', label: 'Comma' },
  { name: 'dot', label: 'Dot' },
] as const

export type BlockClockImageName = (typeof BLOCKCLOCK_IMAGES)[number]['name']

export function imageLabel(name: BlockClockImageName): string {
  return BLOCKCLOCK_IMAGES.find((image) => image.name === name)!.label
}

const pictureFiles = import.meta.glob<string>('./assets/blockclock-images/*.{png,svg}', { eager: true, import: 'default' })

/** One picture per image, keyed by API name: the files in assets/blockclock-images (see its README). */
const PICTURES: Record<string, string> = Object.fromEntries(
  Object.entries(pictureFiles).map(([path, url]) => [path.slice(path.lastIndexOf('/') + 1).replace(/\.(png|svg)$/, ''), url]),
)

/** The picture of how the BlockClock draws an image, or undefined when there's no file for it yet. */
export function imagePicture(name: string): string | undefined {
  return PICTURES[name]
}
