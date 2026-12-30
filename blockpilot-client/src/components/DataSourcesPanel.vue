<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  listDataSources, createDataSource, displayDataSource, describeFormat,
  type DataSource, type NewDataSource,
} from '../api/dataSourceApi'
import { useDisplayRateLimit } from '../rateLimits'
import { useDisplayAction } from '../displayStatus'
import DataSourceForm from './DataSourceForm.vue'

const display = useDisplayRateLimit()
const { message, run, changeDisplay } = useDisplayAction(display)
const sources = ref<DataSource[]>([])

onMounted(() => run(async () => {
  sources.value = await listDataSources()
}))

const add = (source: NewDataSource) => run(async () => {
  sources.value.push(await createDataSource(source))
})

const show = (id: string) => changeDisplay(() => displayDataSource(id), 'Displaying on BlockClock')
</script>

<template>
  <section class="sources-section">
    <div class="card">
      <h2>Your sources</h2>
      <ul v-if="sources.length" class="source-list">
        <li v-for="s in sources" :key="s.id">
          <span class="source-name">
            {{ s.name }}
            <small class="format-summary">{{ describeFormat(s.display) }}</small>
          </span>
          <button :disabled="display.busy.value" @click="show(s.id)">Display</button>
        </li>
      </ul>
      <p v-else class="no-sources">No sources yet. Add one to show live values on the clock.</p>
      <p v-if="message" class="status" role="status">{{ message }}</p>
    </div>

    <div class="card">
      <h2>Add a source</h2>
      <DataSourceForm :save="add" />
    </div>
  </section>
</template>

<style scoped>
/* The list and a wider form side by side, across the whole tab. */
.sources-section {
  grid-column: 1 / -1;
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1.4fr);
  gap: 16px;
  align-items: start;
}

@media (max-width: 1000px) {
  .sources-section {
    grid-template-columns: minmax(0, 1fr);
  }
}

.source-list {
  list-style: none;
  margin: 0;
  padding: 0;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.source-list li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  padding: 10px 12px;
  border: 1px solid var(--border);
  border-radius: 8px;
  background: var(--field);
}

.source-name {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-weight: 600;
}

.format-summary {
  color: var(--muted);
  font-family: var(--mono);
  font-size: 11px;
  font-weight: 400;
}

.no-sources {
  margin: 0;
  font-size: 13px;
  color: var(--muted);
}
</style>
