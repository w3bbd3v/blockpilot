<script setup lang="ts">
import { computed, ref, watchEffect } from 'vue'
import { descriptionCutOffAfter, maxDescriptionLength } from '../tinyText'
import { useCapabilities } from '../capabilities'

const description = defineModel<string>('description', { required: true })
const note = defineModel<string>('note', { required: true })

const capabilities = useCapabilities()
const descriptionInput = ref<HTMLInputElement | null>(null)
const tooLong = computed(() => {
  const lastWord = descriptionCutOffAfter(description.value, capabilities)
  return lastWord === null ? '' : `Too long for the clock's ${capabilities.cells} cells: it would be cut off after "${lastWord}".`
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
      :maxlength="maxDescriptionLength(capabilities)"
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
      :maxlength="capabilities.noteMaxLength"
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
  color: var(--error);
}
</style>
