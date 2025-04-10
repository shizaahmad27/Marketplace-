<script setup>
/**
 * LanguageSelector.vue
 * Initializes a language selector that integrates with vue-i18n.
 * It retrieves the current locale from i18n and creates a reactive reference
 * to track the selected language in the dropdown.
 */
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { loadLanguage } from '@/i18n/i18nConfig.js'

const { locale } = useI18n()
const selectedLanguage = ref(locale.value)

/**
 * Changes the application language when the user selects a new option
 */
const changeLanguage = async () => {
  console.log(`Changing language to: ${selectedLanguage.value}`)
  try {
    await loadLanguage(selectedLanguage.value)
    console.log(`Language changed to: ${selectedLanguage.value}`)
  } catch (error) {
    console.error('Error changing language:', error)
    // Revert on failure
    selectedLanguage.value = locale.value
  }
}

// Test translation on mount
onMounted(() => {
  console.log('LanguageSelector mounted, current locale:', locale.value)
})
</script>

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

<style scoped>
.language-selector select {
  padding: 0.4rem 0.75rem;
  font-size: 0.8rem;
  background: transparent;
  appearance: none;
  outline: none;
  transition: border 0.2s, box-shadow 0.2s;
}

.language-selector select:focus {
  border: none;
  box-shadow: 0 0 0 2px rgba(37, 99, 235, 0.25);
}
</style>
