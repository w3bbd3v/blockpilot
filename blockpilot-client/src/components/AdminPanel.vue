<script setup lang="ts">
import { ref } from 'vue'
import {
  reboot, powerDown, pauseUpdates, resumeUpdates, setUpdateRate, checkFirmware, describeFirmware,
  type FirmwareCheck,
} from '../api/adminApi'
import { useStatusAction } from '../useStatusAction'
import { useCapabilities } from '../capabilities'

const confirmations = {
  reboot: {
    question: 'Reboot the BlockClock?',
    button: 'Reboot',
    action: reboot,
    done: 'Rebooting. The BlockClock will be back in a moment.',
  },
  powerdown: {
    question: "Power down the BlockClock? BlockPilot can't turn it back on. You'll need to switch it on by hand.",
    button: 'Power down',
    action: powerDown,
    done: 'Powering down. Switch the BlockClock on by hand to use it again.',
  },
}

type Confirmation = keyof typeof confirmations

const confirming = ref<Confirmation | null>(null)
const { status, message, working, run } = useStatusAction()
const { updateRate } = useCapabilities()
const rateMinutes = ref(updateRate.maxMinutes)
const firmware = ref<FirmwareCheck | null>(null)
const firmwareWarningClosed = ref(false)

function checkForFirmware() {
  firmware.value = null
  firmwareWarningClosed.value = false
  return run(async () => (firmware.value = await checkFirmware()), describeFirmware)
}

function setRate() {
  const minutes = rateMinutes.value
  return run(() => setUpdateRate(minutes), `Updates every ${minutes} minutes.`)
}

function ask(confirmation: Confirmation) {
  status.value = ''
  confirming.value = confirmation
}

function confirm(confirmation: Confirmation) {
  const { action, done } = confirmations[confirmation]
  confirming.value = null
  return run(action, done)
}
</script>

<template>
  <section class="admin-section">
    <h2>Admin</h2>

    <div v-if="confirming" class="confirm" role="group" :aria-label="confirmations[confirming].question">
      <span>{{ confirmations[confirming].question }}</span>
      <div class="actions">
        <button :class="`confirm-${confirming}`" @click="confirm(confirming)">
          {{ confirmations[confirming].button }}
        </button>
        <button class="cancel" @click="confirming = null">Cancel</button>
      </div>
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
          <input v-model.number="rateMinutes" name="rateMinutes" type="number" :min="updateRate.minMinutes" :max="updateRate.maxMinutes" step="1" required />
          minutes
        </label>
        <button type="submit" :disabled="working">Set rate</button>
      </form>
      <div class="actions">
        <button class="firmware" :disabled="working" @click="checkForFirmware">Check for firmware updates</button>
        <a v-if="firmware?.updateAvailable" class="changelog" :href="firmware.changeLogUrl" target="_blank" rel="noopener">
          What's new
        </a>
      </div>
      <div v-if="firmware && !firmwareWarningClosed" class="firmware-warning" role="note">
        <p>Before installing any firmware, verify its signature to make sure it's genuine and hasn't been tampered with.</p>
        <button type="button" class="close" aria-label="Close" title="Close" @click="firmwareWarningClosed = true">×</button>
      </div>
      <div class="actions">
        <button class="reboot" :disabled="working" @click="ask('reboot')">Reboot BlockClock</button>
        <button class="powerdown" :disabled="working" @click="ask('powerdown')">Power down BlockClock</button>
      </div>
    </template>

    <p v-if="message" class="status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}

.actions + .actions {
  margin-top: 0.5rem;
}

.confirm {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.rate-form input {
  width: 4em;
}

.firmware-warning {
  position: relative;
  margin: 0.5rem 0 0;
  padding: 0.5rem 2rem 0.5rem 0.75rem;
  border-left: 3px solid #b7791f;
  background: #fdf6e3;
  font-size: 0.875rem;
}

.firmware-warning p {
  margin: 0;
}

.firmware-warning .close {
  position: absolute;
  top: 0.25rem;
  right: 0.25rem;
  padding: 0 0.4rem;
  border: none;
  background: none;
  font-size: 1.1rem;
  line-height: 1;
  color: #7a5a1a;
  cursor: pointer;
}
</style>
