<template>
  <div class="password-validation" v-show="isVisible">
    <p :class="{ 'valid': minLengthValid }">Minst 8 tegn</p>
    <p :class="{ 'valid': hasSymbolOrNumberValid, 'invalid': !hasSymbolOrNumberValid }">
      Må inneholde minst 1 symbol eller tall
    </p>
  </div>
</template>

<script setup lang="ts">
import {defineProps, defineEmits, computed, watch} from 'vue';

interface Props {
  isVisible: boolean;
  minLengthValid: boolean;
  hasSymbolOrNumberValid: boolean;
}

const props = defineProps<Props>();

const emit = defineEmits<{
  (event: 'update:isPasswordCriteriaMet', value: boolean): void;
}>();

const isPasswordCriteriaMet = computed(() => {
  return props.minLengthValid && props.hasSymbolOrNumberValid;
})

watch(() => isPasswordCriteriaMet.value, (newValue) => {
  emit('update:isPasswordCriteriaMet', newValue);
});

</script>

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
