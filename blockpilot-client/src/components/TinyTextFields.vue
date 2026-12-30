<script setup lang="ts">
import { MAX_DESCRIPTION, MAX_NOTE } from '../tinyText'

const description = defineModel<string>('description', { required: true })
const note = defineModel<string>('note', { required: true })

defineProps<{
  /** Why the note can't be used just now, if it can't; the field is then turned off and says why. */
  noteDisabledReason?: string
}>()
</script>

<template>
  <div class="tiny-text">
    <input
      v-model="description"
      class="description"
      name="description"
      :maxlength="MAX_DESCRIPTION"
      placeholder="Description (optional), small along the top, e.g. MOCK Share Price"
      aria-label="Description"
    />
    <input
      v-model="note"
      class="note"
      name="note"
      :maxlength="MAX_NOTE"
      :disabled="!!noteDisabledReason"
      :placeholder="noteDisabledReason ?? 'Note (optional), small at the bottom right, e.g. Close'"
      aria-label="Note"
    />
  </div>
</template>

<style scoped>
.tiny-text {
  display: flex;
  flex-direction: column;
  flex-basis: 100%;
  gap: 0.5rem;
}

.tiny-text input {
  box-sizing: border-box;
  width: 100%;
}
</style>
