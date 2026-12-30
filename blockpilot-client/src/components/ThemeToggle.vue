<script setup lang="ts">
import { computed } from 'vue'
import type { Theme } from '../theme'

const theme = defineModel<Theme>({ required: true })
const other = computed<Theme>(() => (theme.value === 'dark' ? 'light' : 'dark'))
</script>

<template>
  <button type="button" class="theme-toggle" @click="theme = other">
    <span class="icon" aria-hidden="true">{{ other === 'light' ? '☀' : '☾' }}</span>
    {{ other === 'light' ? 'Light mode' : 'Dark mode' }}
  </button>
</template>

<style scoped>
.theme-toggle {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  width: 100%;
}

.icon {
  width: 1rem;
  text-align: center;
}
</style>
