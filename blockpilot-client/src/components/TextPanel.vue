<script setup lang="ts">
import { ref } from 'vue'
import { showText } from '../api/displayApi'
import { useDisplayRateLimit } from '../rateLimits'

const display = useDisplayRateLimit()
const text = ref('')
const status = ref('')

async function send() {
  status.value = ''
  try {
    await showText(text.value)
    status.value = `Showing "${text.value}"`
  } catch (e) {
    display.showError(e, status)
  }
}
</script>

<template>
  <section class="text-section">
    <h2>Display Text</h2>

    <form class="text-form" @submit.prevent="send">
      <input v-model="text" placeholder="Text (7 characters fit)" required />
      <button type="submit" :disabled="display.busy.value">Show</button>
    </form>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
.text-form {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
</style>
