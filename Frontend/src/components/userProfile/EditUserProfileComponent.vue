<template>
  <!-- Entire modal is conditionally rendered -->
  <div v-if="isModalVisible">
    <!-- Backdrop -->
    <div class="modal-backdrop" @click="cancelForm"></div>

    <!-- Modal container -->
    <div class="modal-container">
      <div class="modal-content">
        <form @submit.prevent="submitForm">
          <div class="edit-profile-container">
            <header>
              <h2>{{ t('editProfile') }}</h2>
            </header>
            <h3>{{ t('firstname') }}</h3>
            <InputComponent
              field-id="first-name-field"
              :placeholder="t('firstname')"
              v-model="profile.firstname"
              :isPassword="false"
              :isValid="isFirstnameValid"
              :validationRules="firstnameValidationRules"
            />
            <h3>{{ t('lastname') }}</h3>

            <InputComponent
              field-id="last-name-field"
              :placeholder="t('lastname')"
              v-model="profile.lastname"
              :isPassword="false"
              :isValid="isLastnameValid"
              :validationRules="lastnameValidationRules"
            />
            <h3>{{ t('username') }}</h3>
            <InputComponent
              field-id="username-field"
              :placeholder="t('username')"
              v-model="profile.username"
              :isPassword="false"
              :isValid="isUsernameValid"
              :validationRules="usernameValidationRules"
            />
            <h3>{{ t('currentPassword') }}</h3>
            <InputComponent
              field-id="current-password-field"
              v-model="currentPassword"
              :placeholder="t('currentPassword')"
              :isPassword="true"
              :isValid="currentPasswordIsValid"
              :validationRules="oldPasswordValidationRules"
            />
            <h3>{{ t('newPassword') }}</h3>
            <InputComponent
              field-id="new-password-field"
              v-model="newPassword"
              :placeholder="t('newPassword')"
              :isPassword="true"
              :isValid="newPasswordIsValid"
              :validationRules="passwordValidationRules"
            />
            <h3>{{ t('confirmNewPassword') }}</h3>
            <InputComponent
              field-id="confirm-password-field"
              v-model="confirmPassword"
              :placeholder="t('confirmNewPassword')"
              :isPassword="true"
              :isValid="confirmPasswordIsValid"
              :validationRules="confirmPasswordValidationRules"
            />
            <div v-if="newPassword && confirmPassword && !confirmPasswordIsValid" class="error-message">
              {{ t('passwordsDoNotMatch') }}
            </div>
            <div v-if="errorMessage" class="error-message">
              {{ errorMessage }}
            </div>
            <footer>
              <button type="submit" :disabled="!canSubmit">{{ t('save') }}</button>
              <button type="button" @click="cancelForm" class="cancel">{{ t('close') }}</button>
            </footer>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, defineEmits, defineProps, reactive } from 'vue';
import InputComponent from "@/components/input/InputComponent.vue";
import { useI18n } from 'vue-i18n';
const { t } = useI18n();

interface Props {
  errorMessage?: string;
  initialProfile: {
    firstname: string;
    lastname: string;
    username: string;
  }
}

const props = defineProps<Props>();
const emit = defineEmits<{
  (event: "handleSubmit", payload: {
    firstname: string;
    lastname: string;
    username: string;
    currentPassword: string;
    newPassword: string;
    confirmPassword: string;
  }): void;
  (event: "cancel"): void;
}>();

// Reactive profile data initialized from props
const profile = reactive({
  firstname: props.initialProfile.firstname,
  lastname: props.initialProfile.lastname,
  username: props.initialProfile.username,
});

// Local state for password fields and modal visibility
const isModalVisible = ref<boolean>(true);
const currentPassword = ref<string>('');
const newPassword = ref<string>('');
const confirmPassword = ref<string>('');
const errorMessage = ref<string>(props.errorMessage || '');

// Validation computed properties and rules
const isFirstnameValid = computed(() => profile.firstname.trim().length > 0);
const isLastnameValid = computed(() => profile.lastname.trim().length > 0);
const isUsernameValid = computed(() => profile.username.trim().length >= 3);

const firstnameValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: 'First name is required.',
  }
};

const lastnameValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: 'Last name is required.',
  }
};

const usernameValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: 'Username is required.',
  },
  minLength: {
    validator: (value: string) => value.length >= 3,
    message: 'Username must be at least 3 characters long.',
  }
};

const currentPasswordIsValid = computed(() => currentPassword.value.trim() !== '');
const newPasswordIsValid = computed(() => {
  // If no new password is provided, consider it valid (i.e., no change)
  if (newPassword.value === '') return true;
  const hasNumber = /\d/.test(newPassword.value);
  const hasMinLength = newPassword.value.length >= 8;
  return hasNumber && hasMinLength;
});
const confirmPasswordIsValid = computed(() => {
  if (newPassword.value === '') return true;
  return confirmPassword.value === newPassword.value;
});

const oldPasswordValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: 'Current password is required when changing password.',
  }
};

const passwordValidationRules = {
  minLength: {
    validator: (value: string) => value.length >= 8,
    message: 'The password must be at least 8 characters long.',
  },
  hasNumber: {
    validator: (value: string) => /\d/.test(value),
    message: 'The password must contain at least one number.',
  }
};

const confirmPasswordValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: 'Confirmation is required.',
  },
  match: {
    validator: (value: string) => value === newPassword.value,
    message: 'Passwords do not match.',
  }
};

const canSubmit = computed(() => {
  const basicValid = isFirstnameValid.value && isLastnameValid.value && isUsernameValid.value;
  if (newPassword.value !== '') {
    return basicValid && currentPassword.value.trim() !== '' && newPasswordIsValid.value && confirmPasswordIsValid.value;
  }
  return basicValid;
});

// Emit the updated data when form is submitted
const submitForm = (): void => {
  if (canSubmit.value) {
    emit('handleSubmit', {
      firstname: profile.firstname,
      lastname: profile.lastname,
      username: profile.username,
      currentPassword: currentPassword.value,
      newPassword: newPassword.value,
      confirmPassword: confirmPassword.value,
    });
  }
};

const cancelForm = (): void => {
  emit('cancel');
};
</script>

<style scoped>
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

.modal-container {
  width: 40%;
  max-width: 90%;
  position: fixed;
  top: 55%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: white;
  border: none;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.15);
  border-radius: 12px;
  z-index: 1001;
  display: flex;
  flex-direction: column;
  max-height: 80%;
  overflow: hidden;
}

.modal-content {
  padding: 10px 30px 85px;
  overflow-y: auto;
  max-height: 100%;
  color: #2c3e50;
}

/* Header styling */
header {
  margin-bottom: 20px;
  text-align: center;
  position: relative;
  display: flex;
  justify-content: center;
}

header::after {
  content: "";
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background-color: #3498db;
  border-radius: 2px;
}

h2 {
  font-size: 24px;
  color: #2c3e50;
  margin: 0 0 10px 0;
  font-weight: 600;
  text-align: center;
  width: 100%;
}

h3 {
  font-size: 14px;
  color: #566573;
  text-align: left;
  margin: 10px 0 4px 0;
  font-weight: 500;
  transition: color 0.2s;
}

/* Form container */
.edit-profile-container {
  border: none;
  padding: 0;
  margin-bottom: 0;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

/* Buttons styling */
footer {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  justify-content: space-between;
  gap: 12px;
  padding: 15px 30px;
  background-color: white;
  border-top: 1px solid #f1f1f1;
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 10;
}

button {
  flex: 1;
  padding: 12px 20px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
  transition: all 0.2s ease;
  min-width: 100px;
}

button[type="submit"] {
  background-color: #3498db;
  color: white;
  border: none;
}

button[type="submit"]:hover:not(:disabled) {
  background-color: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.25);
}

button[type="submit"]:active:not(:disabled) {
  transform: translateY(0);
}

button[type="submit"]:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
  opacity: 0.7;
}

.cancel {
  background-color: white;
  color: #2c3e50;
  border: 1px solid #e0e0e0;
}

.cancel:hover {
  background-color: #f8f9fa;
  transform: translateY(-2px);
}

.cancel:active {
  transform: translateY(0);
}

/* Error message styling */
.error-message {
  color: #e74c3c;
  margin: 4px 0;
  font-size: 12px;
  background-color: rgba(231, 76, 60, 0.1);
  padding: 6px 10px;
  border-radius: 4px;
  border-left: 3px solid #e74c3c;
}

.success-message {
  color: #27ae60;
  margin: 8px 0;
  font-size: 13px;
  background-color: rgba(39, 174, 96, 0.1);
  padding: 8px 12px;
  border-radius: 4px;
  border-left: 3px solid #27ae60;
}

/* Scrollbar styling */
.modal-content::-webkit-scrollbar {
  width: 6px;
}

.modal-content::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

.modal-content::-webkit-scrollbar-thumb {
  background: #cbd5e0;
  border-radius: 10px;
}

.modal-content::-webkit-scrollbar-thumb:hover {
  background: #a0aec0;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translate(-50%, -60%);
  }
  to {
    opacity: 1;
    transform: translate(-50%, -50%);
  }
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .modal-container {
    width: 85%;
    max-height: 90vh;
  }

  .modal-content {
    padding: 20px 20px 150px;
  }

  footer {
    padding: 15px 20px;
    flex-direction: column;
  }

  button {
    width: 100%;
  }
}
</style>
