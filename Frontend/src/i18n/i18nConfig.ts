// @ts-nocheck
import { createI18n } from "vue-i18n";
import en from "./locales/en.json";
import { translateText as apiTranslateText } from "../services/translation/translationService";

type SupportedLocales = "en" | "no" | "es" | "de" | "fr" | "zh" | "ja" | "ru" | "ar";

const noMessages = await import("./locales/no.json");
const frMessages = await import("./locales/fr.json");
const esMessages = await import("./locales/es.json");
const deMessages = await import("./locales/de.json");
const zhMessages = await import("./locales/zh.json");
const jaMessages = await import("./locales/ja.json");
const ruMessages = await import("./locales/ru.json");
const arMessages = await import("./locales/ar.json");

// Define a proper message format that supports nested structures
type MessageSchema = {
  [key: string]: string | MessageSchema;
}

type Messages = {
  [key in SupportedLocales]?: MessageSchema;
}

export const i18n = createI18n({
  legacy: false,
  locale: "en" as SupportedLocales,
  fallbackLocale: "en" as SupportedLocales,
  messages: {
    en: en
  }
});

export async function loadLanguage(lang: SupportedLocales): Promise<void> {
  // Return early if the language is already loaded
  if (i18n.global.availableLocales.includes(lang as string)) {
    i18n.global.locale.value = lang as string;
    document.querySelector("html")?.setAttribute("lang", lang);
    return;
  }

  try {
    switch (lang) {
      case "en":
        // English is already loaded by default
        break;

      case "no":
        i18n.global.setLocaleMessage(lang, noMessages.default || noMessages);
        break;

      case "fr":
        i18n.global.setLocaleMessage(lang, frMessages.default || frMessages);
        break;

      case "es":
        i18n.global.setLocaleMessage(lang, esMessages.default || esMessages);
        break;

      case "de":
        i18n.global.setLocaleMessage(lang, deMessages.default || deMessages);
        break;

      case "zh":
        i18n.global.setLocaleMessage(lang, zhMessages.default || zhMessages);
        break;

      case "ja":
        i18n.global.setLocaleMessage(lang, jaMessages.default || jaMessages);
        break;

      case "ru":
        i18n.global.setLocaleMessage(lang, ruMessages.default || ruMessages);
        break;

      case "ar":
        i18n.global.setLocaleMessage(lang, arMessages.default || arMessages);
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
