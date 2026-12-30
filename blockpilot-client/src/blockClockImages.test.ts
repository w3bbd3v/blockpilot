import { describe, it, expect } from 'vitest'
import { imagePicture } from './blockClockImages'
import { TEST_CAPABILITIES } from './testCapabilities'

describe('imagePicture', () => {
  it('has a picture for every image the server lists', () => {
    const missing = TEST_CAPABILITIES.images.filter((image) => !imagePicture(image.name)).map((image) => image.name)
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
