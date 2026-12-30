<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import { pickTag, pickNext, redraw } from '../api/displayApi'
import { useDisplayRateLimit } from '../rateLimits'
import { useDisplayStatus, useDisplayAction } from '../displayStatus'

const display = useDisplayRateLimit()
const { message, working, changeDisplay } = useDisplayAction(display)
const { status } = useDisplayStatus()
const tags = computed(() => status.value?.tags ?? [])
const tag = ref('')

watch(tags, (listed) => {
  if (listed.includes(tag.value)) return
  const showing = status.value?.showing ?? ''
  tag.value = listed.includes(showing) ? showing : (listed[0] ?? '')
}, { immediate: true })

const tagLabel = (option: string) => (option === status.value?.showing ? `${option} (showing)` : option)
const disabled = computed(() => working.value || display.busy.value)

const show = () => {
  const picked = tag.value
  return changeDisplay(() => pickTag(picked), `Showing ${picked}`)
}
const next = () => changeDisplay(pickNext, 'Showing the next data tag')
const redrawCurrent = () => changeDisplay(redraw, 'Redrawing the current data tag')
</script>

<template>
  <section class="clock-data-section card">
    <h2>The clock's own feeds</h2>
    <p class="hint">Only tags the clock lists can be picked.</p>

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

.clock-data-form label {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex: 1;
  min-width: 12rem;
}

.clock-data-form {
  align-items: flex-end;
}

.hint,
.no-tags {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--muted);
}
</style>
