// src/components/LanguageSelector.vue
<template>
  <div class="language-selector">
    <select v-model="selectedLanguage" @change="changeLanguage">
      <option value="en">English</option>
      <option value="no">Norsk</option>
      <option value="es">Español</option>
      <option value="fr">Français</option>
      <option value="de">Deutsch</option>
      <option value="zh">中文</option>
      <option value="ja">日本語</option>
      <option value="ru">Русский</option>
      <option value="ar">العربية</option>
    </select>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import { loadLanguage } from '../i18n' // Use relative path

const { locale } = useI18n()
const selectedLanguage = ref(locale.value)

const changeLanguage = async () => {
  await loadLanguage(selectedLanguage.value)
}
</script>

<style scoped>
.language-selector select {
  padding: 0.4rem 0.75rem;
  font-size: 0.8rem;
  background: transparent;
  appearance: none;
  outline: none;
  transition: border 0.2s, box-shadow 0.2s;
}

/* Focus state - removes native blue and adds custom highlight */
.language-selector select:focus {
  border: none; /* Tailwind blue-600 */
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.25); /* Soft blue ring */
}

</style>
