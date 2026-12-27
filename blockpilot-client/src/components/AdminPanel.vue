<script setup lang="ts">
import { ref } from 'vue'
import { reboot } from '../api/adminApi'
import { errorMessage } from '../errorMessage'

const confirming = ref(false)
const rebooting = ref(false)
const status = ref('')

async function confirmReboot() {
  confirming.value = false
  rebooting.value = true
  status.value = ''
  try {
    await reboot()
    status.value = 'Rebooting. The BlockClock will be back in a moment.'
  } catch (e) {
    status.value = errorMessage(e)
  } finally {
    rebooting.value = false
  }
}
</script>

<template>
  <section class="admin-section">
    <h2>Admin</h2>

    <div v-if="confirming" class="confirm" role="group" aria-label="Confirm reboot">
      <span>Reboot the BlockClock?</span>
      <button class="confirm-reboot" @click="confirmReboot">Reboot</button>
      <button class="cancel" @click="confirming = false">Cancel</button>
    </div>
    <button v-else class="reboot" :disabled="rebooting" @click="confirming = true; status = ''">
      Reboot BlockClock
    </button>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
.confirm {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
</style>
