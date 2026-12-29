<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { showText } from '../api/displayApi'
import { DISPLAY_CELLS, countCells, fitToCells } from '../displayCells'
import { useDisplayRateLimit } from '../rateLimits'
import { useStatusAction } from '../useStatusAction'
import { useDisplayStatus } from '../displayStatus'

const display = useDisplayRateLimit()
const { message, run } = useStatusAction(display)
const { refresh } = useDisplayStatus()
const text = ref('')
const cellsUsed = computed(() => countCells(text.value))

watch(text, (value) => {
  const fitted = fitToCells(value)
  if (fitted !== value) text.value = fitted
})

async function send() {
  const shown = text.value
  if (await run(() => showText(shown), `Showing "${shown}"`)) await refresh()
}
</script>

<template>
  <section class="text-section">
    <h2>Display Text</h2>

    <form class="text-form" @submit.prevent="send">
      <input v-model="text" placeholder="Text" aria-describedby="text-cells" required />
      <span id="text-cells" class="cells" :aria-label="`${cellsUsed} of ${DISPLAY_CELLS} display cells used`">
        {{ cellsUsed }}/{{ DISPLAY_CELLS }}
      </span>
      <button type="submit" :disabled="display.busy.value">Show</button>
    </form>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.text-form {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.cells {
  min-width: 2.5em;
  font-size: 0.875rem;
  color: #555;
  font-variant-numeric: tabular-nums;
}
</style>
