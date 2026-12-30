<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { provideCapabilities } from './capabilities'
import { provideRateLimits } from './rateLimits'
import { provideDisplayStatus } from './displayStatus'
import { useTheme } from './theme'
import TabNav from './components/TabNav.vue'
import ThemeToggle from './components/ThemeToggle.vue'
import NowShowingPanel from './components/NowShowingPanel.vue'
import ColorPanel from './components/ColorPanel.vue'
import TextPanel from './components/TextPanel.vue'
import ImagePanel from './components/ImagePanel.vue'
import DataSourcesPanel from './components/DataSourcesPanel.vue'
import ClockDataPanel from './components/ClockDataPanel.vue'
import AdminPanel from './components/AdminPanel.vue'

const TABS = [
  { id: 'display', label: 'Display', intro: 'Lights, text and images, sent straight to the clock.', panels: [ColorPanel, TextPanel, ImagePanel] },
  { id: 'sources', label: 'Data sources', intro: 'Live values from any HTTP endpoint, formatted for the clock.', panels: [DataSourcesPanel] },
  { id: 'clock', label: 'BlockClock data', intro: "Hand the display back to the clock's own feeds.", panels: [ClockDataPanel] },
  { id: 'admin', label: 'Admin', intro: 'Updates, firmware and power.', panels: [AdminPanel] },
]

// The panels rely on the BlockClock's limits, so they appear once the server has sent them.
const { capabilities, message, working, load } = provideCapabilities()
provideRateLimits()
provideDisplayStatus()
const theme = useTheme()
// Every tab stays mounted and is only hidden, so forms, lists and messages survive switching tabs.
const activeTab = ref(TABS[0].id)

onMounted(load)
</script>

<template>
  <div class="app">
    <nav class="sidebar" aria-label="BlockPilot">
      <span class="brand">
        <svg class="logo" viewBox="0 0 24 24" aria-hidden="true">
          <circle cx="12" cy="12" r="9" />
          <path d="M12 3v6M12 15v6M3 12h6M15 12h6" />
        </svg>
        BlockPilot
      </span>
      <ThemeToggle v-model="theme" />
      <TabNav v-if="capabilities" v-model="activeTab" :tabs="TABS" />
    </nav>

    <main class="content">
      <template v-if="capabilities">
        <header class="now-showing-bar">
          <NowShowingPanel />
        </header>
        <div
          v-for="tab in TABS"
          v-show="tab.id === activeTab"
          :id="`panel-${tab.id}`"
          :key="tab.id"
          class="tab-panel"
          role="tabpanel"
          :aria-labelledby="`tab-${tab.id}`"
        >
          <h1>{{ tab.label }}</h1>
          <p class="tab-intro">{{ tab.intro }}</p>
          <div class="cards">
            <component :is="panel" v-for="(panel, index) in tab.panels" :key="index" />
          </div>
        </div>
      </template>
      <section v-else class="loading">
        <p class="status" role="status">{{ message || 'Loading…' }}</p>
        <button v-if="message" class="retry" :disabled="working" @click="load">Retry</button>
      </section>
    </main>
  </div>
</template>

<style scoped>
.app {
  display: grid;
  grid-template-columns: 220px minmax(0, 1fr);
  min-height: 100vh;
}

.sidebar {
  position: sticky;
  top: 0;
  height: 100vh;
  display: flex;
  flex-direction: column;
  gap: 20px;
  padding: 24px 16px;
  border-right: 1px solid var(--border);
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 4px;
  font-size: 16px;
  font-weight: 700;
}

.logo {
  width: 22px;
  height: 22px;
  fill: none;
  stroke: var(--accent);
  stroke-width: 2;
  stroke-linecap: round;
}

/* Now Showing stays in view above whichever tab is open. */
.now-showing-bar {
  position: sticky;
  top: 0;
  z-index: 1;
  padding: 16px 32px;
  border-bottom: 1px solid var(--border);
  background: var(--bg);
}

.tab-panel {
  padding: 24px 32px 48px;
}

.tab-panel h1 {
  margin: 0;
  font-size: 22px;
}

.tab-intro {
  margin: 4px 0 20px;
  color: var(--muted);
}

.cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 16px;
  align-items: start;
}

.loading {
  padding: 32px;
}

/* On small screens the tabs run across the top, and Now Showing scrolls away to leave room. */
@media (max-width: 760px) {
  .app {
    grid-template-columns: minmax(0, 1fr);
  }

  .sidebar {
    position: static;
    height: auto;
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    padding: 12px 16px;
    border-right: none;
    border-bottom: 1px solid var(--border);
  }

  .sidebar :deep(.theme-toggle) {
    width: auto;
  }

  .sidebar :deep(.tab-nav) {
    flex-basis: 100%;
  }

  .now-showing-bar,
  .tab-panel {
    padding-inline: 16px;
  }
}

@media (max-width: 760px), (max-height: 640px) {
  .now-showing-bar {
    position: static;
  }
}
</style>
