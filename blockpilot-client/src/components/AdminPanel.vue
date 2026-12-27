<script setup lang="ts">
import { ref } from 'vue'
import { reboot, pauseUpdates } from '../api/adminApi'
import { errorMessage } from '../errorMessage'

const confirmingReboot = ref(false)
const working = ref(false)
const status = ref('')

async function run(action: () => Promise<void>, done: string) {
  confirmingReboot.value = false
  working.value = true
  status.value = ''
  try {
    await action()
    status.value = done
  } catch (e) {
    status.value = errorMessage(e)
  } finally {
    working.value = false
  }
}

function askToReboot() {
  status.value = ''
  confirmingReboot.value = true
}
</script>

<template>
  <section class="admin-section">
    <h2>Admin</h2>

    <div v-if="confirmingReboot" class="confirm" role="group" aria-label="Confirm reboot">
      <span>Reboot the BlockClock?</span>
      <button class="confirm-reboot" @click="run(reboot, 'Rebooting. The BlockClock will be back in a moment.')">
        Reboot
      </button>
      <button class="cancel" @click="confirmingReboot = false">Cancel</button>
    </div>
    <div v-else class="actions">
      <button
        class="pause"
        :disabled="working"
        @click="run(pauseUpdates, 'Updates paused. The BlockClock now changes only when you send it something.')"
      >
        Pause updates
      </button>
      <button class="reboot" :disabled="working" @click="askToReboot">Reboot BlockClock</button>
    </div>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
.actions,
.confirm {
  display: flex;
  gap: 0.5rem;
  align-items: center;
}
</style>
