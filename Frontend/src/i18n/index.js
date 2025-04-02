// src/i18n/index.js
import { createI18n } from 'vue-i18n'
import { translateText } from '../services/translation/translationService.js'
import en from './locales/en.json'

export const i18n = createI18n({
  legacy: false,
  locale: 'en',
  fallbackLocale: 'en',
  messages: {
    en
  }
})

// Function to load a language dynamically
export async function loadLanguage(lang) {
  // Skip if already loaded
  if (i18n.global.availableLocales.includes(lang)) {
    i18n.global.locale.value = lang
    return
  }

  try {
    // For predefined languages, use JSON import
    if (lang === 'no') {
      const messages = await import('./locales/no.json')
      i18n.global.setLocaleMessage(lang, messages.default || messages)
    } else {
      // For other languages, dynamically translate from English
      const messages = structuredClone(en);
      // This is a recursive function we'll define below
      await translateObject(messages, lang);
      i18n.global.setLocaleMessage(lang, messages);
    }

    i18n.global.locale.value = lang
    document.querySelector('html').setAttribute('lang', lang)
  } catch (error) {
    console.error(`Failed to load language: ${lang}`, error)
  }
}

// Helper function to recursively translate an object
async function translateObject(obj, targetLang) {
  for (const key in obj) {
    if (typeof obj[key] === 'string') {
      obj[key] = await translateText(obj[key], targetLang);
    } else if (typeof obj[key] === 'object') {
      await translateObject(obj[key], targetLang);
    }
  }
}
