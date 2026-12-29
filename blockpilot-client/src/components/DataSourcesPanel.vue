<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  listDataSources, createDataSource, displayDataSource, describeFormat,
  type DataSource, type NewDataSource,
} from '../api/dataSourceApi'
import { useDisplayRateLimit } from '../rateLimits'
import { useStatusAction } from '../useStatusAction'
import { useDisplayStatus } from '../displayStatus'
import DataSourceForm from './DataSourceForm.vue'

const display = useDisplayRateLimit()
const { message, run } = useStatusAction(display)
const { refresh } = useDisplayStatus()
const sources = ref<DataSource[]>([])

onMounted(() => run(async () => {
  sources.value = await listDataSources()
}))

const add = (source: NewDataSource) => run(async () => {
  sources.value.push(await createDataSource(source))
})

async function show(id: string) {
  if (await run(() => displayDataSource(id), 'Displaying on BlockClock')) await refresh()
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
          <small class="format-summary">{{ describeFormat(s) }}</small>
        </span>
        <button :disabled="display.busy.value" @click="show(s.id)">Display</button>
      </li>
    </ul>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.format-summary {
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
