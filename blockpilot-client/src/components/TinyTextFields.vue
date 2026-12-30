<script setup lang="ts">
import { computed, ref, watchEffect } from 'vue'
import { MAX_DESCRIPTION, MAX_NOTE, descriptionCutOffAfter } from '../tinyText'

const description = defineModel<string>('description', { required: true })
const note = defineModel<string>('note', { required: true })

const descriptionInput = ref<HTMLInputElement | null>(null)
const tooLong = computed(() => {
  const lastWord = descriptionCutOffAfter(description.value)
  return lastWord === null ? '' : `Too long for the clock's 7 cells: it would be cut off after "${lastWord}".`
})
// The form won't submit while the description can't fit.
watchEffect(() => descriptionInput.value?.setCustomValidity(tooLong.value))

defineProps<{
  /** Why the note can't be used just now, if it can't; the field is then turned off and says why. */
  noteDisabledReason?: string
}>()
</script>

<template>
  <div class="tiny-text">
    <input
      ref="descriptionInput"
      v-model="description"
      class="description"
      name="description"
      :maxlength="MAX_DESCRIPTION"
      placeholder="Description (optional), small along the top, e.g. MOCK Share Price"
      aria-label="Description"
      :aria-invalid="tooLong ? 'true' : undefined"
      aria-describedby="description-too-long"
    />
    <p v-if="tooLong" id="description-too-long" class="too-long" role="alert">{{ tooLong }}</p>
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

.too-long {
  margin: -0.25rem 0 0;
  font-size: 0.8rem;
  color: #b42318;
}
</style>
