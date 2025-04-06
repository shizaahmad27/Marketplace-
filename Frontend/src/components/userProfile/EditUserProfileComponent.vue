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
              :isValid="isfirstnameValid"
              :validationRules="firstnameValidationRules"
            />
            <h3>{{ t('lastname') }}</h3>

            <InputComponent
              field-id="last-name-field"
              :placeholder="t('lastname')"
              v-model="profile.lastname"
              :isPassword="false"
              :isValid="islastnameValid"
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
            <div v-if="!currentPasswordIsValid && !currentPassword" class="error-message">
              {{ t('currentPasswordRequired') }}
            </div>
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
const isfirstnameValid = computed(() => profile.firstname.trim().length > 0);
const islastnameValid = computed(() => profile.lastname.trim().length > 0);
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
  const basicValid = isfirstnameValid.value && islastnameValid.value && isUsernameValid.value;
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
.modal-container {
  width: 40%;
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: white;
  padding: 20px;
  border: none;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  border-radius: 10px;
  z-index: 1001;
}
.modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 1000;
}
.modal-content {
  display: flex;
  color: black;
  flex-direction: column;
  margin-right: 40px;
}
footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
h2, h3 {
  margin-top: 0;
}
h3 {
  text-align: center;
  margin-bottom: 8px;
  font-weight: normal;
}
h2 {
  font-weight: 400;
}
.edit-profile-container {
  border: none;
  border-radius: 4px;
  padding: 1px;
  margin-bottom: 3px;
}
.cancel {
  background-color: #f0f0f0;
  color: #000;
  border: none;
  padding: 10px 20px;
  border-radius: 5px;
  cursor: pointer;
}
.cancel:hover {
  background-color: #e0e0e0;
}
.error-message {
  color: #171616;
  margin-bottom: 12px;
  font-size: 0.9em;
}
.success-message {
  color: green;
}
@media (max-width: 768px) {
  .modal-container {
    width: 80%;
  }
}
</style>
