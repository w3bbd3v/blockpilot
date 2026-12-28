<script setup lang="ts">
import { reactive } from 'vue'
import type { NewDataSource } from '../api/dataSourceApi'

const props = defineProps<{
  /** Saves the source and resolves to whether it was saved, so the form knows to clear. */
  save: (source: NewDataSource) => Promise<boolean>
}>()

const blankSource = () => ({
  name: '',
  url: '',
  fieldPath: '',
  topLabel: '',
  bottomLabel: '',
  currency: '',
  showCents: false,
  smallCents: false,
})

const form = reactive(blankSource())

async function submit() {
  const saved = await props.save({
    ...form,
    topLabel: form.topLabel || null,
    bottomLabel: form.bottomLabel || null,
    currency: form.currency || null,
  })
  if (saved) Object.assign(form, blankSource())
}
</script>

<template>
  <form class="source-form" @submit.prevent="submit">
    <input v-model="form.name" name="name" placeholder="Name" required />
    <input v-model="form.url" name="url" type="url" placeholder="URL" required />
    <input v-model="form.fieldPath" name="fieldPath" placeholder="Field path" required />
    <fieldset class="labels">
      <legend>Clock labels (optional)</legend>
      <input v-model="form.topLabel" name="topLabel" maxlength="4" placeholder="Top, e.g. MOCK" aria-label="Top label" />
      <input v-model="form.bottomLabel" name="bottomLabel" maxlength="4" placeholder="Bottom, e.g. USD" aria-label="Bottom label" />
      <input v-model="form.currency" name="currency" maxlength="1" placeholder="Currency, e.g. $" aria-label="Currency" />
    </fieldset>
    <label class="cents">
      <input v-model="form.smallCents" name="smallCents" type="checkbox" />
      Small cents in the last cell, like the clock's own prices
    </label>
    <label class="cents">
      <input v-model="form.showCents" name="showCents" type="checkbox" :disabled="form.smallCents" />
      Always show cents
    </label>
    <button type="submit">Add</button>
  </form>
</template>

<style scoped>
.source-form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.labels {
  display: flex;
  gap: 0.5rem;
  border: 1px solid #ccc;
  padding: 0.5rem;
}

.labels input {
  flex: 1;
  min-width: 0;
}

.labels input[name="topLabel"],
.labels input[name="bottomLabel"] {
  text-transform: uppercase;
}

.cents {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
</style>
