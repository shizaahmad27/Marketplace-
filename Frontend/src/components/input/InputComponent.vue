<template>
  <div :class="['input-field', { 'position-relative': isPassword, 'focused': isFocused, 'input-invalid': !isValid }]">
    <input class="input"
           :type="currentType"
           :id="fieldId"
           :placeholder="placeholder"
           :value="modelValue"
           @input="handleInput"
           @focus="handleFocus"
           @blur="handleBlur">

    <span v-if="isPassword"
          class="toggle-password"
          @click="toggleVisibility">
      <i :class="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
    </span>

    <div v-if="fieldTouched && !isValid && validationMessage" class="error-message">{{ validationMessage }}</div>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';

const { t } = useI18n();

const emit = defineEmits<{
  (event: 'update:modelValue', value: string): void;
  (event: 'update:isValid', isValid: boolean): void;
}>();

interface InputFieldProps {
  modelValue: string;
  fieldId: string;
  placeholder: string;
  isPassword: boolean;
  isValid: boolean;
  validationRules: Record<string, { message: string; validator: (v: string) => boolean }>;
}

const props = defineProps<InputFieldProps>();

const showPassword = ref(false);
const currentType = ref(props.isPassword ? 'password' : 'text');
const isFocused = ref(false);
const validationMessage = ref('');
const fieldTouched = ref(false);

const toggleVisibility = (): void => {
  showPassword.value = !showPassword.value;
  currentType.value = showPassword.value ? 'text' : 'password';
};

const handleFocus = (): void => {
  isFocused.value = true;
};

const handleBlur = (): void => {
  isFocused.value = false;
  fieldTouched.value = true;
  validateField();
};

const handleInput = (event: Event): void => {
  const inputElement = event.target as HTMLInputElement;
  const value = inputElement.value;
  emit('update:modelValue', value);
  validateField();
};

const validateField = (): void => {
  let valid = true;
  validationMessage.value = '';
  for (const rule of Object.values(props.validationRules)) {
    if (!rule.validator(props.modelValue)) {
      valid = false;
      validationMessage.value = rule.message;
      break;
    }
  }
  emit('update:isValid', valid);
};

watch(() => props.modelValue, validateField);

onMounted(() => {
  validateField();
});
</script>

<style scoped>
.input-field {
  position: relative;
  width: 100%;
}

.input {
  width: 100%;
  padding: 10px;
  padding-right: 40px;
  margin-bottom: 20px;
  border: none;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  border-radius: 5px;
}

.toggle-password {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  font-size: 18px;
  color: #555;
  height: 100%;
  display: flex;
  align-items: center;
}

.error-message {
  color: red;
  font-size: 12px;
}
</style>
