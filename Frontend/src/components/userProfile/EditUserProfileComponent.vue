<script setup lang="ts">
/**
 * EditUserProfileComponent.vue
 * This component allows users to edit their profile information.
 * It includes fields for first name, last name, username, and password.
 * It validates the input and emits events for submission and cancellation.
 */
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
  // Submit event with updated profile data
  (event: "handleSubmit", payload: {
    firstname: string;
    lastname: string;
    username: string;
    currentPassword: string;
    newPassword: string;
    confirmPassword: string;
  }): void;
  // Cancel event when user abandons editing
  (event: "cancel"): void;
}>();

// Create reactive profile object from initial data
const profile = reactive({
  firstname: props.initialProfile.firstname,
  lastname: props.initialProfile.lastname,
  username: props.initialProfile.username,
});

// Setup local state variables
const isModalVisible = ref<boolean>(true);
const currentPassword = ref<string>('');
const newPassword = ref<string>('');
const confirmPassword = ref<string>('');
const errorMessage = ref<string>(props.errorMessage || '');

// Computed properties for field validation
const isFirstnameValid = computed(() => profile.firstname.trim().length > 0);
const isLastnameValid = computed(() => profile.lastname.trim().length > 0);
const isUsernameValid = computed(() => profile.username.trim().length >= 3);

// Validation rules for first name field
const firstnameValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: t('messages.firstnameRequired'),
  }
};

// Validation rules for last name field
const lastnameValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: t('messages.lastnameRequired'),
  }
};

// Validation rules for username field
const usernameValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: t('messages.usernameRequired'),
  },
  minLength: {
    validator: (value: string) => value.length >= 3,
    message: t('messages.usernameCharacters'),
  }
};

// Password field validation computed properties
const currentPasswordIsValid = computed(() => currentPassword.value.trim() !== '');
const newPasswordIsValid = computed(() => {
  // If no new password is provided, consider it valid (optional password change)
  if (newPassword.value === '') return true;

  // Password must contain a number and be at least 8 characters
  const hasNumber = /\d/.test(newPassword.value);
  const hasMinLength = newPassword.value.length >= 8;
  return hasNumber && hasMinLength;
});

// Confirm password must match new password
const confirmPasswordIsValid = computed(() => {
  if (newPassword.value === '') return true;
  return confirmPassword.value === newPassword.value;
});

// Validation rules for current password field
const oldPasswordValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: t('messages.currentPasswordRequired'),
  }
};

// Validation rules for new password field
const passwordValidationRules = {
  minLength: {
    validator: (value: string) => value.length >= 8,
    message: t('auth.validation.passwordLength'),
  },
  hasNumber: {
    validator: (value: string) => /\d/.test(value),
    message: t('messages.passwordNumber'),
  }
};

// Validation rules for confirm password field
const confirmPasswordValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: t('messages.confirm'),
  },
  match: {
    validator: (value: string) => value === newPassword.value,
    message: t('messages.passwordMatch'),
  }
};

// Determine if form can be submitted based on validation status
const canSubmit = computed(() => {
  // Check if basic profile fields are valid
  const basicValid = isFirstnameValid.value && isLastnameValid.value && isUsernameValid.value;

  // If password change is requested, validate password fields
  if (newPassword.value !== '') {
    return basicValid &&
      currentPassword.value.trim() !== '' &&
      newPasswordIsValid.value &&
      confirmPasswordIsValid.value;
  }

  // If no password change, only validate profile fields
  return basicValid;
});

// Form submission handler
const submitForm = (): void => {
  if (canSubmit.value) {
    // Emit event with updated profile data to parent component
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

// Form cancellation handler
const cancelForm = (): void => {
  emit('cancel');
};
</script>

<template>
  <!-- Entire modal is conditionally rendered based on visibility state -->
  <div v-if="isModalVisible">
    <!-- Semi-transparent backdrop that closes the form when clicked -->
    <div class="modal-backdrop" @click="cancelForm"></div>

    <!-- Modal container with form content -->
    <div class="modal-container">
      <div class="modal-content">
        <!-- Form with prevent default on submit to handle submission -->
        <form @submit.prevent="submitForm">
          <div class="edit-profile-container">
            <!-- Form header -->
            <header>
              <h2>{{ t('profile.editProfile') }}</h2>
            </header>

            <!-- First name field -->
            <h3>{{ t('auth.register.firstname') }}</h3>
            <InputComponent
              field-id="first-name-field"
              :placeholder="t('auth.register.firstname')"
              v-model="profile.firstname"
              :isPassword="false"
              :isValid="isFirstnameValid"
              :validationRules="firstnameValidationRules"
            />

            <!-- Last name field -->
            <h3>{{ t('auth.register.lastname') }}</h3>
            <InputComponent
              field-id="last-name-field"
              :placeholder="t('auth.register.lastname')"
              v-model="profile.lastname"
              :isPassword="false"
              :isValid="isLastnameValid"
              :validationRules="lastnameValidationRules"
            />

            <!-- Username field -->
            <h3>{{ t('auth.register.username') }}</h3>
            <InputComponent
              field-id="username-field"
              :placeholder="t('auth.register.username')"
              v-model="profile.username"
              :isPassword="false"
              :isValid="isUsernameValid"
              :validationRules="usernameValidationRules"
            />

            <!-- Current password field -->
            <h3>{{ t('profile.currentPassword') }}</h3>
            <InputComponent
              field-id="current-password-field"
              v-model="currentPassword"
              :placeholder="t('profile.currentPassword')"
              :isPassword="true"
              :isValid="currentPasswordIsValid"
              :validationRules="oldPasswordValidationRules"
            />

            <!-- New password field -->
            <h3>{{ t('profile.newPassword') }}</h3>
            <InputComponent
              field-id="new-password-field"
              v-model="newPassword"
              :placeholder="t('profile.newPassword')"
              :isPassword="true"
              :isValid="newPasswordIsValid"
              :validationRules="passwordValidationRules"
            />

            <!-- Confirm new password field -->
            <h3>{{ t('profile.confirmNewPassword') }}</h3>
            <InputComponent
              field-id="confirm-password-field"
              v-model="confirmPassword"
              :placeholder="t('profile.confirmNewPassword')"
              :isPassword="true"
              :isValid="confirmPasswordIsValid"
              :validationRules="confirmPasswordValidationRules"
            />

            <!-- Password match error message -->
            <div v-if="newPassword && confirmPassword && !confirmPasswordIsValid" class="error-message">
              {{ t('passwordsDoNotMatch') }}
            </div>

            <!-- General error message display -->
            <div v-if="errorMessage" class="error-message">
              {{ errorMessage }}
            </div>

            <!-- Form action buttons -->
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
  background-color: #7fc3f1;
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
