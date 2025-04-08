// @ts-nocheck
import { createI18n } from "vue-i18n";
import en from "./locales/en.json";
import { translateText as apiTranslateText } from "../services/translation/translationService";

type SupportedLocales = "en" | "no";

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
  if (i18n.global.availableLocales.includes(lang as string)) {
    i18n.global.locale.value = lang as string;
    return;
  }
  try {
    if (lang === "no") {
      const messages = await import("./locales/no.json");
      i18n.global.setLocaleMessage(lang, messages.default || messages);
    } else {
      const messages = structuredClone(en);
      await translateObject(messages, lang);
      i18n.global.setLocaleMessage(lang, messages);
    }
    i18n.global.locale.value = lang as string;
    document.querySelector("html")?.setAttribute("lang", lang);
  } catch (error) {
    console.error(`Failed to load language: ${lang}`, error);
  }
}
async function translateText(text: string, targetLang: SupportedLocales): Promise<string> {
  try {
    // Skip translation for empty strings
    if (!text.trim()) return text;

    // Use your existing translation service
    const translatedText = await apiTranslateText(text, targetLang);
    return translatedText;
  } catch (error) {
    console.error(`Translation error: ${error}`);
    return text; // Return original text if translation fails
  }
}

async function translateObject(
  obj: Record<string, any>,
  targetLang: SupportedLocales
): Promise<void> {
  for (const key in obj) {
    if (typeof obj[key] === "string") {
      obj[key] = await translateText(obj[key], targetLang);
    } else if (typeof obj[key] === "object" && obj[key] !== null) {
      await translateObject(obj[key], targetLang);
    }
  }
}
