// src/services/translationService.js
import axios from 'axios'

// Not recommended for production - replace with your actual key
const GOOGLE_TRANSLATE_API_KEY = 'AIzaSyB98-oDX0SDDalZYvQLo5vFgqDFkogVBOg';
const GOOGLE_TRANSLATE_API_URL = 'https://translation.googleapis.com/language/translate/v2';

export async function translateText(text, targetLanguage) {
  try {
    const response = await axios.post(`${GOOGLE_TRANSLATE_API_URL}?key=${GOOGLE_TRANSLATE_API_KEY}`, {
      q: text,
      target: targetLanguage
    });

    return response.data.data.translations[0].translatedText;
  } catch (error) {
    console.error('Translation error:', error.response?.data || error.message);
    return text;
  }
}

