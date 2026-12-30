<script setup lang="ts">
import { onMounted } from 'vue'
import { provideCapabilities } from './capabilities'
import { provideRateLimits } from './rateLimits'
import { provideDisplayStatus } from './displayStatus'
import NowShowingPanel from './components/NowShowingPanel.vue'
import ColorPanel from './components/ColorPanel.vue'
import TextPanel from './components/TextPanel.vue'
import ImagePanel from './components/ImagePanel.vue'
import DataSourcesPanel from './components/DataSourcesPanel.vue'
import ClockDataPanel from './components/ClockDataPanel.vue'
import AdminPanel from './components/AdminPanel.vue'

// The panels rely on the BlockClock's limits, so they appear once the server has sent them.
const { capabilities, message, working, load } = provideCapabilities()
provideRateLimits()
provideDisplayStatus()

onMounted(load)
</script>

<template>
  <main>
    <h1>BlockPilot</h1>
    <template v-if="capabilities">
      <NowShowingPanel />
      <ColorPanel />
      <TextPanel />
      <ImagePanel />
      <DataSourcesPanel />
      <ClockDataPanel />
      <AdminPanel />
    </template>
    <section v-else class="loading">
      <p class="status" role="status">{{ message || 'Loading…' }}</p>
      <button v-if="message" class="retry" :disabled="working" @click="load">Retry</button>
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

.status {
  margin-top: 0.75rem;
  font-size: 0.875rem;
  color: #555;
}
</style>
