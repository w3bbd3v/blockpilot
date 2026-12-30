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
    <div class="card">
      <h2>Clock updates</h2>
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
    </div>

    <div class="card">
      <h2>Firmware</h2>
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
    </div>

    <div class="card power">
      <h2>Restart and power</h2>
      <div v-if="confirming" class="confirm" role="group" :aria-label="confirmations[confirming].question">
        <span>{{ confirmations[confirming].question }}</span>
        <div class="actions">
          <button class="danger" :class="`confirm-${confirming}`" @click="confirm(confirming)">
            {{ confirmations[confirming].button }}
          </button>
          <button class="cancel" @click="confirming = null">Cancel</button>
        </div>
      </div>
      <template v-else>
        <p class="hint">Power down is one-way: there's no API to turn the clock back on, so it has to be switched on by hand.</p>
        <div class="actions">
          <button class="reboot" :disabled="working" @click="ask('reboot')">Reboot BlockClock</button>
          <button class="powerdown danger" :disabled="working" @click="ask('powerdown')">Power down BlockClock</button>
        </div>
      </template>
    </div>

    <p v-if="message" class="status admin-status" role="status">{{ message }}</p>
  </section>
</template>

<style scoped>
/* The three cards sit in the tab's grid side by side; the message spans under them. */
.admin-section {
  display: contents;
}

.admin-status {
  grid-column: 1 / -1;
  margin: 0;
}

.actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
}

.actions + .actions {
  margin-top: 0.75rem;
}

.confirm {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.power {
  border-color: var(--danger-border);
}

.hint {
  margin: 0 0 12px;
  font-size: 13px;
  color: var(--muted);
}

.rate-form label {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.rate-form input {
  width: 5em;
}

.firmware-warning {
  position: relative;
  margin: 0.75rem 0 0;
  padding: 0.6rem 2rem 0.6rem 0.75rem;
  border: 1px solid var(--warn-border);
  border-radius: 8px;
  background: var(--warn-bg);
  color: var(--warn-text);
  font-size: 13px;
}

.firmware-warning p {
  margin: 0;
}

.firmware-warning .close {
  position: absolute;
  top: 0.3rem;
  right: 0.3rem;
  min-height: 0;
  padding: 0 0.4rem;
  border: none;
  background: none;
  font-size: 1.1rem;
  line-height: 1;
  color: var(--warn-text);
  cursor: pointer;
}
</style>
