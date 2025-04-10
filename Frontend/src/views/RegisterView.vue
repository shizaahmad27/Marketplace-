<script setup lang="ts">
/**
 * RegisterView.vue
 * Implements a user registration form with comprehensive validation,
 * visual feedback during submission, and error handling. It includes validation
 * for all user data fields with custom rules for each.
 */
import { onMounted, reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import { useI18n } from 'vue-i18n';
import PasswordValidationComponent from "@/components/register/PasswordValidationComponent.vue";
import InputComponent from "@/components/input/InputComponent.vue";

const router = useRouter();
const authStore = useAuthStore();
const { t } = useI18n();

// User data model with all registration fields
const user = reactive({
  firstname: '',
  lastname: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
});

// UI state management
const loading = ref(false);
const errorMessage = ref('');
const spinner = ref<HTMLElement | null>(null);
const passwordFocused = ref(false);

// Get spinner element for loading animation
onMounted(() => {
  spinner.value = document.querySelector('.spinner-image');
});

// Field validation computed properties for quick status checks
const isFirstnameValid = computed(() => user.firstname.trim().length >= 3);
const isLastnameValid = computed(() => user.lastname.trim().length >= 3);
const isUsernameValid = computed(() => user.username.trim().length >= 3);
const isEmailValid = computed(() => /^\S+@\S+\.\S+$/.test(user.email));
const isPasswordValid = computed(() => user.password.length >= 8 && /[0-9]|[\W]/.test(user.password));
const isConfirmPasswordValid = computed(() => user.password === user.confirmPassword);

// Detailed validation rules for the username field
const usernameValidationRules = computed(() => ({
  required: {
    message: t('auth.validation.nameRequired'),
    validator: (v: string) => !!v.trim(),
  },
  length: {
    message: t('auth.validation.nameLength'),
    validator: (v: string) => v.length >= 3,
  },
}));

// Validation rules for email with format checking
const emailValidationRules = computed(() => ({
  required: {
    message: t('auth.validation.emailRequired'),
    validator: (v: string) => !!v.trim(),
  },
  emailFormat: {
    message: t('auth.validation.emailFormat'),
    validator: (v: string) => /^\S+@\S+\.\S+$/.test(v),
  },
}));

// Password rules requiring minimum length and special characters
const passwordValidationRules = computed(() => ({
  required: {
    message: t('auth.validation.passwordRequired'),
    validator: (v: string) => !!v.trim(),
  },
  length: {
    message: t('auth.validation.passwordLength'),
    validator: (v: string) => v.length >= 8,
  },
  symbolOrNumber: {
    message: t('auth.validation.passwordCharacters'),
    validator: (v: string) => /[0-9]|[\W]/.test(v),
  },
}));

// Confirm password must match the password field
const confirmPasswordValidationRules = computed(() => ({
  required: {
    message: t('auth.validation.confirmPasswordRequired'),
    validator: (v: string) => !!v.trim(),
  },
  matchPassword: {
    message: t('auth.validation.passwordsMatch'),
    validator: (v: string) => v === user.password,
  },
}));

// Validates all form fields before submission
const validateForm = () => {
  return isFirstnameValid.value &&
    isLastnameValid.value &&
    isUsernameValid.value &&
    isEmailValid.value &&
    isPasswordValid.value &&
    isConfirmPasswordValid.value;
}

// Activates loading state and spinner animation
const startLoading = () => {
  if (spinner.value) spinner.value.classList.add('rotating');
  loading.value = true;
}

// Deactivates loading state and spinner animation
const stopLoading = () => {
  if (spinner.value) spinner.value.classList.remove('rotating');
  loading.value = false;
}

// Centralized error handling
const handleError = (error: any) => {
  console.error("Registration error:", error);
  errorMessage.value = t('auth.register.registrationError');
}

// Handles successful registration by redirecting to login
const handleSuccess = async () => {
  await router.push('/login');
}

// Submits the registration form after validation
const submitForm = async () => {
  if (!validateForm()) {
    errorMessage.value = t('auth.register.formValidation');
    return;
  }

  startLoading();
  errorMessage.value = '';

  try {
    const result = await authStore.register(user);
    console.log("Registration response:", result);

    if (result && (result.message?.includes("success"))) {
      await handleSuccess();
    } else {
      errorMessage.value = t('auth.register.registrationFailed');
      console.error("Failed with result:", result);
    }
  } catch (error) {
    handleError(error);
  } finally {
    stopLoading();
  }
};

// Navigation helper to login page
const navigateToLogin = () => {
  router.push('/login');
};
</script>

<template>
  <div class="wrapper-container">
    <div class="registration-container">
      <h1>{{ t('auth.register.title') }}</h1>
      <img src="/images/logo/AsGoodAsNew.png" alt="Loading" class="spinner-image" ref="spinner">

      <form @submit.prevent="submitForm">
        <InputComponent
          field-id="first-name-field"
          :placeholder="t('auth.register.firstname')"
          v-model="user.firstname"
          :is-password="false"
          :isValid="isFirstnameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="last-name-field"
          :placeholder="t('auth.register.lastname')"
          v-model="user.lastname"
          :is-password="false"
          :isValid="isLastnameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="username-field"
          :placeholder="t('auth.register.username')"
          v-model="user.username"
          :is-password="false"
          :isValid="isUsernameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="email-field"
          :placeholder="t('auth.register.email')"
          v-model="user.email"
          :is-password="false"
          :isValid="isEmailValid"
          :validationRules="emailValidationRules"
        />
        <InputComponent
          field-id="password-field"
          :placeholder="t('auth.register.password')"
          v-model="user.password"
          :isPassword="true"
          :isValid="isPasswordValid"
          :validationRules="passwordValidationRules"
        />
        <InputComponent
          field-id="confirm-password-field"
          :placeholder="t('auth.register.confirmPassword')"
          v-model="user.confirmPassword"
          :isPassword="true"
          :isValid="isConfirmPasswordValid"
          :validationRules="confirmPasswordValidationRules"
        />

        <PasswordValidationComponent
          :isVisible="passwordFocused"
          :minLengthValid="user.password.length >= 8"
          :hasSymbolOrNumberValid="/[0-9]|[\W]/.test(user.password)"
        />

        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

        <button data-cy="submit" type="submit" class="registration-button" :disabled="loading">
          <span v-if="loading" class="spinner"></span>
          <span v-else>{{ t('auth.register.registerButton') }}</span>
        </button>

        <div class="alreadyHaveAUser-container">
          <p class="signup-text">{{ t('auth.register.alreadyUser') }}</p>
          <p class="signup-link" @click="navigateToLogin">{{ t('auth.register.login') }}</p>
        </div>
      </form>
    </div>
  </div>
</template>


<style scoped>
.wrapper-container {
  display: flex;
  justify-content: center;
  align-items: center;
}

.registration-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: 2%;
  padding: 40px;
  background-color: #f5f5f5;
  width: 40%;
  border-radius: 10px;
  box-shadow: 0 5px 10px rgba(0, 0, 0, 0.3);
}

