<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { setColor, showText } from './api/displayApi'
import { listDataSources, createDataSource, displayDataSource, describeLabels, type DataSource } from './api/dataSourceApi'
import { useBusyCountdown } from './useBusyCountdown'

// The BlockClock rate-limits display updates (text and data sources) together;
// its lights are not limited by them.
const lights = useBusyCountdown()
const display = useBusyCountdown()

const pickedColor = ref('#ff0000')
const colorStatus = ref('')

const presets = [
  { label: 'Red',   hex: 'FF0000' },
  { label: 'Green', hex: '00FF00' },
  { label: 'Blue',  hex: '0000FF' },
  { label: 'White', hex: 'FFFFFF' },
  { label: 'Off',   hex: '000000' },
]

async function send(hex: string) {
  colorStatus.value = ''
  try {
    await setColor(hex)
    colorStatus.value = `Sent #${hex}`
  } catch (e) {
    lights.showError(e, colorStatus)
  }
}

async function sendPicked() {
  await send(pickedColor.value.replace('#', ''))
}

const text = ref('')
const textStatus = ref('')

async function sendText() {
  textStatus.value = ''
  try {
    await showText(text.value)
    textStatus.value = `Showing "${text.value}"`
  } catch (e) {
    display.showError(e, textStatus)
  }
}

const sources = ref<DataSource[]>([])
const newName = ref('')
const newUrl = ref('')
const newFieldPath = ref('')
const newTopLabel = ref('')
const newBottomLabel = ref('')
const newCurrency = ref('')
const newShowCents = ref(false)
const sourceStatus = ref('')

onMounted(async () => {
  try {
    sources.value = await listDataSources()
  } catch (e) {
    sourceStatus.value = e instanceof Error ? e.message : 'Error'
  }
})

async function addSource() {
  sourceStatus.value = ''
  try {
    const source = await createDataSource({
      name: newName.value,
      url: newUrl.value,
      fieldPath: newFieldPath.value,
      topLabel: newTopLabel.value || null,
      bottomLabel: newBottomLabel.value || null,
      currency: newCurrency.value || null,
      showCents: newShowCents.value,
    })
    sources.value.push(source)
    newName.value = ''
    newUrl.value = ''
    newFieldPath.value = ''
    newTopLabel.value = ''
    newBottomLabel.value = ''
    newCurrency.value = ''
    newShowCents.value = false
  } catch (e) {
    sourceStatus.value = e instanceof Error ? e.message : 'Error'
  }
}

async function sendSource(id: string) {
  sourceStatus.value = ''
  try {
    await displayDataSource(id)
    sourceStatus.value = 'Displaying on BlockClock'
  } catch (e) {
    display.showError(e, sourceStatus)
  }
}
</script>

<template>
  <main>
    <h1>BlockPilot</h1>

    <section class="color-section">
      <h2>Display Color</h2>

      <div class="presets">
        <button v-for="p in presets" :key="p.hex" :disabled="lights.busy.value" @click="send(p.hex)">
          {{ p.label }}
        </button>
      </div>

      <div class="custom">
        <input type="color" v-model="pickedColor" />
        <button :disabled="lights.busy.value" @click="sendPicked">Set</button>
      </div>

      <p v-if="colorStatus" class="status" role="status">{{ colorStatus }}</p>
    </section>

    <section class="text-section">
      <h2>Display Text</h2>

      <form class="text-form" @submit.prevent="sendText">
        <input v-model="text" placeholder="Text (7 characters fit)" required />
        <button type="submit" :disabled="display.busy.value">Show</button>
      </form>

      <p v-if="textStatus" class="status" role="status">{{ textStatus }}</p>
    </section>

    <section class="sources-section">
      <h2>Data Sources</h2>

      <form class="source-form" @submit.prevent="addSource">
        <input v-model="newName" name="name" placeholder="Name" required />
        <input v-model="newUrl" name="url" type="url" placeholder="URL" required />
        <input v-model="newFieldPath" name="fieldPath" placeholder="Field path" required />
        <fieldset class="labels">
          <legend>Clock labels (optional)</legend>
          <input v-model="newTopLabel" name="topLabel" maxlength="4" placeholder="Top, e.g. AAPL" aria-label="Top label" />
          <input v-model="newBottomLabel" name="bottomLabel" maxlength="4" placeholder="Bottom, e.g. USD" aria-label="Bottom label" />
          <input v-model="newCurrency" name="currency" maxlength="1" placeholder="Currency, e.g. $" aria-label="Currency" />
        </fieldset>
        <label class="cents">
          <input v-model="newShowCents" name="showCents" type="checkbox" />
          Always show cents
        </label>
        <button type="submit">Add</button>
      </form>

      <ul v-if="sources.length" class="source-list">
        <li v-for="s in sources" :key="s.id">
          <span>
            {{ s.name }}
            <small v-if="describeLabels(s)" class="labels-summary">{{ describeLabels(s) }}</small>
          </span>
          <button :disabled="display.busy.value" @click="sendSource(s.id)">Display</button>
        </li>
      </ul>

      <p v-if="sourceStatus" class="status" role="status">{{ sourceStatus }}</p>
    </section>
  </main>
</template>

<style>
body {
  font-family: system-ui, sans-serif;
  max-width: 480px;
  margin: 2rem auto;
  padding: 0 1rem;
}

h1 { margin-bottom: 0.25rem; }

.presets {
  display: flex;
  gap: 0.5rem;
  flex-wrap: wrap;
  margin-bottom: 1rem;
}

.custom,
.text-form {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}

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

.labels-summary {
  margin-left: 0.5rem;
  color: #555;
  font-family: ui-monospace, monospace;
}

.source-list {
  list-style: none;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.source-list li {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.status {
  margin-top: 0.75rem;
  font-size: 0.875rem;
  color: #555;
}
</style>
