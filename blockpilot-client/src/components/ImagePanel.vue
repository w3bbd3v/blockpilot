<script setup lang="ts">
import { ref } from 'vue'
import { showImage } from '../api/displayApi'
import { useCapabilities } from '../capabilities'
import { useDisplayAction } from '../displayStatus'

// The BlockClock accepts images while text updates are rate limited, so images have no countdown.
const { message, changeDisplay } = useDisplayAction()
const { cells: cellCount, images } = useCapabilities()
const cells = Array.from({ length: cellCount }, (_, position) => position)
const position = ref(0)
const image = ref(images[0]?.name ?? '')

const cellLabel = (position: number) =>
  `${position + 1}${position === 0 ? ' (left)' : position === cellCount - 1 ? ' (right)' : ''}`
const imageLabel = (name: string) => images.find((option) => option.name === name)?.label ?? name

async function send() {
  const shown = { position: position.value, image: image.value }
  await changeDisplay(() => showImage(shown.position, shown.image), `Showing ${imageLabel(shown.image)} in cell ${shown.position + 1}`)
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
          <option v-for="option in images" :key="option.name" :value="option.name">{{ option.label }}</option>
        </select>
      </label>
      <button type="submit">Show</button>
    </form>

    <p v-if="message" class="status" role="status">{{ message }}</p>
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
