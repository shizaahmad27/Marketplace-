<template>
  <div class="login-container">
    <div class="login-form-container">
      <h1>Log in</h1>
      <img src="/images/logo/AGAN.jng.webp" alt="Loading" class="spinner-image" ref="spinner">

      <form @submit.prevent="onLogin">
        <InputComponent
          field-id="email-field"
          placeholder="Email"
          v-model="email"
          :isPassword="false"
          :is-valid="isEmailValid"
          :validationRules="emailValidationRules"
        />
        <InputComponent
          field-id="password-field"
          placeholder="Password"
          v-model="password"
          :isPassword="true"
          :is-valid="isPasswordValid"
          :validationRules="passwordValidationRules"
        />

        <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>

        <button class="login" :disabled="isLoggingIn" type="submit">Log in </button>

        <p class="forgot-password-link" @click="onForgotPassword">Forgot password?</p>

        <div class="signup-container">
          <p>Dont have an account?</p>
          <p class="login-link" @click="onRegisterUser">Register user</p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import {computed, onMounted, ref} from 'vue';
import { useRouter } from "vue-router";
import { useAuthStore } from '@/stores/auth';
import InputComponent from '@/components/input/InputComponent.vue';
import '@/assets/LoginView.css'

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
    message: 'E-postadressen er ikke gyldig',
  }
}));

const passwordValidationRules = computed(() => ({
  pattern : {
    validator: (value: string) => /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{8,}$/.test(value),
    message: 'Passord er påkrevd',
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
    handleError("All fields are required");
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
    handleError(authStore.authError || "An error occurred during login");
    return false;
  }
};

const handlePostLogin = async (loginSuccessful: boolean): Promise<void> => {
  if (loginSuccessful) {
    await authStore.checkAuth();
    await router.push('/home');
  } else {
    handleError(authStore.authError || "An error occurred during login");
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
