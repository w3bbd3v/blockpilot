<script setup lang="ts">
import { reactive, computed, ref, nextTick, onMounted, watch } from 'vue'
import { CENTS_STYLES, type CentsStyle, type DataSource, type NewDataSource } from '../api/dataSourceApi'
import { LABEL_PRESETS, matchingPreset, presetFields, suggestedDescription } from '../labelPresets'
import { tinyTextOrNull } from '../tinyText'
import { useCapabilities } from '../capabilities'
import TinyTextFields from './TinyTextFields.vue'

const props = defineProps<{
  /** The source to change; without one, the form adds a new source. */
  source?: DataSource
  /** Saves the source and resolves to whether it was saved, so the form knows to clear. */
  save: (source: NewDataSource) => Promise<boolean>
}>()

const emit = defineEmits<{ cancel: [] }>()

const blankSource = () => ({
  name: '',
  url: '',
  fieldPath: '',
  topLabel: '',
  bottomLabel: '',
  description: '',
  note: '',
  currency: '',
  cents: 'TRIM' as CentsStyle,
})

const fieldsOf = ({ name, url, fieldPath, display }: DataSource) => ({
  name,
  url,
  fieldPath,
  topLabel: display.topLabel ?? '',
  bottomLabel: display.bottomLabel ?? '',
  description: display.description ?? '',
  note: display.note ?? '',
  currency: display.currency ?? '',
  cents: display.cents ?? 'TRIM',
})

const { pairLabelMaxLength, currencyLength } = useCapabilities()
const form = reactive(props.source ? fieldsOf(props.source) : blankSource())
const nameInput = ref<HTMLInputElement | null>(null)
const topLabelInput = ref<HTMLInputElement | null>(null)

const NO_PRESET = ''

const preset = computed({
  get: () => matchingPreset(form)?.id ?? NO_PRESET,
  set: (id: string) => {
    const chosen = LABEL_PRESETS.find((option) => option.id === id)
    Object.assign(form, presetFields(chosen))
    if (chosen && !form.topLabel) nextTick(() => topLabelInput.value?.focus())
  },
})

const topLabelHint = computed(() => matchingPreset(form)?.topLabelHint ?? 'Top, e.g. MOCK')

// Small cents are drawn over the whole last cell after the text, which wipes the note out.
const noteBlocked = computed(() => form.cents === 'SMALL')
const noteDisabledReason = computed(() => (noteBlocked.value ? 'No note with small cents: they use the same cell' : undefined))

// A preset's suggested description follows the symbol, until the description is changed by hand.
const suggestion = computed(() => suggestedDescription(form))
watch(suggestion, (next, previous) => {
  if (form.description === previous) form.description = next
})

onMounted(() => {
  if (props.source) nameInput.value?.focus()
})

async function submit() {
  const saved = await props.save({
    name: form.name,
    url: form.url,
    fieldPath: form.fieldPath,
    display: {
      topLabel: form.topLabel || null,
      bottomLabel: form.bottomLabel || null,
      description: tinyTextOrNull(form.description),
      note: noteBlocked.value ? null : tinyTextOrNull(form.note),
      currency: form.currency || null,
      cents: form.cents,
    },
  })
  if (saved) Object.assign(form, blankSource())
}
</script>

<template>
  <form class="source-form" @submit.prevent="submit">
    <input ref="nameInput" v-model="form.name" name="name" placeholder="Name" aria-label="Name" required />
    <input v-model="form.url" name="url" type="url" placeholder="URL" aria-label="URL" required />
    <input v-model="form.fieldPath" name="fieldPath" placeholder="Field path" aria-label="Field path" required />
    <fieldset class="labels">
      <legend>Clock labels (optional)</legend>
      <label class="preset">
        Preset
        <select v-model="preset" name="preset">
          <option :value="NO_PRESET">None</option>
          <option v-for="option in LABEL_PRESETS" :key="option.id" :value="option.id">{{ option.name }}</option>
        </select>
      </label>
      <input
        ref="topLabelInput"
        v-model="form.topLabel"
        name="topLabel"
        :maxlength="pairLabelMaxLength"
        :placeholder="topLabelHint"
        aria-label="Top label"
        :required="!!form.bottomLabel"
      />
      <input v-model="form.bottomLabel" name="bottomLabel" :maxlength="pairLabelMaxLength" placeholder="Bottom, e.g. USD" aria-label="Bottom label" />
      <input v-model="form.currency" name="currency" :maxlength="currencyLength" placeholder="Currency, e.g. $" aria-label="Currency" />
      <TinyTextFields
        v-model:description="form.description"
        v-model:note="form.note"
        :note-disabled-reason="noteDisabledReason"
      />
    </fieldset>
    <label class="cents">
      Cents
      <select v-model="form.cents" name="cents">
        <option v-for="style in CENTS_STYLES" :key="style.value" :value="style.value">{{ style.label }}</option>
      </select>
    </label>
    <div class="form-actions">
      <button type="submit">{{ source ? 'Save changes' : 'Add source' }}</button>
      <button v-if="source" type="button" class="cancel" @click="emit('cancel')">Cancel</button>
    </div>
  </form>
</template>

<style scoped>
.source-form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.labels {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin: 0;
  padding: 0.75rem;
}

.labels input {
  flex: 1;
  min-width: 0;
}

.preset {
  display: flex;
  flex-basis: 100%;
  gap: 0.5rem;
  align-items: center;
}

.labels input[name="topLabel"],
.labels input[name="bottomLabel"] {
  text-transform: uppercase;
}

.form-actions {
  display: flex;
  gap: 0.5rem;
}

.form-actions button[type='submit'] {
  flex: 1;
}

.cents {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

.cents select,
.preset select {
  flex: 1;
  min-width: 0;
}
</style>
