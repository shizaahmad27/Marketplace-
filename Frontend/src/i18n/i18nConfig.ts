// src/i18n/index.ts
  import { createI18n } from 'vue-i18n'
  import { translateText } from '../services/translation/translationService'
  import en from './locales/en.json'

  export const i18n = createI18n({
    legacy: false,
    locale: 'en',
    fallbackLocale: 'en',
    messages: {
      en
    }
  })

  export async function loadLanguage(lang: string): Promise<void> {
    if (i18n.global.availableLocales.includes(lang)) {
      i18n.global.locale.value = lang
      return
    }

    try {
      if (lang === 'no') {
        const messages = await import('./locales/no.json')
        i18n.global.setLocaleMessage(lang, messages.default || messages)
      } else {
        const messages = structuredClone(en);
        await translateObject(messages, lang);
        i18n.global.setLocaleMessage(lang, messages);
      }

      i18n.global.locale.value = lang
      document.querySelector('html')?.setAttribute('lang', lang)
    } catch (error) {
      console.error(`Failed to load language: ${lang}`, error)
    }
  }

  async function translateObject(obj: Record<string, any>, targetLang: string): Promise<void> {
    for (const key in obj) {
      if (typeof obj[key] === 'string') {
        obj[key] = await translateText(obj[key], targetLang);
      } else if (typeof obj[key] === 'object' && obj[key] !== null) {
        await translateObject(obj[key], targetLang);
      }
    }
  }
