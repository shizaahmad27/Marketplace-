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
