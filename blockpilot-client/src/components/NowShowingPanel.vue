<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useDisplayStatus } from '../displayStatus'
import { describeShowing, parseCells, visibleDescriptionLines, visibleNote, type Cell } from '../nowShowing'
import { useCapabilities } from '../capabilities'
import { useAutoRefresh } from '../useAutoRefresh'
import '@fontsource/antonio/600.css'

const REFRESH_INTERVAL_MS = 30_000

const { status, message, working, refresh, refreshQuietly } = useDisplayStatus()

const capabilities = useCapabilities()
const cells = computed(() => parseCells(status.value?.cells ?? [], capabilities))
const caption = computed(() => (status.value ? describeShowing(status.value) : ''))
const descriptionLines = computed(() => (status.value ? visibleDescriptionLines(status.value, capabilities) : []))
const note = computed(() => (status.value ? visibleNote(status.value, capabilities) : null))
const lastCell = capabilities.cells - 1
const isWidePair = (cell: Cell) => cell.kind === 'pair' && Math.max(cell.over.length, cell.under.length) > 3
const tinyText = computed(() => [status.value?.description, note.value].filter(Boolean).join(' · '))
const label = computed(() => [caption.value, tinyText.value].filter(Boolean).join(' · '))

onMounted(refresh)
useAutoRefresh(refreshQuietly, REFRESH_INTERVAL_MS)
</script>

<template>
  <section class="now-showing-section">
    <div class="details">
      <h2>Now showing</h2>
      <span v-if="caption" class="caption">{{ caption }}</span>
      <button class="refresh" :disabled="working" @click="refresh">Refresh</button>
    </div>

    <div class="cells" role="img" :aria-label="label ? `BlockClock: ${label}` : 'BlockClock'" :title="tinyText || undefined">
      <div v-for="(cell, i) in cells" :key="i" class="cell" :class="[cell.kind, { 'over-only': cell.kind === 'pair' && !cell.under, wide: isWidePair(cell) }]">
        <span v-if="descriptionLines[i]" class="description-line">{{ descriptionLines[i] }}</span>
        <span v-if="i === lastCell && note" class="note-line">{{ note }}</span>
        <template v-if="cell.kind === 'pair'">
          <span class="over">{{ cell.over }}</span>
          <span v-if="cell.over && cell.under" class="line" />
          <span class="under">{{ cell.under }}</span>
        </template>
        <template v-else-if="cell.kind === 'image'">
          <img v-if="cell.picture" class="image-picture" :src="cell.picture" :alt="cell.label" :title="cell.label" />
          <span v-else class="image-name" :title="cell.name">{{ cell.label }}</span>
        </template>
        <span v-else-if="cell.kind === 'character' && cell.text === '$'" class="dollar">
          <svg viewBox="0 0 216 400" aria-hidden="true">
            <path d="M144 159V124C144 104 128 89 108 89S72 104 72 124V150C72 170 84 180 102 189L116 211C132 220 144 230 144 250V276C144 296 128 311 108 311S72 296 72 276V256" />
            <line x1="108" y1="57" x2="108" y2="343" />
          </svg>
          <span class="visually-hidden">$</span>
        </span>
        <span v-else-if="cell.kind === 'character'" class="glyph">{{ cell.text }}</span>
      </div>
    </div>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.cells {
  max-width: 560px;
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 0.35rem;
  padding: 0.6rem;
  background: #1b1b1b;
  border-radius: 0.5rem;
}

.cell {
  box-sizing: border-box;
  position: relative;
  container-type: inline-size;
  /* The same shape as the pictures in assets/blockclock-images (216 x 400), so none are cropped. */
  aspect-ratio: 216 / 400;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  /* Pure black, the same as the pictures' own background, so text and image cells match. */
  background: #000;
  border: 1px solid #a07c45;
  border-radius: 0.2rem;
  color: #f4f4f4;
  overflow: hidden;
}

/* Antonio is tall and narrow like the clock's own lettering. The sizes, in cell widths (cqw, which only
   the cell's contents can use), come from a photo of the clock: digits fill about three quarters of the
   cell's height, and each half of a label pair about a quarter, either side of a thick line almost as
   wide as the cell. */
.glyph,
.pair .over,
.pair .under {
  font-family: Antonio, 'Arial Narrow', sans-serif;
  font-weight: 600;
  line-height: 1;
}

.glyph {
  font-size: 135cqw;
  /* Antonio sits its digits low in the line; this centres them in the cell, level with the $. */
  transform: translateY(-0.075em);
}

/* No font draws the clock's $, so it is drawn to match a photo of the clock, in the cell's own
   216 x 400 grid: an open S with straight sides and rounded ends, and a thin stroke right through it,
   scaled like the digits. */
.dollar svg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  fill: none;
  stroke: #f4f4f4;
}

.dollar path {
  stroke-width: 25;
  stroke-linecap: round;
}

.dollar line {
  stroke-width: 11;
}

.visually-hidden {
  position: absolute;
  width: 1px;
  height: 1px;
  overflow: hidden;
  clip-path: inset(50%);
  white-space: nowrap;
}

.pair .over,
.pair .under {
  font-size: 52cqw;
}

/* Four letters, such as MOCK, need narrower letters to fit. */
.pair.wide .over,
.pair.wide .under {
  font-size: 42cqw;
}

/* Small cents (".43") sit high in the cell, their top level with the digits. */
.pair.over-only {
  justify-content: flex-start;
}

.pair.over-only .over {
  margin-top: 29cqw;
}

.pair .line {
  width: 86%;
  margin: 14cqw 0;
  border-top: 5cqw solid #f4f4f4;
}

.image .image-picture {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image .image-name {
  font-size: 0.6rem;
  font-style: italic;
  text-align: center;
  color: #d8c49a;
  padding: 0 0.1rem;
}

.details {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  margin-bottom: 0.75rem;
}

.details h2 {
  margin: 0;
  font-family: var(--mono);
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--muted);
}

.caption {
  flex: 1;
  font-size: 13px;
}

.refresh {
  margin-left: auto;
}

/* The clock's tiny text, sized so 16 characters span a cell: the description wraps along the top,
   one line over each cell; the note sits at the bottom of the last cell. */
.description-line,
.note-line {
  position: absolute;
  left: 0;
  right: 0;
  font-family: ui-monospace, Menlo, monospace;
  font-size: 9.5cqw;
  line-height: 1.4;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  color: #f4f4f4;
}

.description-line {
  top: 2%;
}

.note-line {
  bottom: 2%;
}
</style>
