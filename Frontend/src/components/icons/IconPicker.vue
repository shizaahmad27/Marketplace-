<script>
/**
 * IconPicker.vue
 * Component that implements a categorized icon picker with search functionality.
 * It manages state for the picker visibility, selected icon, search query,
 * and tracks the current category for filtering icon display.
 */

import { ref, computed, watch, onMounted } from 'vue';

// Predefined collection of icons organized by category
const CATEGORIZED_ICONS = {
  'Products': [
    'shopping_cart', 'shopping_bag', 'local_offer', 'loyalty', 'redeem',
    'inventory', 'receipt', 'sell', 'storefront', 'store', 'category',
    'local_mall', 'add_shopping_cart', 'price_check', 'price_change'
  ],
  'Money': [
    'attach_money', 'money', 'credit_card', 'payments', 'account_balance',
    'account_balance_wallet', 'currency_exchange', 'request_quote', 'savings',
    'wallet', 'receipt_long', 'receipt', 'point_of_sale'
  ],
  'Shipping': [
    'local_shipping', 'delivery_dining', 'send', 'inventory_2', 'inventory',
    'place', 'location_on', 'map', 'directions', 'local_post_office',
    'home', 'apartment', 'house', 'location_city', 'pin_drop'
  ],
  'Communication': [
    'message', 'chat', 'email', 'phone', 'contact_phone', 'contacts',
    'contact_mail', 'alternate_email', 'support_agent', 'sms', 'forum',
    'question_answer', 'feedback', 'reviews'
  ],
  'User': [
    'person', 'account_circle', 'people', 'group', 'verified_user',
    'how_to_reg', 'person_add', 'admin_panel_settings', 'supervisor_account',
    'manage_accounts', 'perm_identity', 'face'
  ],
  'Actions': [
    'search', 'add', 'remove', 'edit', 'delete', 'favorite', 'star',
    'check', 'done_all', 'close', 'refresh', 'sort', 'filter_list',
    'visibility', 'visibility_off', 'share', 'file_upload', 'file_download'
  ],
  'Status': [
    'info', 'error', 'warning', 'help', 'verified', 'new_releases',
    'thumb_up', 'thumb_down', 'trending_up', 'trending_down', 'flag',
    'report_problem', 'speed', 'history', 'update', 'published_with_changes'
  ],
  'Media': [
    'photo_camera', 'add_a_photo', 'image', 'collections', 'photo_library',
    'add_photo_alternate', 'videocam', 'video_library', 'add_to_photos',
    'filter', 'crop', 'auto_awesome', 'auto_fix_high'
  ],
  'Vehicles': [
    'directions_car', 'electric_car', 'two_wheeler', 'motorcycle', 'pedal_bike',
    'time_to_leave', 'local_taxi', 'directions_bus', 'directions_railway',
    'electric_bike', 'electric_scooter', 'electric_moped', 'local_gas_station',
    'car_repair', 'car_rental', 'commute', 'drive_eta', 'ev_station'
  ],
  'Furniture': [
    'chair', 'weekend', 'deck', 'bed', 'chair_alt',
    'table_restaurant', 'table_bar', 'countertops', 'kitchen', 'bathroom',
    'living', 'bedroom', 'dining', 'curtains', 'light',
    'lamp', 'door_front', 'door_sliding', 'desk', 'drawer'
  ],
  'Electronics': [
    'devices', 'smartphone', 'laptop', 'desktop_windows', 'tv',
    'computer', 'phone_android', 'phone_iphone', 'tablet_android', 'tablet_mac',
    'headphones', 'headset', 'keyboard', 'mouse', 'memory',
    'watch', 'camera', 'videogame_asset', 'power', 'battery_full',
    'router', 'scanner', 'printer', 'connected_tv', 'speaker'
  ],
  'Clothing': [
    'checkroom', 'dry_cleaning', 'iron', 'wash', 'laundry',
    'style', 'design_services', 'diamond', 'watch', 'earbuds',
    'eyeglasses', 'umbrella', 'backpack', 'luggage', 'shopping_bag',
    'palette', 'cut', 'colorize', 'waves', 'pattern'
  ],
  'Sports': [
    'sports', 'sports_soccer', 'sports_football', 'sports_baseball',
    'sports_basketball', 'sports_volleyball', 'sports_cricket', 'sports_tennis',
    'sports_handball', 'sports_rugby', 'sports_hockey', 'sports_mma',
    'sports_golf', 'sports_motorsports', 'sports_esports', 'fitness_center',
    'pool', 'hiking', 'snowboarding', 'skateboarding'
  ],
  'Home & Garden': [
    'yard', 'outdoor_garden', 'grass', 'deck', 'fence',
    'holiday_village', 'cottage', 'agriculture', 'park', 'grass',
    'local_florist', 'spa', 'sanitizer', 'cleaning_services', 'electrical_services',
    'plumbing', 'carpenter', 'roofing', 'foundation', 'water_drop',
    'thermostat', 'nest_cam_wired_stand', 'tools', 'hardware', 'build'
  ],
  'Baby & Kids': [
    'child_care', 'child_friendly', 'crib', 'stroller', 'toys',
    'smart_toy', 'baby_changing_station', 'family_restroom', 'book', 'menu_book',
    'school', 'class', 'science', 'sports_esports', 'emoji_events',
    'games', 'cake', 'celebration', 'extension', 'emoji_objects'
  ],
  'Pets': [
    'pets', 'cruelty_free', 'egg', 'egg_alt', 'park',
    'nature', 'grass', 'water', 'air', 'no_food',
    'pest_control', 'pest_control_rodent', 'healing', 'medication', 'vaccines'
  ],
  'Real Estate': [
    'home', 'apartment', 'house', 'villa', 'gite',
    'holiday_village', 'cottage', 'bungalow', 'location_city', 'business',
    'corporate_fare', 'domain', 'store', 'storefront', 'warehouse',
    'garage', 'balcony', 'fence', 'yard', 'other_houses'
  ],
  'Books & Media': [
    'book', 'menu_book', 'bookmark', 'library_books', 'auto_stories',
    'music_note', 'queue_music', 'album', 'audio_file', 'my_library_music',
    'movie', 'theaters', 'live_tv', 'subscriptions', 'video_library',
    'video_file', 'games', 'extension', 'campaign'
  ]
};

