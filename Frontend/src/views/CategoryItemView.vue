<script setup lang="ts">
            import { ref, computed, onMounted, watch } from 'vue';
            import { useRoute } from 'vue-router';
            import { useCategoryStore } from '@/stores/categoryStore';
            import { useItemStore } from '@/stores/itemStore';
            import ItemList from '@/components/ItemList.vue';

            const route = useRoute();
            const categoryStore = useCategoryStore();
            const itemStore = useItemStore();

            const categorySlug = ref(route.params.slug as string);

            onMounted(async () => {
              try {
                console.log("Current route:", route.path, route.params);
                await categoryStore.fetchCategories();
                await itemStore.fetchItems();
              } catch (error) {
                console.error("Error in onMounted:", error);
              }
            });

            // Watch for route changes
            watch(
              () => route.params.slug,
              (newSlug) => {
                categorySlug.value = newSlug as string;
              }
            );

            const category = computed(() => {
              const found = categoryStore.getCategoryBySlug(categorySlug.value);
              return found;
            });

            const filteredItems = computed(() => {
              if (!category.value) return [];

              return itemStore.items.filter(item => {
                if (!item) return false;

                const categoryId = item.categoryId || (item.category && item.category.id);
                return categoryId === category.value.id;
              });
            });

            // Items data for the ItemList component
            const displayItems = computed(() => {
              return filteredItems.value.map(item => ({
                id: item.id,
                title: item.name || item.title
              }));
            });

            // Images data for the ItemList component
            const displayImages = computed(() => {
              return filteredItems.value.map(item => ({
                itemId: item.id,
                imageUrl: item.imageUrl || '/placeholder-image.jpg'
              }));
            });
            </script>

            <template>
              <div class="category-view">
                <h1 v-if="category">{{ category.name }}</h1>
                <h1 v-else>Category not found</h1>

                <p v-if="category">{{ category.description }}</p>

                <div v-if="displayItems.length > 0">
                  <ItemList :items="displayItems" :image="displayImages" />
                </div>
                <div v-else>
                  <p>No items found in this category.</p>
                </div>
              </div>
            </template>
