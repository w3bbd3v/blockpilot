<script setup lang="ts">
import { provideRateLimits } from './rateLimits'
import { provideDisplayStatus } from './displayStatus'
import NowShowingPanel from './components/NowShowingPanel.vue'
import ColorPanel from './components/ColorPanel.vue'
import TextPanel from './components/TextPanel.vue'
import ImagePanel from './components/ImagePanel.vue'
import DataSourcesPanel from './components/DataSourcesPanel.vue'
import ClockDataPanel from './components/ClockDataPanel.vue'
import AdminPanel from './components/AdminPanel.vue'

provideRateLimits()
provideDisplayStatus()
</script>

<template>
  <main>
    <h1>BlockPilot</h1>
    <NowShowingPanel />
    <ColorPanel />
    <TextPanel />
    <ImagePanel />
    <DataSourcesPanel />
    <ClockDataPanel />
    <AdminPanel />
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
