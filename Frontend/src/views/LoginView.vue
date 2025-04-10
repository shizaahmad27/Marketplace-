<script setup lang="ts">
/**
 * LoginView.vue
 * Component for user login functionality.
 * Includes form validation and error handling.
 */
import {computed, onMounted, ref} from 'vue';
import { useRouter } from "vue-router";
import { useAuthStore } from '@/stores/auth';
import { useI18n } from 'vue-i18n';
import InputComponent from '@/components/input/InputComponent.vue';

const { t } = useI18n();

// Form state variables
const email = ref<string>('');
const password = ref<string>('');
const errorMessage = ref<string>('');
const isLoggingIn = ref<boolean>(false);
const authStore = useAuthStore();
const router = useRouter();
const spinner = ref<HTMLImageElement | null>(null);

// Validates email with basic format check
const isEmailValid = computed(() => /^\S+@\S+\.\S+$/.test(email.value));

// Validates password is at least 8 chars with at least one number or special character
const isPasswordValid = computed(() => password.value.length >= 8 && /[0-9]|[\W]/.test(password.value));

// Validation rules for email input field
const emailValidationRules = computed(() => ({
  pattern: {
    validator: (value: string) => /^\S+@\S+\.\S+$/.test(value),
    message: t('auth.validation.emailFormat'),
  }
}));

// Validation rules for password - requires lowercase, uppercase, number, special char and min 8 chars
const passwordValidationRules = computed(() => ({
  pattern : {
    validator: (value: string) => /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(value),
    message: t('auth.validation.passwordRequired'),
  }
}));

// Get reference to the spinner element after component is mounted
onMounted(() => {
  spinner.value = document.querySelector('.spinner-image') as HTMLImageElement | null;
});

// Handles displaying error messages and resetting login state
const handleError = (message: string) => {
  errorMessage.value = message;
  isLoggingIn.value = false;
};

// Validates that required fields are not empty
const validateFields = (): boolean => {
  if (!email.value.trim() || !password.value.trim()) {
    handleError(t('auth.login.allFieldsRequired'));
    return false;
  }
  return true;
};

// Attempts to log in the user via the auth store
const loginUser = async (): Promise<boolean> => {
  try {
    const response = await authStore.login({ email: email.value, password: password.value });
    return !!response;
  } catch (error) {
    console.error('Login error:', error);
    handleError(authStore.authError || t('auth.login.loginError'));
    return false;
  }
};

// Handles post-login actions (checking auth status and redirecting or showing errors)
const handlePostLogin = async (loginSuccessful: boolean): Promise<void> => {
  if (loginSuccessful) {
    await authStore.checkAuth();
    await router.push('/home');
  } else {
    handleError(authStore.authError || t('auth.login.loginError'));
  }
}

// Main login handler triggered by form submission
const onLogin = async (): Promise<void> => {
  // Prevent multiple submission attempts
  if (isLoggingIn.value) return;

  // Reset state for new login attempt
  isLoggingIn.value = true;
  errorMessage.value = "";

  // Validate input fields
  if (!validateFields()) return;

  // Start loading animation
  if (spinner.value) spinner.value.classList.add('rotating');

  // Attempt login and handle results
  const loginSuccessful = await loginUser();
  await handlePostLogin(loginSuccessful);

  // Clean up UI state
  if (spinner.value) spinner.value.classList.remove('rotating');
  isLoggingIn.value = false;
}

// Navigation handler for the register link
const onRegisterUser = (): void => {
  router.push('/register');
};
</script>

