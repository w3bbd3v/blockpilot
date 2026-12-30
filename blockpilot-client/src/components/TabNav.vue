<script setup lang="ts">
import { ref } from 'vue'

export interface Tab {
  id: string
  label: string
}

const props = defineProps<{ tabs: readonly Tab[] }>()
const active = defineModel<string>({ required: true })
const tablist = ref<HTMLElement | null>(null)

// The arrow keys move between tabs either way, since the list runs across the top on narrow screens.
const KEY_STEPS: Record<string, (index: number, count: number) => number> = {
  ArrowDown: (index, count) => (index + 1) % count,
  ArrowRight: (index, count) => (index + 1) % count,
  ArrowUp: (index, count) => (index - 1 + count) % count,
  ArrowLeft: (index, count) => (index - 1 + count) % count,
  Home: () => 0,
  End: (_, count) => count - 1,
}

function moveWithKeys(event: KeyboardEvent, index: number) {
  const step = KEY_STEPS[event.key]
  if (!step) return
  event.preventDefault()
  const next = props.tabs[step(index, props.tabs.length)].id
  active.value = next
  tablist.value?.querySelector<HTMLElement>(`#tab-${next}`)?.focus()
}
</script>

<template>
  <div ref="tablist" class="tab-nav" role="tablist" aria-label="Sections" aria-orientation="vertical">
    <button
      v-for="(tab, index) in tabs"
      :id="`tab-${tab.id}`"
      :key="tab.id"
      type="button"
      role="tab"
      class="tab"
      :aria-selected="tab.id === active"
      :aria-controls="`panel-${tab.id}`"
      :tabindex="tab.id === active ? 0 : -1"
      @click="active = tab.id"
      @keydown="moveWithKeys($event, index)"
    >
      {{ tab.label }}
    </button>
  </div>
</template>

<style scoped>
.tab-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.tab {
  display: flex;
  align-items: center;
  gap: 0.6rem;
  width: 100%;
  border: none;
  color: var(--muted);
  text-align: left;
}

.tab::before {
  content: '';
  width: 6px;
  height: 6px;
  border-radius: 50%;
}

.tab[aria-selected='true'] {
  background: var(--nav-active);
  color: var(--text);
  font-weight: 600;
}

.tab[aria-selected='true']::before {
  background: var(--accent);
}

@media (max-width: 760px) {
  .tab-nav {
    flex-direction: row;
    overflow-x: auto;
  }

  .tab {
    width: auto;
    white-space: nowrap;
  }
}
</style>
