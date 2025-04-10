// @ts-nocheck
import { createI18n } from "vue-i18n";
import en from "./locales/en.json";
import { translateText as apiTranslateText } from "../services/translation/translationService";

type SupportedLocales = "en" | "no" | "es" | "de" | "fr" | "zh" | "ja" | "ru" | "ar";

// Define a proper message format that supports nested structures
type MessageSchema = {
  [key: string]: string | MessageSchema;
}

type Messages = {
  [key in SupportedLocales]?: MessageSchema;
}

// Create i18n instance with just English at initialization
export const i18n = createI18n({
  legacy: false,
  locale: "en" as SupportedLocales,
  fallbackLocale: "en" as SupportedLocales,
  messages: {
    en: en
  }
});

// Move dynamic imports inside the loadLanguage function
export async function loadLanguage(lang: SupportedLocales): Promise<void> {
  // Return early if the language is already loaded
  if (i18n.global.availableLocales.includes(lang as string)) {
    i18n.global.locale.value = lang as string;
    document.querySelector("html")?.setAttribute("lang", lang);
    return;
  }

  try {
    let messages;

    switch (lang) {
      case "en":
        // English is already loaded by default
        break;

      case "no":
        messages = await import("./locales/no.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "fr":
        messages = await import("./locales/fr.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "es":
        messages = await import("./locales/es.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "de":
        messages = await import("./locales/de.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "zh":
        messages = await import("./locales/zh.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "ja":
        messages = await import("./locales/ja.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "ru":
        messages = await import("./locales/ru.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;

      case "ar":
        messages = await import("./locales/ar.json");
        i18n.global.setLocaleMessage(lang, messages.default || messages);
        break;
    }

    i18n.global.locale.value = lang as string;
    document.querySelector("html")?.setAttribute("lang", lang);

  } catch (error) {
    console.error(`Failed to load language: ${lang}`, error);
  }
}

// Optional: Preload all languages in the background for instant switching
export function preloadAllLanguages(): void {
  // This can be called at app initialization if you want all languages preloaded
  setTimeout(() => {
    const languages: SupportedLocales[] = ["no", "es", "de", "fr"];
    languages.forEach(lang => {
      // Don't await, just load in background
      loadLanguage(lang).catch(error => {
        console.warn(`Failed to preload ${lang}:`, error);
      });
    });
  }, 2000); // Delay to avoid interfering with initial app loading
}
