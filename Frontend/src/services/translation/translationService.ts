/**
 * @fileoverview Utility for translating text using the Google Translate API.
 */

import axios from 'axios'

/**
 * Google Translate API key for authentication.
 * @constant {string}
 */
const GOOGLE_TRANSLATE_API_KEY = 'AIzaSyB9262H7QzSk3tcWVfMS4TU6s2ygH2cX5s';

/**
 * Base URL for the Google Translate API endpoint.
 * @constant {string}
 */
const GOOGLE_TRANSLATE_API_URL = 'https://translation.googleapis.com/language/translate/v2';

/**
 * Decodes HTML entities in a string.
 * @param text - The text to decode
 */
function decodeHtmlEntities(text: string) {
  const textArea = document.createElement('textarea');
  textArea.innerHTML = text;
  return textArea.value;
}

/**
 * Translates text to the specified target language using Google Translate API.
 *
 * @param text - The text to translate
 * @param targetLanguage - The language code to translate to (e.g., 'es' for Spanish, 'fr' for French)
 * @returns Promise<string> A promise that resolves to the translated text. If translation fails, returns the original text.
 * @example
 */
export async function translateText(text: string, targetLanguage: string): Promise<string> {
  try {
    const response = await axios.post(`${GOOGLE_TRANSLATE_API_URL}?key=${GOOGLE_TRANSLATE_API_KEY}`, {
      q: text,
      target: targetLanguage
    });

    const translatedText = response.data.data.translations[0].translatedText;
    return decodeHtmlEntities(translatedText);
  } catch (error: any) {
    console.error('Translation error:', error.response?.data || error.message);
    return text;
  }
}
