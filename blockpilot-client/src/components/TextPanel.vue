<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { showText } from '../api/displayApi'
import { countCells, fitToCells } from '../displayCells'
import { useCapabilities } from '../capabilities'
import { useDisplayRateLimit } from '../rateLimits'
import { useDisplayAction } from '../displayStatus'
import { tinyTextOrNull } from '../tinyText'
import TinyTextFields from './TinyTextFields.vue'

const { cells } = useCapabilities()
const display = useDisplayRateLimit()
const { message, changeDisplay } = useDisplayAction(display)
const text = ref('')
const description = ref('')
const note = ref('')
const cellsUsed = computed(() => countCells(text.value))

watch(text, (value) => {
  const fitted = fitToCells(value, cells)
  if (fitted !== value) text.value = fitted
})

async function send() {
  const shown = text.value
  const described = tinyTextOrNull(description.value)
  const noted = tinyTextOrNull(note.value)
  await changeDisplay(() => showText(shown, described, noted), `Showing "${shown}"`)
}
</script>

<template>
  <section class="text-section card">
    <h2>Text</h2>

    <form class="text-form" @submit.prevent="send">
      <div class="text-row">
        <input v-model="text" class="text" placeholder="Text, e.g. HODL" aria-label="Text" aria-describedby="text-cells" required />
        <span id="text-cells" class="cells" :aria-label="`${cellsUsed} of ${cells} display cells used`">
          {{ cellsUsed }}/{{ cells }}
        </span>
      </div>
      <TinyTextFields v-model:description="description" v-model:note="note" />
      <button type="submit" :disabled="display.busy.value">Show on clock</button>
    </form>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.text-form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.text-row {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.text {
  flex: 1;
  min-width: 0;
  font-family: var(--mono);
  letter-spacing: 0.1em;
}

.text::placeholder {
  font-family: inherit;
  letter-spacing: normal;
}

.cells {
  min-width: 2.5em;
  font-family: var(--mono);
  font-size: 12px;
  color: var(--muted);
  font-variant-numeric: tabular-nums;
}
</style>