<template>
  <div class="login-container">
    <div class="auth-wrapper">
      <div class="welcome-box">
        <h2>Welcome to AGAN</h2>
        <h3>As Good As New!</h3>
      </div>
      <div class="login-form-container">
        <h1>{{ t('auth.login.title') }}</h1>
        <img src="/images/logo/AGAN.jng.webp" alt="Loading" class="spinner-image" ref="spinner">

        <form @submit.prevent="onLogin">
          <InputComponent
            field-id="email-field"
            :placeholder="t('auth.login.email')"
            v-model="email"
            :isPassword="false"
            :is-valid="isEmailValid"
            :validationRules="emailValidationRules"
          />
          <InputComponent
            field-id="password-field"
            :placeholder="t('auth.login.password')"
            v-model="password"
            :isPassword="true"
            :is-valid="isPasswordValid"
            :validationRules="passwordValidationRules"
          />

          <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

          <button data-cy='login' class="login" :disabled="isLoggingIn" type="submit">{{ t('auth.login.loginButton') }}</button>

          <div class="signup-container">
            <p>{{ t('auth.login.noAccount') }}</p>
            <p class="login-link" @click="onRegisterUser">{{ t('auth.login.register') }}</p>
          </div>
        </form>
      </div>


    </div>
  </div>
</template>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-color: #f9f9f9;
  padding: 20px;
}

.auth-wrapper {
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  width: 100%;
  max-width: 900px;
  gap: 30px;
}

.login-form-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: 0;
  padding: 50px 40px;

  background-color: #f5f5f5;
  width: 450px;
  max-width: 100%;
  height: auto;
  border-radius: 15px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.welcome-box {
  background-color: #1a1a1a;
  color: white;
  padding: 40px;
  border-radius: 15px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
  width: 350px;
  text-align: center;
  display: flex;
  flex-direction: column;
  justify-content: center;
  min-height: 300px;
}

.welcome-box h2 {
  margin: 0 0 10px 0;
  font-size: 2rem;
}

.welcome-box h3 {
  margin: 0;
  font-size: 1.4rem;
  font-weight: 400;
  opacity: 0.9;
}

h1 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 1.8rem;
  color: #333;
}

form {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  width: 100%;
}

input[type="text"], input[type="password"] {
  width: 100%;
  padding: 15px;
  margin: 12px 0;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 1rem;
  box-shadow: inset 0 1px 3px rgba(0, 0, 0, 0.1);
}

.login {
  background-color: #1a1a1a;
  color: white;
  border: none;
  border-radius: 8px;
  padding: 15px 30px;
  cursor: pointer;
  margin-top: 20px;
  font-size: Clamp(0.9rem, 3vw, 1.1rem);
  width: 100%;
  transition: background-color 0.3s ease;
  font-weight: bold;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.login:hover {
  background-color: #333;
  transform: translateY(-2px);
}

.login:active {
  transform: translateY(0);
}

.signup-container {
  text-align: center;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
  margin-top: 20px;
}

.signup-container p {
  margin-right: 6px;
  font-size: 1rem;
}

.login-link {
  color: #3498db;
  cursor: pointer;
  font-weight: bold;
  font-size: 1rem;
  transition: color 0.2s ease;
}

.login-link:hover {
  text-decoration: underline;
  color: #7fc3f1;
}

.error-message {
  color: #e74c3c;
  margin-bottom: 15px;
  font-size: 0.9rem;
  background-color: rgba(231, 76, 60, 0.1);
  padding: 10px;
  border-radius: 5px;
  width: 100%;
  text-align: center;
}

.spinner-image {
  height: 70px;
  margin-bottom: 30px;
}

.rotating {
  animation: spin 2s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

@media (max-width: 850px) {
  .auth-wrapper {
    flex-direction: column;
    gap: 40px;
  }

  .welcome-box {
    width: 450px;
    max-width: 100%;
    min-height: 200px;
    padding: 30px;
  }
}

@media (max-width: 500px) {
  .login-form-container {
    padding: 40px 30px;
    width: 100%;
  }

  .welcome-box {
    width: 100%;
    padding: 30px 20px;
  }
}

@media (max-width: 360px) {
  .signup-container {
    flex-direction: column;
  }

  .login-text {
    margin-bottom: 0;
  }

  .login-form-container {
    padding: 30px 20px;
  }

  .welcome-box h2 {
    font-size: 1.5rem;
  }

  .welcome-box h3 {
    font-size: 1.2rem;
  }
}
</style>
