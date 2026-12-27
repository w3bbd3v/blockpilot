<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  listDataSources, createDataSource, displayDataSource, describeLabels,
  type DataSource, type NewDataSource,
} from '../api/dataSourceApi'
import { errorMessage } from '../errorMessage'
import { useDisplayRateLimit } from '../rateLimits'
import DataSourceForm from './DataSourceForm.vue'

const display = useDisplayRateLimit()
const sources = ref<DataSource[]>([])
const status = ref('')

onMounted(async () => {
  try {
    sources.value = await listDataSources()
  } catch (e) {
    status.value = errorMessage(e)
  }
})

async function add(source: NewDataSource): Promise<boolean> {
  status.value = ''
  try {
    sources.value.push(await createDataSource(source))
    return true
  } catch (e) {
    status.value = errorMessage(e)
    return false
  }
}

async function show(id: string) {
  status.value = ''
  try {
    await displayDataSource(id)
    status.value = 'Displaying on BlockClock'
  } catch (e) {
    display.showError(e, status)
  }
}
</script>

<template>
  <section class="sources-section">
    <h2>Data Sources</h2>

    <DataSourceForm :save="add" />

    <ul v-if="sources.length" class="source-list">
      <li v-for="s in sources" :key="s.id">
        <span>
          {{ s.name }}
          <small v-if="describeLabels(s)" class="labels-summary">{{ describeLabels(s) }}</small>
        </span>
        <button :disabled="display.busy.value" @click="show(s.id)">Display</button>
      </li>
    </ul>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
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
</style>
