<script setup lang="ts">
import { ref } from 'vue'
import { reboot, pauseUpdates, resumeUpdates, setUpdateRate } from '../api/adminApi'
import { errorMessage } from '../errorMessage'

const confirmingReboot = ref(false)
const working = ref(false)
const status = ref('')
const rateMinutes = ref(60)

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

function setRate() {
  const minutes = rateMinutes.value
  return run(() => setUpdateRate(minutes), `Updates every ${minutes} minutes.`)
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
    <template v-else>
      <div class="actions">
        <button
          class="pause"
          :disabled="working"
          @click="run(pauseUpdates, 'Updates paused. The BlockClock now changes only when you send it something.')"
        >
          Pause updates
        </button>
        <button class="resume" :disabled="working" @click="run(resumeUpdates, 'Updates resumed.')">
          Resume updates
        </button>
      </div>
      <form class="actions rate-form" @submit.prevent="setRate">
        <label>
          Every
          <input v-model.number="rateMinutes" name="rateMinutes" type="number" min="5" max="60" step="1" required />
          minutes
        </label>
        <button type="submit" :disabled="working">Set rate</button>
      </form>
      <div class="actions">
        <button class="reboot" :disabled="working" @click="askToReboot">Reboot BlockClock</button>
      </div>
    </template>

    <p v-if="status" class="status" role="status">{{ status }}</p>
  </section>
</template>

<style scoped>
.actions,
.confirm {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}

.actions + .actions {
  margin-top: 0.5rem;
}

.rate-form input {
  width: 4em;
}
</style>