.registration-button {
  background-color: #1a1a1a;
  color: white;
  border: none;
  border-radius: 5px;
  padding: 10px 20px;
  cursor: pointer;
  margin-top: 10px;
  font-size: Clamp(0.8rem, 3vw, 1rem);
}

form {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  gap: 15px;
}

.registration-button:hover {
  background-color: #575757;
}

.alreadyHaveAUser-container {
  text-align: center;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}

.signup-link {
  color:#3498db;
  text-decoration: none;
  cursor: pointer;
  font-weight: bold;
}

.signup-link:hover {
  text-decoration: underline;
  color: #5facff;
}

.signup-text {
  margin-right: 6px;
}

.error-message {
  color: #e74c3c;
}

@media (max-width: 360px) {
  .alreadyHaveAUser-container {
    flex-direction: column;
  }
  .signup-text {
    margin-bottom: 0;
  }
}
.spinner {
  border: 4px solid rgba(255, 255, 255, 0.2);
  border-top: 4px solid #fff;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  animation: spin 1s linear infinite;
}

.spinner-image {
  height: 70px;
  margin-bottom: 30px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
h1 {
  font-size: 2rem;
  color: #333;
  margin-bottom: 20px;
}
.rotating {
  animation: spin 2s linear infinite;
}
</style>
