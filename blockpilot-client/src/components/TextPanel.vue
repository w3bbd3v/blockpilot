<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { showText } from '../api/displayApi'
import { DISPLAY_CELLS, countCells, fitToCells } from '../displayCells'
import { useDisplayRateLimit } from '../rateLimits'
import { useDisplayAction } from '../displayStatus'

const display = useDisplayRateLimit()
const { message, changeDisplay } = useDisplayAction(display)
const text = ref('')
const description = ref('')
const note = ref('')
const cellsUsed = computed(() => countCells(text.value))

watch(text, (value) => {
  const fitted = fitToCells(value)
  if (fitted !== value) text.value = fitted
})

async function send() {
  const shown = text.value
  const described = description.value.trim()
  const noted = note.value.trim()
  await changeDisplay(() => showText(shown, described, noted), `Showing "${shown}"`)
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
      <input
        v-model="description"
        class="description"
        name="description"
        maxlength="100"
        placeholder="Description (optional), small along the top"
        aria-label="Description"
      />
      <input
        v-model="note"
        class="note"
        name="note"
        maxlength="16"
        placeholder="Note (optional), small at the bottom right"
        aria-label="Note"
      />
    </form>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.text-form {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}

.cells {
  min-width: 2.5em;
  font-size: 0.875rem;
  color: #555;
  font-variant-numeric: tabular-nums;
}

.text-form .description,
.text-form .note {
  flex-basis: 100%;
}
</style>
