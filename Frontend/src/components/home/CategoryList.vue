<script setup>
/**
 * CategoryList.vue
 * Component to display a list of categories.
 * Each category is represented as a button.
 * When clicked, it navigates to the respective category page.
 * Features a vertical scrollable container when there are many categories.
 */
import { ref, onMounted, watch } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore.js'
import { useRouter } from 'vue-router'
import { useI18n } from "vue-i18n";
import { translateText } from '@/services/translation/translationService'

const categoryStore = useCategoryStore()
const router = useRouter()
const { t, locale } = useI18n(); // Added locale here
const translatedCategories = ref({}); // Added missing ref

/**
 * Translates the category names to the specified target language.
 * @param targetLanguage - The target language to translate the category names to.
 */
const translateCategories = async (targetLanguage) => {
  try {
    // Only translate if not in English (assuming English is original)
    if (targetLanguage !== 'en') {
      const translations = {}

      // Translate each category name
      for (const category of categoryStore.categories) {
        translations[category.id] = await translateText(category.name, targetLanguage)
      }

      translatedCategories.value = translations
    } else {
      // Reset translations for English
      translatedCategories.value = {}
    }
  } catch (error) {
    console.error('Error translating categories:', error)
    // Fallback to empty object
    translatedCategories.value = {}
  }
}

// Watch for language changes to update translations
watch(() => locale.value, (newLocale) => {
  translateCategories(newLocale)
})

/**
 * Fetch category data when component mounts
 * This ensures we have the latest category data from the store
 * before rendering the component
 */
onMounted(async () => {
  if (categoryStore.categories.length === 0) {
    await categoryStore.fetchCategories()
  }

  // Translate categories
  await translateCategories(locale.value)
})

/**
 * Navigate to the selected category page
 * @param {string} categorySlug - URL-friendly identifier for the category
 */
const goToCategory = (categorySlug) => {
  router.push(`/category/${categorySlug}`)
}
</script>

<template>
  <div class="category-list">
    <div class="scrollable-container">
      <div class="buttons">
        <button
          v-for="category in categoryStore.categories"
          :key="category.id"
          @click="goToCategory(category.slug)"
          class="style-button category-button"
        >
          <div class="category-content">
            <span v-if="category.iconName" class="material-icons category-icon">{{ category.iconName }}</span>
            <div class="category-name">{{ translatedCategories[category.id] || category.name}}</div>
          </div>
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/icon?family=Material+Icons');

.category-list {
  text-align: center;
  margin-top: 20px;
  width: 100%;
}

.scrollable-container {
  background-color: #F7F7F7;
  width: 100%;
  overflow-x: auto;
  padding: 20px 0 20px 0;
  scrollbar-width: thin;
  scrollbar-color: #888 #f1f1f1;
  border-radius: 8px;
}

.scrollable-container::-webkit-scrollbar {
  height: 6px;
}

.scrollable-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 10px;
}

.scrollable-container::-webkit-scrollbar-thumb {
  background: #888;
  border-radius: 10px;
}

.scrollable-container::-webkit-scrollbar-thumb:hover {
  background: #555;
}

.buttons {
  display: flex;
  flex-wrap: nowrap;
  gap: 12px;
  padding: 0 10px;
}

.category-button {
  color: #333;
  background-color: #ffffff;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  padding: 16px;
  width: 100px;
  height: 100px;
  border-radius: 4px;
  font-weight: 500;
  justify-content: center;
}

.category-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  height: 100%;
}

.category-button:hover {
  background-color: #f0f0f0;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3);
  transform: translateY(-2px);
  transition: all 0.2s ease;
}

.category-button.active {
  background-color: #e0e0e0;
  border: 2px solid #3A6EA5;
}

.category-icon {
  font-size: 36px;
  display: block;
}

.category-name {
  text-align: center;
  font-size: 16px;
  line-height: 1.3;
}
</style>