// Helper function to flatten all icons into a single array
const getAllIcons = () => {
  return Object.values(CATEGORIZED_ICONS).flat();
};

export default {
  name: 'IconPicker',
  props: {
    buttonText: {
      type: String,
      default: 'Select an icon'
    },
    title: {
      type: String,
      default: 'Select an icon'
    },
    iconPreview: {
      type: Boolean,
      default: true
    },
    iconColor: {
      type: String,
      default: '#000000'
    },
    iconPlaceholder: {
      type: String,
      default: ''
    },
    category: {
      type: String,
      default: ''
    },
    enableCategories: {
      type: Boolean,
      default: true
    }
  },
  setup(props, { emit }) {
    const showPicker = ref(false);
    const selectedIcon = ref(props.iconPlaceholder || '');
    const searchQuery = ref('');
    const searchAllCategories = ref(true);
    const categorizedIcons = ref(CATEGORIZED_ICONS);
    const currentCategory = ref(props.category || 'Products');
    const allIcons = computed(() => getAllIcons());
    const fontsLoaded = ref(false);

    // Ensures Material Icons font is loaded properly
    const loadFonts = () => {
      // Check if Material Icons is already loaded
      if (document.fonts) {
        document.fonts.ready.then(() => {
          const materialIconsLoaded = Array.from(document.fonts).some(
            font => font.family.toLowerCase() === 'material icons' && font.status === 'loaded'
          );

          if (!materialIconsLoaded) {
            // If not loaded, create and append a link element to load it
            const link = document.createElement('link');
            link.rel = 'stylesheet';
            link.href = 'https://fonts.googleapis.com/icon?family=Material+Icons';
            link.onload = () => { fontsLoaded.value = true; };
            document.head.appendChild(link);
          } else {
            fontsLoaded.value = true;
          }
        });
      } else {
        // Fallback for browsers that don't support document.fonts
        const link = document.createElement('link');
        link.rel = 'stylesheet';
        link.href = 'https://fonts.googleapis.com/icon?family=Material+Icons';
        link.onload = () => { fontsLoaded.value = true; };
        document.head.appendChild(link);
      }
    };

    onMounted(() => {
      loadFonts();
    });

    // Determines if search is being performed across all categories
    const isSearchingAll = computed(() => {
      return searchAllCategories.value && searchQuery.value.trim() !== '';
    });

    // Search results when searching across all categories
    const searchResults = computed(() => {
      if (!isSearchingAll.value) return [];

      const query = searchQuery.value.toLowerCase();
      const results = [];

      Object.entries(categorizedIcons.value).forEach(([category, icons]) => {
        icons.forEach(icon => {
          if (icon.toLowerCase().includes(query)) {
            results.push({ category, icon });
          }
        });
      });

      return results;
    });

    // Groups search results by their categories
    const groupedSearchResults = computed(() => {
      if (!isSearchingAll.value) return {};

      const grouped = {};

      searchResults.value.forEach(({ category, icon }) => {
        if (!grouped[category]) {
          grouped[category] = [];
        }
        grouped[category].push(icon);
      });

      return grouped;
    });

    // Filters icons based on current category and search query
    const displayedIcons = computed(() => {
      if (isSearchingAll.value) return [];

      let iconsToFilter;

      if (props.enableCategories) {
        iconsToFilter = categorizedIcons.value[currentCategory.value] || [];
      } else {
        iconsToFilter = allIcons.value;
      }

      if (searchQuery.value.trim() === '') {
        return iconsToFilter;
      } else {
        const query = searchQuery.value.toLowerCase();
        return iconsToFilter.filter(icon =>
          icon.toLowerCase().includes(query)
        );
      }
    });

    const togglePicker = () => {
      showPicker.value = !showPicker.value;
      if (showPicker.value) {
        searchQuery.value = '';

        if (props.category && categorizedIcons.value[props.category]) {
          currentCategory.value = props.category;
        }
      }
    };

    const closePicker = () => {
      showPicker.value = false;
    };

    const selectIcon = (icon) => {
      selectedIcon.value = icon;
      emit('selected', icon);
      closePicker();
    };

    const selectCategory = (category) => {
      currentCategory.value = category;
      searchQuery.value = '';
    };

    const filterIcons = () => {
      // Implementation left intentionally empty as in original code
    };

    // Syncs component with parent changes to category prop
    watch(() => props.category, (newCategory) => {
      if (newCategory && categorizedIcons.value[newCategory]) {
        currentCategory.value = newCategory;
      }
    });

    return {
      showPicker,
      selectedIcon,
      searchQuery,
      searchAllCategories,
      categorizedIcons,
      currentCategory,
      isSearchingAll,
      searchResults,
      groupedSearchResults,
      displayedIcons,
      togglePicker,
      closePicker,
      selectIcon,
      selectCategory,
      filterIcons,
      fontsLoaded
    };
  }
};
</script>

