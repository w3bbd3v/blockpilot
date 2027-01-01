<script setup lang="ts">
import { ref, onMounted } from 'vue'
import {
  listDataSources, createDataSource, updateDataSource, deleteDataSource, displayDataSource, describeFormat,
  type DataSource, type NewDataSource,
} from '../api/dataSourceApi'
import { useDisplayRateLimit } from '../rateLimits'
import { useDisplayAction } from '../displayStatus'
import DataSourceForm from './DataSourceForm.vue'

const display = useDisplayRateLimit()
const { status, message, working, run, changeDisplay } = useDisplayAction(display)
const sources = ref<DataSource[]>([])
const editing = ref<DataSource | null>(null)
const confirmingDelete = ref<string | null>(null)

onMounted(() => run(async () => {
  sources.value = await listDataSources()
}))

const add = (source: NewDataSource) => run(async () => {
  sources.value.push(await createDataSource(source))
})

async function update(changes: NewDataSource) {
  const { id } = editing.value!
  const updated = await run(async () => {
    const saved = await updateDataSource(id, changes)
    sources.value = sources.value.map((source) => (source.id === id ? saved : source))
    return saved
  }, (saved) => `Saved ${saved.name}`)
  if (updated) stopEditing(id)
  return updated
}

async function remove({ id, name }: DataSource) {
  const deleted = await run(() => deleteDataSource(id), `Deleted ${name}`)
  confirmingDelete.value = null
  if (!deleted) return
  sources.value = sources.value.filter((source) => source.id !== id)
  stopEditing(id)
}

function edit(source: DataSource) {
  status.value = ''
  editing.value = source
}

function askToDelete(id: string) {
  status.value = ''
  confirmingDelete.value = id
}

// Another source may have been opened while this one was being saved or deleted.
function stopEditing(id: string) {
  if (editing.value?.id === id) editing.value = null
}

const show = (id: string) => changeDisplay(() => displayDataSource(id), 'Displaying on BlockClock')
</script>

<template>
  <section class="sources-section">
    <div class="card">
      <h2>Your sources</h2>
      <ul v-if="sources.length" class="source-list">
        <li v-for="s in sources" :key="s.id">
          <template v-if="confirmingDelete === s.id">
            <span class="source-name">Delete {{ s.name }}?</span>
            <div class="source-actions">
              <button class="confirm-delete danger" :disabled="working" @click="remove(s)">Delete</button>
              <button class="cancel-delete" @click="confirmingDelete = null">Cancel</button>
            </div>
          </template>
          <template v-else>
            <span class="source-name">
              {{ s.name }}
              <small class="format-summary">{{ describeFormat(s.display) }}</small>
            </span>
            <div class="source-actions">
              <button :disabled="display.busy.value" @click="show(s.id)">Display</button>
              <button class="edit" :aria-label="`Edit ${s.name}`" @click="edit(s)">Edit</button>
              <button class="delete" :aria-label="`Delete ${s.name}`" @click="askToDelete(s.id)">Delete</button>
            </div>
          </template>
        </li>
      </ul>
      <p v-else class="no-sources">No sources yet. Add one to show live values on the clock.</p>
      <p v-if="message" class="status" role="status">{{ message }}</p>
    </div>

    <div v-if="editing" class="card edit-card">
      <h2>Edit {{ editing.name }}</h2>
      <DataSourceForm :key="editing.id" :source="editing" :save="update" @cancel="editing = null" />
    </div>
    <!-- Only hidden while editing, so a half-typed new source is still there afterwards. -->
    <div v-show="!editing" class="card add-card">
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
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 0.5rem;
  padding: 10px 12px;
  border: 1px solid var(--border);
  border-radius: 8px;
  background: var(--field);
}

.source-actions {
  display: flex;
  gap: 0.5rem;
}

.source-name {
  flex: 1 1 9rem;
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
