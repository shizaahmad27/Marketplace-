<script setup lang="ts">
/**
 * PasswordValidationComponent.vue
 * Displays password criteria and their validation status
 */

import { computed, watch } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

interface Props {
  isVisible: boolean
  minLengthValid: boolean
  hasSymbolOrNumberValid: boolean
}

const props = defineProps<Props>()
const emit = defineEmits<(event: 'update:isPasswordCriteriaMet', value: boolean) => void>()

// Computed property to determine if all password criteria are met
const isPasswordCriteriaMet = computed(() => {
  return props.minLengthValid && props.hasSymbolOrNumberValid
})

/** Watch for changes in the password criteria status
 Emits an event when the overall validation status changes */
watch(
  () => isPasswordCriteriaMet.value,
  (newValue) => {
    emit('update:isPasswordCriteriaMet', newValue)
  },
)
</script>

<template>
  <!-- Main container, only shown when isVisible prop is true -->
  <div class="password-validation" v-show="isVisible">
    <!-- Minimum length validation status - green when valid -->
    <p :class="{ valid: minLengthValid }">{{ t('auth.register.8signs') }}</p>

    <!-- Symbol/number validation status - green when valid, red when invalid -->
    <p :class="{ valid: hasSymbolOrNumberValid, invalid: !hasSymbolOrNumberValid }">
      {{ t('auth.register.symbolAndNumber') }}
    </p>
  </div>
</template>

<style scoped>
.valid {
  color: green;
}

.invalid {
  color: red;
}

.password-validation {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  font-size: 12px;
  margin-top: 5px;
}

.password-validation p {
  margin: 0;
  padding: 2px 0;
}
</style>
