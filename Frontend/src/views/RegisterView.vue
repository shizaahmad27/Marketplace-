<template>
  <div class="wrapper-container">
    <div class="registration-container">
      <h1>Opprett bruker</h1>
      <img src="/images/logo/AGAN.jng.webp" alt="Loading" class="spinner-image" ref="spinner">

      <form @submit.prevent="submitForm">
        <InputComponent
          field-id="first-name-field"
          placeholder="Fornavn"
          v-model="user.firstName"
          :is-password="false"
          :isValid="isUsernameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="last-name-field"
          placeholder="Etternavn"
          v-model="user.lastName"
          :is-password="false"
          :isValid="isUsernameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="first-name-field"
          placeholder="Brukernavn"
          v-model="user.username"
          :is-password="false"
          :isValid="isUsernameValid"
          :validationRules="usernameValidationRules"
        />
        <InputComponent
          field-id="email-field"
          placeholder="E-post"
          v-model="user.email"
          :is-password="false"
          :isValid="isEmailValid"
          :validationRules="emailValidationRules"
        />
        <InputComponent
          field-id="password-field"
          placeholder="Passord"
          v-model="user.password"
          :isPassword="true"
          :isValid="isPasswordValid"
          :validationRules="passwordValidationRules"
        />
        <InputComponent
          field-id="confirm-password-field"
          placeholder="Bekreft passord"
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
          <span v-else>Register Bruker</span>
        </button>

        <div class="alreadyHaveAUser-container">
          <p class="signup-text">Har du allerede en bruker?</p>
          <p class="signup-link" @click="navigateToLogin">Logg inn</p>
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
  firstName: '',
  lastName: '',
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

const isUsernameValid = computed(() => user.firstName.trim().length >= 3);
const isEmailValid = computed(() => /^\S+@\S+\.\S+$/.test(user.email));
const isPasswordValid = computed(() => user.password.length >= 8 && /[0-9]|[\W]/.test(user.password));
const isConfirmPasswordValid = computed(() => user.password === user.confirmPassword);

const usernameValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Navn er påkrevd',
    validator: (v: string) => !!v.trim(),
  },
  length: {
    message: 'Navn må være minst 3 tegn langt',
    validator: (v: string) => v.length >= 3,
  },
};

const emailValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Epost er påkrevd',
    validator: (v: string) => !!v.trim(),
  },
  emailFormat: {
    message: 'Epost må være gyldig',
    validator: (v: string) => /^\S+@\S+\.\S+$/.test(v),
  },
};

const passwordValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Passord er påkrevd',
    validator: (v: string) => !!v.trim(),
  },
  length: {
    message: 'Passord må være minst 8 tegn langt',
    validator: (v: string) => v.length >= 8,
  },
  symbolOrNumber: {
    message: 'Passord må inneholde minst ett symbol eller tall',
    validator: (v: string) => /[0-9]|[\W]/.test(v),
  },
};

const confirmPasswordValidationRules: Record<string, { message: string; validator: (v: string) => boolean }> = {
  required: {
    message: 'Bekreftelse av passord er påkrevd',
    validator: (v: string) => !!v.trim(),
  },
  matchPassword: {
    message: 'Passordene må være like',
    validator: (v: string) => v === user.password,
  },
};

const validateForm = () => {
  return isUsernameValid.value && isEmailValid.value && isPasswordValid.value && isConfirmPasswordValid.value;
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
  errorMessage.value = authStore.authError || "En feil oppstod under registreringen. Vennligst prøv igjen.";
}

const handleSuccess = async () => {
  await router.push({name: 'TwoFA', query: {context: 'register'}});
}

const submitForm = async () => {
  if (!validateForm()) {
    errorMessage.value = "Fyll inn alle feltene korrekt.";
    return;
  }

  startLoading();

  try {
    const result = await authStore.register(user);
    if (result.message === "Registration initiated successfully.") {
      await handleSuccess();
    } else {
      errorMessage.value = "Registreringen feilet. Vennligst prøv igjen.";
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
