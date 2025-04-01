<template>
  <div class="wrapper-container">
    <div class="registration-container">
      <h1>Opprett bruker</h1>

      <form @submit.prevent="submitForm">
        <InputComponent
          field-id="first-name-field"
          placeholder="Firstname"
          v-model="user.firstname"
          :is-password="false"
          :isValid="isFirstnameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="last-name-field"
          placeholder="Lastname"
          v-model="user.lastname"
          :is-password="false"
          :isValid="isLastnameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="username-field"
          placeholder="Username"
          v-model="user.username"
          :is-password="false"
          :isValid="isUsernameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="email-field"
          placeholder="Email"
          v-model="user.email"
          :is-password="false"
          :isValid="isEmailValid"
          :validationRules="emailValidationRules"
        />
        <InputComponent
          field-id="password-field"
          placeholder="Password"
          v-model="user.password"
          :isPassword="true"
          :isValid="isPasswordValid"
          :validationRules="passwordValidationRules"
        />
        <InputComponent
          field-id="confirm-password-field"
          placeholder="Confirm Password"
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

        <button type="submit" class="registration-button" :disabled="loading">
          <span v-if="loading" class="spinner"></span>
          <span v-else>Register User</span>
        </button>

        <div class="alreadyHaveAUser-container">
          <p class="signup-text">Already signed up?</p>
          <p class="signup-link" @click="navigateToLogin">Log in</p>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '@/stores/auth';
import PasswordValidationComponent from "@/components/register/PasswordValidationComponent.vue";
import InputComponent from "@/components/input/InputComponent.vue";
import '@/assets/RegisterView.css';

const router = useRouter();
const authStore = useAuthStore();

const user = reactive({
  firstname: '',
  lastname: '',
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
});

const loading = ref(false);
const errorMessage = ref('');
const spinner = ref<HTMLElement | null>(null);
const passwordFocused = ref(false);

onMounted(() => {
  spinner.value = document.querySelector('.spinner-image');
});

const isFirstnameValid = computed(() => user.firstname.trim().length >= 3);
const isLastnameValid = computed(() => user.lastname.trim().length >= 3);
const isUsernameValid = computed(() => user.username.trim().length >= 3);
const isEmailValid = computed(() => /^\S+@\S+\.\S+$/.test(user.email));
const isPasswordValid = computed(() => user.password.length >= 8 && /[0-9]|[\W]/.test(user.password));
const isConfirmPasswordValid = computed(() => user.password === user.confirmPassword);

const usernameValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Name is required',
    validator: (v: string) => !!v.trim(),
  },
  length: {
    message: 'Name must be at least 3 characters long',
    validator: (v: string) => v.length >= 3,
  },
};

const emailValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Email is required',
    validator: (v: string) => !!v.trim(),
  },
  emailFormat: {
    message: 'Email must be in a valid format',
    validator: (v: string) => /^\S+@\S+\.\S+$/.test(v),
  },
};

const passwordValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Password is required',
    validator: (v: string) => !!v.trim(),
  },
  length: {
    message: 'Password must be at least 8 characters long',
    validator: (v: string) => v.length >= 8,
  },
  symbolOrNumber: {
    message: 'Password must contain at least one number or special character',
    validator: (v: string) => /[0-9]|[\W]/.test(v),
  },
};

const confirmPasswordValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Confirm password is required',
    validator: (v: string) => !!v.trim(),
  },
  matchPassword: {
    message: 'Passwords do not match',
    validator: (v: string) => v === user.password,
  },
};

const validateForm = () => {
  return isFirstnameValid.value &&
    isLastnameValid.value &&
    isUsernameValid.value &&
    isEmailValid.value &&
    isPasswordValid.value &&
    isConfirmPasswordValid.value;
}

const startLoading = () => {
  if (spinner.value) spinner.value.classList.add('rotating');
  loading.value = true;
}

const stopLoading = () => {
  if (spinner.value) spinner.value.classList.remove('rotating');
  loading.value = false;
}

const handleError = (error: any) => {
  console.error("Registration error:", error);
  errorMessage.value = "An error occurred during registration. Please try again.";
}

const handleSuccess = async () => {
  await router.push('/login');
}

const submitForm = async () => {
  if (!validateForm()) {
    errorMessage.value = "Please fill out all fields correctly!";
    return;
  }

  startLoading();
  errorMessage.value = '';

  try {
    const result = await authStore.register(user);
    console.log("Registration response:", result); // Debug the actual response

    if (result && (result.message?.includes("success") || result.status === 200)) {
      await handleSuccess();
    } else {
      errorMessage.value = "Registration failed. Please try again.";
      console.error("Failed with result:", result);
    }
  } catch (error) {
    handleError(error);
  } finally {
    stopLoading();
  }
};

const navigateToLogin = () => {
  router.push('/login');
};

</script>
