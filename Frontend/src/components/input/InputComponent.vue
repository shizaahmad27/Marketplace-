<template>
  <div class="input-field">
    <div class="input-wrapper">
      <input class="input"
             :type="currentType"
             :id="fieldId"
             :placeholder="placeholder"
             :value="modelValue"
             @input="handleInput"
             @focus="handleFocus"
             @blur="handleBlur" />

      <span v-if="isPassword"
            class="toggle-password"
            @click="toggleVisibility">
      <Eye v-if="!showPassword" />
      <EyeOff v-else />
    </span>
    </div>

    <div v-if="fieldTouched && !isValid && validationMessage" class="error-message">
      {{ validationMessage }}
    </div>
  </div>
</template>

<script lang="ts" setup>
import { ref, watch, onMounted } from 'vue';
import { useI18n } from 'vue-i18n';
import { Eye, EyeOff } from 'lucide-vue-next';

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
