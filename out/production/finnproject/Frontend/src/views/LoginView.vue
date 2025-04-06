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
