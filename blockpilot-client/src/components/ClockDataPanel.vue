<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { pickTag, pickNext, redraw } from '../api/displayApi'
import { useDisplayRateLimit } from '../rateLimits'
import { useStatusAction } from '../useStatusAction'
import { useDisplayStatus } from '../displayStatus'

const display = useDisplayRateLimit()
const { message, working, run } = useStatusAction(display)
const { status, refresh } = useDisplayStatus()
const tags = computed(() => status.value?.tags ?? [])
const tag = ref('')

watch(tags, (listed) => {
  if (listed.includes(tag.value)) return
  const showing = status.value?.showing ?? ''
  tag.value = listed.includes(showing) ? showing : (listed[0] ?? '')
}, { immediate: true })

const tagLabel = (option: string) => (option === status.value?.showing ? `${option} (showing)` : option)
const disabled = computed(() => working.value || display.busy.value)

async function send(action: () => Promise<void>, success: string) {
  if (await run(action, success)) await refresh()
}

const show = () => {
  const picked = tag.value
  return send(() => pickTag(picked), `Showing ${picked}`)
}
const next = () => send(pickNext, 'Showing the next data tag')
const redrawCurrent = () => send(redraw, 'Redrawing the current data tag')
</script>

<template>
  <section class="clock-data-section">
    <h2>BlockClock Data</h2>

    <form v-if="tags.length" class="clock-data-form" @submit.prevent="show">
      <label>
        Data tag
        <select v-model="tag" name="tag">
          <option v-for="option in tags" :key="option" :value="option">{{ tagLabel(option) }}</option>
        </select>
      </label>
      <button type="submit" class="show" :disabled="disabled">Show</button>
    </form>
    <p v-else class="no-tags">The BlockClock hasn't listed any data tags.</p>

    <div class="clock-data-actions">
      <button class="next" :disabled="disabled" @click="next">Next tag</button>
      <button class="redraw" :disabled="disabled" @click="redrawCurrent">Redraw</button>
    </div>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.clock-data-form,
.clock-data-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}

.clock-data-actions {
  margin-top: 0.5rem;
}

.no-tags {
  font-size: 0.875rem;
  color: #555;
}
</style>