<template>
  <div class="icon-picker-container">
    <button
      @click="togglePicker"
      class="icon-select-button"
      :class="{ 'has-icon': selectedIcon }"
    >
      <span v-if="selectedIcon && iconPreview" class="selected-icon">
        <span class="material-icons-wrapper">{{ selectedIcon }}</span>
      </span>
      <span class="button-text">{{ buttonText }}</span>
    </button>

    <div v-if="showPicker" class="icon-modal-backdrop" @click="closePicker"></div>
    <div v-if="showPicker" class="icon-modal">
      <div class="icon-modal-header">
        <h3>{{ title }}</h3>
        <div class="search-container">
          <input
            type="text"
            v-model="searchQuery"
            placeholder="Search all icons..."
            class="search-input"
            @input="filterIcons"
          />
          <div class="search-scope">
            <label class="search-scope-label">
              <input
                type="checkbox"
                v-model="searchAllCategories"
                class="search-scope-checkbox"
              >
              <span>Search all categories</span>
            </label>
          </div>
        </div>
        <button @click="closePicker" class="close-button">×</button>
      </div>

      <div class="category-tabs" v-if="enableCategories && !isSearchingAll">
        <button
          v-for="cat in Object.keys(categorizedIcons)"
          :key="cat"
          @click="selectCategory(cat)"
          class="category-tab"
          :class="{ 'active': cat === currentCategory }"
        >
          {{ cat }}
        </button>
      </div>

      <div v-if="isSearchingAll && searchResults.length > 0" class="category-results">
        <div
          v-for="(results, category) in groupedSearchResults"
          :key="category"
          class="category-group"
        >
          <h4 class="category-title">{{ category }}</h4>
          <div class="icon-category-grid">
            <div
              v-for="icon in results"
              :key="`${category}-${icon}`"
              class="icon-item"
              :class="{ 'selected': icon === selectedIcon }"
              @click="selectIcon(icon)"
            >
              <span class="material-icons-wrapper" :style="{ color: iconColor }">{{ icon }}</span>
              <span class="icon-name">{{ icon }}</span>
            </div>
          </div>
        </div>
      </div>

      <div v-else class="icon-grid">
        <div
          v-for="icon in displayedIcons"
          :key="icon"
          class="icon-item"
          :class="{ 'selected': icon === selectedIcon }"
          @click="selectIcon(icon)"
        >
          <span class="material-icons-wrapper" :style="{ color: iconColor }">{{ icon }}</span>
          <span class="icon-name">{{ icon }}</span>
        </div>
        <div v-if="displayedIcons.length === 0" class="no-results">
          No icons found for "{{ searchQuery }}"
        </div>
      </div>
    </div>
  </div>
