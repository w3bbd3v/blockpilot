<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useDisplayStatus } from '../displayStatus'
import { describeShowing, parseCells, wrapDescription } from '../nowShowing'
import { DISPLAY_CELLS } from '../displayCells'

const { status, message, working, refresh } = useDisplayStatus()

const cells = computed(() => parseCells(status.value?.cells ?? []))
const caption = computed(() => (status.value ? describeShowing(status.value) : ''))
const descriptionLines = computed(() => wrapDescription(status.value?.description ?? null))
const lastCell = DISPLAY_CELLS - 1
// Over/under text (small cents) redraws the last cell and wipes the note out, though status still reports it.
const note = computed(() => (cells.value[lastCell]?.kind === 'pair' ? null : status.value?.note))
const tinyText = computed(() => [status.value?.description, note.value].filter(Boolean).join(' · '))
const label = computed(() => [caption.value, tinyText.value].filter(Boolean).join(' · '))

onMounted(refresh)
</script>

<template>
  <section class="now-showing-section">
    <h2>Now Showing</h2>

    <div class="cells" role="img" :aria-label="label ? `BlockClock: ${label}` : 'BlockClock'" :title="tinyText || undefined">
      <div v-for="(cell, i) in cells" :key="i" class="cell" :class="[cell.kind, { 'over-only': cell.kind === 'pair' && !cell.under }]">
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
        <span v-else-if="cell.kind === 'character'">{{ cell.text }}</span>
      </div>
    </div>

    <div class="details">
      <span v-if="caption" class="caption">{{ caption }}</span>
      <button class="refresh" :disabled="working" @click="refresh">Refresh</button>
    </div>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.cells {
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

.character {
  font-size: 2rem;
  font-weight: 600;
}

.pair {
  font-size: 0.8rem;
  font-weight: 600;
  gap: 0.2rem;
}

/* Small cents (".43") sit high in the cell, as the BlockClock draws them. */
.pair.over-only {
  justify-content: flex-start;
  padding-top: 0.6rem;
  font-size: 1rem;
}

.pair .line {
  width: 80%;
  border-top: 2px solid #f4f4f4;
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
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.caption {
  font-size: 0.875rem;
  color: #555;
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
