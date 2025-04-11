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
          class="category-button"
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
  width: 100%;
  display: flex;
  flex-direction: column;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 25px 12px;
  border-bottom: 2px solid #eaeaea;
}

.section-header h2 {
  font-size: 20px;
  color: #2c3e50;
  font-weight: 600;
  margin: 0;
}

.scrollable-container {
  width: 100%;
  overflow-x: auto;
  padding: 20px 25px;
  scrollbar-width: thin;
  scrollbar-color: #888 #f1f1f1;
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
  gap: 15px;
}

.category-button {
  color: #333;
  background-color: #ffffff;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.05);
  padding: 16px;
  min-width: 110px;
  height: 110px;
  border-radius: 12px;
  font-weight: 500;
  display: flex;
  justify-content: center;
  flex-shrink: 0;
  border: none;
  transition: all 0.3s ease;
  cursor: pointer;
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
  background-color: #f0f7ff;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.category-button.active {
  background-color: #e0e0e0;
  border-left: 3px solid #3498db;
}

.category-icon {
  font-size: 36px;
  display: block;
  color: black;
}

.category-name {
  text-align: center;
  font-size: 16px;
  line-height: 1.3;
}

@media (max-width: 768px) {
  .section-header {
    padding: 15px 20px 10px;
  }

  .scrollable-container {
    padding: 15px 20px;
  }

  .category-button {
    min-width: 90px;
    height: 90px;
    padding: 12px;
  }

  .category-icon {
    font-size: 28px;
  }

  .category-name {
    font-size: 14px;
  }
}
</style>
