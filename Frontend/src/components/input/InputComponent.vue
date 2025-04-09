<script lang="ts" setup>
/**
 * InputComponent.vue
 *
 * Reusable input field component with validation and password visibility toggle.
 * Uses shared type definitions from the types file.
 */
import { ref, watch, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { Eye, EyeOff } from 'lucide-vue-next';
import { InputFieldProps } from '@/types/types';

const { t } = useI18n();

/**
 * Define emitted events
 * - update:modelValue: Emits when input value changes (v-model support)
 * - update:isValid: Emits when validation status changes
 */
const emit = defineEmits<{
  (event: 'update:modelValue', value: string): void;
  (event: 'update:isValid', isValid: boolean): void;
}>();

// Component props using the imported InputFieldProps interface
const props = defineProps<InputFieldProps>();

// Controls whether password is visible
const showPassword = ref(false);
// Input type based on isPassword prop
const currentType = ref(props.isPassword ? 'password' : 'text');
// Tracks input focus state
const isFocused = ref(false);
// Current validation error message
const validationMessage = ref('');
// Whether user has interacted with the field
const fieldTouched = ref(false);

/**
 * Toggles password visibility between hidden and visible
 * Updates the input type accordingly
 */
const toggleVisibility = (): void => {
  showPassword.value = !showPassword.value;
  currentType.value = showPassword.value ? 'text' : 'password';
};

/**
 * Handles input focus event
 * Sets the focused state to true
 */
const handleFocus = (): void => {
  isFocused.value = true;
};

/**
 * Handles input blur event
 * Updates focus state, marks field as touched, and triggers validation
 */
const handleBlur = (): void => {
  isFocused.value = false;
  fieldTouched.value = true;
  validateField();
};

/**
 * Handles input value changes
 * Updates the model value and triggers validation
 * @param event - Input event from the field
 */
const handleInput = (event: Event): void => {
  const inputElement = event.target as HTMLInputElement;
  const value = inputElement.value;
  emit('update:modelValue', value);
  validateField();
};

/**
 * Validates the current input value against all validation rules
 * Updates validation message and emits validation status
 */
const validateField = (): void => {
  let valid = true;
  validationMessage.value = '';

  // Check each validation rule until one fails
  for (const rule of Object.values(props.validationRules)) {
    if (!rule.validator(props.modelValue)) {
      valid = false;
      validationMessage.value = rule.message;
      break; // Stop at first failed validation
    }
  }

  // Emit current validation status
  emit('update:isValid', valid);
};

// Watch for external model value changes and revalidate
watch(() => props.modelValue, validateField);

// Validate field when component is mounted
onMounted(() => {
  validateField();
});
</script>

<template>
  <!-- Main input field container -->
  <div class="input-field">
    <!-- Input wrapper with relative positioning for the toggle button -->
    <div class="input-wrapper">
      <!-- Main input element -->
      <input class="input"
             :type="currentType"
             :id="fieldId"
             :placeholder="placeholder"
             :value="modelValue"
             @input="handleInput"
             @focus="handleFocus"
             @blur="handleBlur" />

      <!-- Password visibility toggle button - only shown for password fields -->
      <span v-if="isPassword"
            class="toggle-password"
            @click="toggleVisibility">
      <Eye v-if="!showPassword" />
      <EyeOff v-else />
    </span>
    </div>

    <!-- Validation error message - only shown when field is touched and invalid -->
    <div v-if="fieldTouched && !isValid && validationMessage" class="error-message">
      {{ validationMessage }}
    </div>
  </div>
</template>

<style scoped>
.input-field {
  width: 100%;
  margin-bottom: 20px;
}

.input-wrapper {
  position: relative;
  width: 100%;
}

.input {
  width: 100%;
  padding: 10px 40px 10px 12px;
  border: none;
  border-radius: 5px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  font-size: 16px;
  box-sizing: border-box;
}

.error-message {
  color: #e74c3c;
  font-size: 12px;
}

.toggle-password {
  position: absolute;
  top: 50%;
  right: 12px;
  transform: translateY(-50%);
  cursor: pointer;
  font-size: 18px;
  color: #777;
  z-index: 2;
  pointer-events: auto;
}
</style>
