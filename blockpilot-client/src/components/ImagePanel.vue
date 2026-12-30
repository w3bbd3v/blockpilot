<script setup lang="ts">
import { computed, ref } from 'vue'
import { showImage } from '../api/displayApi'
import { useCapabilities } from '../capabilities'
import { useDisplayAction } from '../displayStatus'
import { imagePicture } from '../blockClockImages'

// The BlockClock accepts images while text updates are rate limited, so images have no countdown.
const { message, changeDisplay } = useDisplayAction()
const { cells: cellCount, images } = useCapabilities()
const cells = Array.from({ length: cellCount }, (_, position) => position)
const position = ref(0)
const image = ref(images[0]?.name ?? '')

const cellLabel = (position: number) =>
  `${position + 1}${position === 0 ? ' (left)' : position === cellCount - 1 ? ' (right)' : ''}`
const picture = computed(() => imagePicture(image.value))
const imageLabel = (name: string) => images.find((option) => option.name === name)?.label ?? name

async function send() {
  const shown = { position: position.value, image: image.value }
  await changeDisplay(() => showImage(shown.position, shown.image), `Showing ${imageLabel(shown.image)} in cell ${shown.position + 1}`)
}
</script>

<template>
  <section class="image-section card">
    <h2>Image</h2>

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
      <div class="preview">
        <img v-if="picture" :src="picture" alt="" />
        <p>Images aren't rate limited, so send as many as you like. An image wipes the description over its cell.</p>
      </div>
      <button type="submit">Show image</button>
    </form>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.image-form {
  display: flex;
  flex-direction: column;
  gap: 0.6rem;
}

.image-form label {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.preview {
  display: flex;
  gap: 0.75rem;
  align-items: center;
}

.preview img {
  width: 27px;
  height: 50px;
  border: 1px solid #a07c45;
  border-radius: 3px;
  background: #000;
}

.preview p {
  margin: 0;
  font-size: 12px;
  color: var(--muted);
}
</style>
