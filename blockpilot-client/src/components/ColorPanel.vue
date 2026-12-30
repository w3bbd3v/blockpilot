<script setup lang="ts">
import { ref } from 'vue'
import { setColor, flashLights } from '../api/displayApi'
import { useLightsRateLimit } from '../rateLimits'
import { useStatusAction } from '../useStatusAction'

const presets = [
  { label: 'Red',   hex: 'FF0000' },
  { label: 'Green', hex: '00FF00' },
  { label: 'Blue',  hex: '0000FF' },
  { label: 'White', hex: 'FFFFFF' },
  { label: 'Off',   hex: '000000' },
]

const lights = useLightsRateLimit()
const { message, run } = useStatusAction(lights)
const pickedColor = ref('#ff0000')

const send = (hex: string) => run(() => setColor(hex), `Sent #${hex}`)

const flash = () => run(flashLights, (flashed) => flashed
  ? 'Flashed the lights.'
  : 'Flashing is off on the BlockClock. Turn on "Flash Lights When Changing" in its settings.')
</script>

<template>
  <section class="color-section card">
    <h2>Color</h2>

    <div class="presets">
      <button
        v-for="p in presets"
        :key="p.hex"
        class="swatch"
        :style="{ '--swatch': `#${p.hex}` }"
        :disabled="lights.busy.value"
        @click="send(p.hex)"
      >
        {{ p.label }}
      </button>
    </div>

    <div class="custom">
      <input type="color" v-model="pickedColor" aria-label="Custom color" />
      <button :disabled="lights.busy.value" @click="send(pickedColor.replace('#', ''))">Set</button>
      <button class="flash" :disabled="lights.busy.value" @click="flash">Flash</button>
    </div>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.presets {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.swatch {
  display: flex;
  align-items: center;
  gap: 0.4rem;
  padding: 0 10px;
}

.swatch::before {
  content: '';
  width: 14px;
  height: 14px;
  border: 1px solid var(--border);
  border-radius: 50%;
  background: var(--swatch);
}

.custom {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
</style>
