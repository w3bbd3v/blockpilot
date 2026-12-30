/**
 * Pictures of how the BlockClock draws each built-in image. The list of images and their names comes
 * from the server (GET /api/capabilities); this file only matches pictures to them by API name.
 */
const pictureFiles = import.meta.glob<string>('./assets/blockclock-images/*.{png,svg}', { eager: true, import: 'default' })

/** One picture per image, keyed by API name: the files in assets/blockclock-images (see its README). */
const PICTURES: Record<string, string> = Object.fromEntries(
  Object.entries(pictureFiles).map(([path, url]) => [path.slice(path.lastIndexOf('/') + 1).replace(/\.(png|svg)$/, ''), url]),
)

/** The picture of how the BlockClock draws an image, or undefined when there's no file for it yet. */
export function imagePicture(name: string): string | undefined {
  return PICTURES[name]
}
