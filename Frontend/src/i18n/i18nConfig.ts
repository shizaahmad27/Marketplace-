import { createI18n, VueMessageType } from "vue-i18n";
import en from "./locales/en.json";

type SupportedLocales = "en" | "no";

interface Messages {
  en: Record<string, VueMessageType>;
  no?: Record<string, VueMessageType>;
}

export const i18n = createI18n<false, SupportedLocales, Messages>({
  legacy: false,
  locale: "en",
  fallbackLocale: "en",
  messages: {
    en: en as Record<string, VueMessageType>
  }
});

// If your loadLanguage function accepts only "en" | "no", update its parameter type:
export async function loadLanguage(lang: SupportedLocales): Promise<void> {
  if (i18n.global.availableLocales.includes(lang)) {
    i18n.global.locale.value = lang;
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
    i18n.global.locale.value = lang;
    document.querySelector("html")?.setAttribute("lang", lang);
  } catch (error) {
    console.error(`Failed to load language: ${lang}`, error);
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
