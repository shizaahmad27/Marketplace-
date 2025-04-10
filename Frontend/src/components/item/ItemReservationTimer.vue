/**
* @file ItemReservationTimer.vue
* @description A Vue component that displays a countdown timer for item reservations.
* The timer shows the remaining time until the reservation expires.
* It updates every second and clears itself when the time is up.
* When the timer expires, it emits an event to notify the parent component.
*/

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, computed, watch } from 'vue';
import { Clock } from 'lucide-vue-next';
import { useItemStore } from '@/stores/itemStore';

const props = defineProps({
  itemId: {
    type: Number,
    required: true
  },
  testMode: {
    type: Boolean,
    default: false
  },
  // Add a force flag to explicitly show the timer (useful for debugging)
  forceShow: {
    type: Boolean,
    default: false
  }
});

const emit = defineEmits(['reservationExpired']);
const itemStore = useItemStore();
const reservationTimeRemaining = ref('00:00:00');
const timerId = ref<ReturnType<typeof setInterval> | null>(null);
const manuallyHidden = ref(false);
const RESERVATION_DURATION = computed(() => props.testMode ? 30 * 1000 : 48 * 60 * 60 * 1000);

// Format the time remaining for display
const formatTimeRemaining = (milliseconds: number): string => {
  if (milliseconds <= 0) return '00:00:00';

  const hours = Math.floor(milliseconds / (1000 * 60 * 60));
  const minutes = Math.floor((milliseconds % (1000 * 60 * 60)) / (1000 * 60));
  const seconds = Math.floor((milliseconds % (1000 * 60)) / 1000);

  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
};

// Update reservation timer
const updateReservationTimer = async () => {
  const endTimeStr = localStorage.getItem(`reservation_${props.itemId}`);
  if (!endTimeStr) return;

  const endTime = parseInt(endTimeStr);
  const currentTime = Date.now();
  const timeRemaining = endTime - currentTime;

  // Log for debugging
  console.log(`Timer update for item ${props.itemId}:`, { timeRemaining, formattedTime: formatTimeRemaining(timeRemaining) });

  if (timeRemaining <= 0) {
    // Time's up, auto unreserve
    if (timerId.value) {
      clearInterval(timerId.value);
      timerId.value = null;
    }
    localStorage.removeItem(`reservation_${props.itemId}`);
    reservationTimeRemaining.value = '00:00:00';
    manuallyHidden.value = true;

    // Auto unreserve through the store
    try {
      await itemStore.unreserveItem(props.itemId);
      emit('reservationExpired', props.itemId);
    } catch (error) {
      console.error('Error unreserving item:', error);
    }
    return;
  }

  // Update the displayed time remaining
  reservationTimeRemaining.value = formatTimeRemaining(timeRemaining);
};

// Start reservation timer if it's not already running
const startReservationTimer = () => {
  console.log('Starting timer for item:', props.itemId);

  // Check if there's an existing reservation
  const endTimeStr = localStorage.getItem(`reservation_${props.itemId}`);

  // If not, set up a new reservation
  if (!endTimeStr) {
    const endTime = Date.now() + RESERVATION_DURATION.value;
    localStorage.setItem(`reservation_${props.itemId}`, endTime.toString());
    console.log('Created new reservation end time:', endTime);
  } else {
    console.log('Using existing reservation end time:', endTimeStr);
  }

  // Set up interval to update timer if not already running
  if (!timerId.value) {
    updateReservationTimer();
    timerId.value = setInterval(updateReservationTimer, 1000);
  }
};

// Check if timer should be visible
const isVisible = computed(() => {
  const hasReservation = !!localStorage.getItem(`reservation_${props.itemId}`);
  return (hasReservation || props.forceShow) && !manuallyHidden.value;
});

// Watch for changes in itemId to reset and restart the timer
watch(() => props.itemId, (newId, oldId) => {
  if (newId !== oldId) {
    if (timerId.value) {
      clearInterval(timerId.value);
      timerId.value = null;
    }
    manuallyHidden.value = false;
    if (isVisible.value) {
      startReservationTimer();
    }
  }
}, { immediate: true });

// Lifecycle hooks
onMounted(() => {
  console.log('Timer component mounted for item:', props.itemId, 'isVisible:', isVisible.value);
  if (isVisible.value) {
    startReservationTimer();
  }
});

onBeforeUnmount(() => {
  console.log('Timer component unmounting for item:', props.itemId);
  if (timerId.value) {
    clearInterval(timerId.value);
    timerId.value = null;
  }
});
</script>

<template>
  <div v-if="isVisible" class="reservation-timer">
    <Clock class="timer-icon" />
    <span class="timer-text">{{ reservationTimeRemaining }}</span>
  </div>
  <div v-else-if="forceShow" class="reservation-timer debug">
    <Clock class="timer-icon" />
    <span class="timer-text">Debug: No timer active</span>
  </div>
</template>

<style scoped>
.reservation-timer {
  display: flex;
  align-items: center;
  font-size: 14px;
  font-weight: 700;
  color: #0366d6;
  background-color: rgba(255, 255, 255, 0.6);
  padding: 4px 8px;
  border-radius: 4px;
  gap: 6px;
}

.reservation-timer.debug {
  background-color: rgba(255, 0, 0, 0.1);
  color: #e53e3e;
}

.timer-icon {
  width: 16px;
  height: 16px;
}

.timer-text {
  font-family: monospace;
}
</style>
