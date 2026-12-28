<script setup lang="ts">
import { ref } from 'vue'
import { showImage } from '../api/displayApi'
import { BLOCKCLOCK_IMAGES, imageLabel, type BlockClockImageName } from '../blockClockImages'
import { DISPLAY_CELLS } from '../displayCells'
import { useDisplayRateLimit } from '../rateLimits'

const display = useDisplayRateLimit()
const cells = Array.from({ length: DISPLAY_CELLS }, (_, position) => position)
const position = ref(0)
const image = ref<BlockClockImageName>('bitcoin')
const status = ref('')

const cellLabel = (position: number) =>
  `${position + 1}${position === 0 ? ' (left)' : position === DISPLAY_CELLS - 1 ? ' (right)' : ''}`

async function send() {
  const shown = { position: position.value, image: image.value }
  status.value = ''
  try {
    await showImage(shown.position, shown.image)
    status.value = `Showing ${imageLabel(shown.image)} in cell ${shown.position + 1}`
  } catch (e) {
    display.showError(e, status)
  }
}
</script>

<template>
  <section class="image-section">
    <h2>Display Image</h2>

    <form class="image-form" @submit.prevent="send">
      <label>
        Cell
        <select v-model.number="position" name="position">
          <option v-for="cell in cells" :key="cell" :value="cell">{{ cellLabel(cell) }}</option>
        </select>
      </label>
      <label>
        Image
        <select v-model="image" name="image">
          <option v-for="option in BLOCKCLOCK_IMAGES" :key="option.name" :value="option.name">{{ option.label }}</option>
        </select>
      </label>
      <button type="submit" :disabled="display.busy.value">Show</button>
    </form>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
.image-form {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}
</style>
