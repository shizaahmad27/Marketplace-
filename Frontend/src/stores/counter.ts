import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

/**
 * Store to manage the counter state.
 * This store keeps track of a counter and provides functionality to increment the counter.
 * @returns Object Pinia store with state, computed properties, and actions for counter management
 */
export const useCounterStore = defineStore('counter', () => {
  const count = ref<number>(0)

  /**
   * The double of the counter value
   * @returns number Current count multiplied by 2
   */
  const doubleCount = computed<number>(() => count.value * 2)

  /**
   * Increments the counter value by 1
   */
  function increment(): void {
    count.value++
  }

  // Return the state and actions from the store
  return { count, doubleCount, increment }
})