</template>


<style>
/* Global styles for Material Icons font to ensure Safari compatibility */
@font-face {
  font-family: 'Material Icons';
  font-style: normal;
  font-weight: 400;
  src: url(https://fonts.gstatic.com/s/materialicons/v140/flUhRq6tzZclQEJ-Vdg-IuiaDsNc.woff2) format('woff2');
}

.material-icons-wrapper {
  font-family: 'Material Icons';
  font-weight: normal;
  font-style: normal;
  font-size: 24px;
  line-height: 1;
  letter-spacing: normal;
  text-transform: none;
  display: inline-block;
  white-space: nowrap;
  word-wrap: normal;
  direction: ltr;
  -webkit-font-feature-settings: 'liga';
  -webkit-font-smoothing: antialiased;
  text-rendering: optimizeLegibility;
  -moz-osx-font-smoothing: grayscale;
}
</style>

<style scoped>
.icon-picker-container {
  position: relative;
  display: inline-block;
}

.icon-select-button {
  display: flex;
  align-items: center;
  background-color: #f5f5f5;
  border: 1px solid #ddd;
  border-radius: 4px;
  padding: 8px 12px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.icon-select-button:hover {
  background-color: #e0e0e0;
}

.icon-select-button.has-icon {
  background-color: #e8f4fe;
  border-color: #a0cdf5;
}

.selected-icon {
  margin-right: 8px;
  display: flex;
  align-items: center;
}

.icon-modal-backdrop {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 999;
}

.icon-modal {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
  width: 90%;
  max-width: 600px;
  max-height: 80vh;
  display: flex;
  flex-direction: column;
  z-index: 1000;
  overflow: hidden;
}

.icon-modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border-bottom: 1px solid #eee;
}

.icon-modal-header h3 {
  margin: 0;
  font-size: 18px;
}

.search-container {
  flex-grow: 1;
  margin: 0 20px;
}

.search-input {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 14px;
}

.search-scope {
  margin-top: 6px;
  font-size: 12px;
  display: flex;
  align-items: center;
}

.search-scope-label {
  display: flex;
  align-items: center;
  cursor: pointer;
}

.search-scope-checkbox {
  margin-right: 5px;
}

.close-button {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #777;
}

.category-tabs {
  display: flex;
  overflow-x: auto;
  padding: 8px 16px;
  border-bottom: 1px solid #eee;
}

.category-tab {
  white-space: nowrap;
  background: none;
  border: none;
  padding: 8px 12px;
  margin-right: 8px;
  border-radius: 16px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s ease;
}

.category-tab:hover {
  background-color: #f5f5f5;
}

.category-tab.active {
  background-color: #e3f2fd;
  color: #1976d2;
  font-weight: 500;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 12px;
  padding: 16px;
  overflow-y: auto;
  max-height: calc(80vh - 130px);
}

.category-results {
  padding: 16px;
  overflow-y: auto;
  max-height: calc(80vh - 130px);
}

.category-group {
  margin-bottom: 20px;
}

.category-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #1976d2;
  padding-bottom: 5px;
  border-bottom: 1px solid #e0e0e0;
}

.icon-category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 12px;
}

.icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.icon-item:hover {
  background-color: #f5f5f5;
}

.icon-item.selected {
  background-color: #e3f2fd;
  border: 1px solid #90caf9;
}

.icon-name {
  font-size: 12px;
  text-align: center;
  word-break: break-word;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.no-results {
  grid-column: 1 / -1;
  text-align: center;
  padding: 20px;
  color: #777;
}

@media (max-width: 480px) {
  .icon-grid, .icon-category-grid {
    grid-template-columns: repeat(auto-fill, minmax(60px, 1fr));
  }

  .category-tabs {
    padding: 8px;
  }

  .category-tab {
    padding: 6px 10px;
    font-size: 13px;
  }
}
</style>
