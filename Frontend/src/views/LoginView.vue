<template>
  <div class="login-container">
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

        <button class="login" :disabled="isLoggingIn" type="submit">{{ t('auth.login.loginButton') }}</button>

        <p class="forgot-password-link" @click="onForgotPassword">{{ t('auth.login.forgotPassword') }}</p>

        <div class="signup-container">
          <p>{{ t('auth.login.noAccount') }}</p>
          <p class="login-link" @click="onRegisterUser">{{ t('auth.login.register') }}</p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed, onMounted, ref} from 'vue';
import { useRouter } from "vue-router";
import { useAuthStore } from '@/stores/auth';
import { useI18n } from 'vue-i18n';
import InputComponent from '@/components/input/InputComponent.vue';
import '@/assets/LoginView.css'

const { t } = useI18n();
const email = ref<string>('');
const password = ref<string>('');
const errorMessage = ref<string>('');
const isLoggingIn = ref<boolean>(false);
const authStore = useAuthStore();
const router = useRouter();
const spinner = ref<HTMLImageElement | null>(null);

const isEmailValid = computed(() => /^\S+@\S+\.\S+$/.test(email.value));
const isPasswordValid = computed(() => password.value.length >= 8 && /[0-9]|[\W]/.test(password.value));

const emailValidationRules = computed(() => ({
  pattern: {
    validator: (value: string) => /^\S+@\S+\.\S+$/.test(value),
    message: t('auth.validation.emailFormat'),
  }
}));

const passwordValidationRules = computed(() => ({
  pattern : {
    validator: (value: string) => /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(value),
    message: t('auth.validation.passwordRequired'),
  }
}));

onMounted(() => {
  spinner.value = document.querySelector('.spinner-image') as HTMLImageElement | null;
});

const handleError = (message: string) => {
  errorMessage.value = message;
  isLoggingIn.value = false;
};

const validateFields = (): boolean => {
  if (!email.value.trim() || !password.value.trim()) {
    handleError(t('auth.login.allFieldsRequired'));
    return false;
  }
  return true;
};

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

const handlePostLogin = async (loginSuccessful: boolean): Promise<void> => {
  if (loginSuccessful) {
    await authStore.checkAuth();
    await router.push('/home');
  } else {
    handleError(authStore.authError || t('auth.login.loginError'));
  }
}

const onLogin = async (): Promise<void> => {
  if (isLoggingIn.value) return;

  isLoggingIn.value = true;
  errorMessage.value = "";

  if (!validateFields()) return;

  if (spinner.value) spinner.value.classList.add('rotating');

  const loginSuccessful = await loginUser();
  await handlePostLogin(loginSuccessful);

  if (spinner.value) spinner.value.classList.remove('rotating');
  isLoggingIn.value = false;
}

const onForgotPassword = (): void => {
  router.push('/forgot-password');
};

const onRegisterUser = (): void => {
  router.push('/register');
};
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
}

.login-form-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  margin: 100px 10px;
  padding: 56px 47px;

  background-color: #f5f5f5;
  width: auto;
  height: auto;
  border-radius: 10px;
  box-shadow: 0 5px 10px rgba(0, 0, 0, 0.3);
}

form {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

input[type="text"], input[type="password"] {
  width: 100%;
  padding: 10px;
  margin: 10px 0;
  border-radius: 5px;
  border: 1px solid #ccc;
}

.login {
  background-color: #1a1a1a;
  color: white;
  border: none;
  border-radius: 5px;
  padding: 10px 20px;
  cursor: pointer;
  margin-top: 10px;
  font-size: Clamp(0.8rem, 3vw, 1rem);
}

.login:hover {
  background-color: #333;
}

.signup-container {
  text-align: center;
  display: flex;
  flex-direction: row;
  align-items: center;
  justify-content: center;
}

.signup-container p {
  margin-right: 6px;
}

.login-link {
  color: #2a6eff;
  cursor: pointer;
  font-weight: bold;
}

.login-link:hover {
  text-decoration: underline;
  color: #5facff;
}

.error-message {
  color: red;
  margin-bottom: 10px;
}
.login-text {
  margin-right: 6px;
}
.forgot-password-link {
  margin-top: 15px;
  color: #2a6eff;
  cursor: pointer;
  font-size: 0.9em;
}

.forgot-password-link:hover {
  text-decoration: underline;
}

h2 {
  font-size: clamp(1.3rem, 7vw, 1.9rem);
}
@media (max-width: 360px) {
  .signup-container {
    flex-direction: column;
  }
  .login-text {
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
  height: 50px;
  margin-bottom: 20px;
}
.rotating {
  animation: spin 2s linear infinite;
}
@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}
</style>
