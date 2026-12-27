<script setup lang="ts">
import { provideRateLimits } from './rateLimits'
import ColorPanel from './components/ColorPanel.vue'
import TextPanel from './components/TextPanel.vue'
import DataSourcesPanel from './components/DataSourcesPanel.vue'

provideRateLimits()
</script>

<template>
  <main>
    <h1>BlockPilot</h1>
    <ColorPanel />
    <TextPanel />
    <DataSourcesPanel />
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
