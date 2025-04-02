<template>
  <div class="modal-backdrop" @click="cancelForm"></div>

  <div v-if="isModalVisible" class="modal-container">
    <div class="modal-content">
      <form @submit.prevent="submitForm">
        <div class="edit-profile-container">
          <header>
            <h2>Edit Profile</h2>
          </header>
          <h3>First Name</h3>
          <InputComponent
            field-id="first-name-field"
            placeholder="First name"
            v-model="user.firstName"
            :is-password="false"
            :isValid="isUsernameValid"
            :validationRules="usernameValidationRules"
          />
          <h3>Last Name</h3>
          <InputComponent
            field-id="last-name-field"
            placeholder="Last name"
            v-model="user.lastName"
            :is-password="false"
            :isValid="isUsernameValid"
            :validationRules="usernameValidationRules"
          />
          <h3>Username</h3>
          <InputComponent
            field-id="first-name-field"
            placeholder="Username"
            v-model="user.username"
            :is-password="false"
            :isValid="isUsernameValid"
            :validationRules="usernameValidationRules"
          />
          <h3>Current Password</h3>
          <InputComponent
            field-id="current-password"
            v-model="currentPassword"
            placeholder="Write current password"
            :isPassword="true"
            :isValid="currentPasswordIsValid"
            required
            :validationRules="oldPasswordValidationRules"
          />
          <div v-if="!currentPasswordIsValid && !currentPassword" class="error-message">
            Current password is required to edit user.
          </div>
          <h3>New Password</h3>
          <InputComponent
            field-id="new-password"
            v-model="newPassword"
            placeholder="Write your new password"
            :isPassword="true"
            :is-valid="newPasswordIsValid"
            :validation-rules="passwordValidationRules"
          />
          <h3>Confirm new password</h3>
          <InputComponent
            field-id="confirm-password"
            v-model="confirmPassword"
            placeholder="Comfirn your new password"
            :isPassword="true"
            :is-valid="confirmPasswordIsValid"
            :validation-rules="confirmPasswordValidationRules"
          />
          <div v-if="newPassword && confirmPassword && !confirmPasswordIsValid" class="error-message">
            The passwords do not match.
          </div>

          <div v-if="errorMessage" class="error-message">
            {{ errorMessage }}
          </div>
        <footer>
          <button type="submit" :disabled="!canSubmit">SAVE</button>
          <button type="button" @click="cancelForm" class="cancel">CLOSE</button>
        </footer>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import {ref, computed, defineEmits, defineProps, reactive} from 'vue';
import InputComponent from "@/components/input/InputComponent.vue";

interface Props {
  errorMessage?: string;
}

const props = defineProps<Props>();
const emit = defineEmits<{
  (event: "handleSubmit", payload: { currentPassword: string; newPassword: string; confirmPassword: string }): void;
  (event: "cancel"): void;
}>();

const user = reactive({
  firstName: '',
  lastName: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: '',
  currentPassword: ''
});

const isModalVisible = ref<boolean>(true);
const currentPassword = ref<string>('');
const newPassword = ref<string>('');
const confirmPassword = ref<string>('');
const errorMessage = ref<string>('');

const isUsernameValid = computed<boolean>(() => user.username.trim().length >= 3);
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
const currentPasswordIsValid = computed<boolean>(() => currentPassword.value.trim() !== '');
const newPasswordIsValid = computed<boolean>(() => {
  const hasNumber = /\d/.test(newPassword.value);
  const hasMinLength = newPassword.value.length >= 8;
  return hasNumber && hasMinLength;
});
const confirmPasswordIsValid = computed<boolean>(() => confirmPassword.value === newPassword.value);
const canSubmit = computed<boolean>(() => {
  return (
    currentPassword.value.trim() !== '' &&
    currentPasswordIsValid.value &&
    newPasswordIsValid.value &&
    confirmPasswordIsValid.value
  );
});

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
    message: 'Confirmation of password is required.',
  },
  match: {
    validator: (value: string) => value === newPassword.value,
    message: 'The passwords do not match.',
  }
};

const oldPasswordValidationRules = {
  required: {
    validator: (value: string) => value.trim() !== '',
    message: 'Current password is required.',
  },
  match: {
    validator: (value: string) => value === currentPassword.value,
    message: 'Current password is wrong.',
  }
};

const submitForm = (): void => {
  if (canSubmit.value) {
    emit('handleSubmit', {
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
