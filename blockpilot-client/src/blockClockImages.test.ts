import { describe, it, expect } from 'vitest'
import { BLOCKCLOCK_IMAGES, imagePicture } from './blockClockImages'

describe('imagePicture', () => {
  it('has a picture for every built-in image', () => {
    const missing = BLOCKCLOCK_IMAGES.filter((image) => !imagePicture(image.name)).map((image) => image.name)
    expect(missing).toEqual([])
  })

  it('finds pictures by file name, whatever the format', () => {
    expect(imagePicture('honey')).toMatch(/honey\.png/)
    expect(imagePicture('bar')).toMatch(/bar\.svg/)
  })

  it('has none for an image without a file', () => {
    expect(imagePicture('moon')).toBeUndefined()
  })
})
