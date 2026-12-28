<script setup lang="ts">
import { ref } from 'vue'
import { setColor, flashLights } from '../api/displayApi'
import { useLightsRateLimit } from '../rateLimits'

const presets = [
  { label: 'Red',   hex: 'FF0000' },
  { label: 'Green', hex: '00FF00' },
  { label: 'Blue',  hex: '0000FF' },
  { label: 'White', hex: 'FFFFFF' },
  { label: 'Off',   hex: '000000' },
]

const lights = useLightsRateLimit()
const pickedColor = ref('#ff0000')
const status = ref('')

async function send(hex: string) {
  status.value = ''
  try {
    await setColor(hex)
    status.value = `Sent #${hex}`
  } catch (e) {
    lights.showError(e, status)
  }
}

async function flash() {
  status.value = ''
  try {
    status.value = (await flashLights())
      ? 'Flashed the lights.'
      : 'Flashing is off on the BlockClock. Turn on "Flash Lights When Changing" in its settings.'
  } catch (e) {
    lights.showError(e, status)
  }
}
</script>

<template>
  <section class="color-section">
    <h2>Display Color</h2>

    <div class="presets">
      <button v-for="p in presets" :key="p.hex" :disabled="lights.busy.value" @click="send(p.hex)">
        {{ p.label }}
      </button>
    </div>

    <div class="custom">
      <input type="color" v-model="pickedColor" />
      <button :disabled="lights.busy.value" @click="send(pickedColor.replace('#', ''))">Set</button>
      <button class="flash" :disabled="lights.busy.value" @click="flash">Flash</button>
    </div>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
.presets {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.custom {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
</style>
