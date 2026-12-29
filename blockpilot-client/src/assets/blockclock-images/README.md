# BlockClock images

Pictures of the BlockClock's built-in images, used by the **Now Showing** panel to draw a cell
the way the clock does. Each file is named after the image's API name (`/api/image/{cell}/{name}`):
`honey.png` is drawn for a cell the device reports as `=honey`.

- **Adding or replacing one:** drop in `<name>.png` or `<name>.svg`. Nothing else needs to change;
  `blockClockImages.ts` picks up every file in this folder. An image without a file is shown by name.
- **Size:** one cell, 216 × 400 px (portrait, about 0.54 wide to 1 tall), white on black like the e-ink.

| Files | Source |
|---|---|
| `yellow_stars`, `yellow_1`, `honey`, `bitcoin`, `litecoin`, `od_wordmark`, `register`, `comma`, `dot` | Cropped from photos of a BlockClock mini (firmware 1.2.3) showing each image, straightened and turned black and white. `od_wordmark` keeps the grey panel as photographed; `comma` and `dot` sit low on the right, as the clock draws them. |
| `bar` | Drawn to match the divider line the clock shows. |

The pictured artwork is Coinkite's, captured from our own device for this local preview.
