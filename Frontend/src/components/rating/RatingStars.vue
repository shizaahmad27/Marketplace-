<script setup lang="ts">
/**
 * RatingStars.vue
 * Displays a 5-star rating with support for half stars and optional interactivity
 */
import { Star, StarHalf } from 'lucide-vue-next';
import { computed } from 'vue';

// Define the component props
const props = defineProps({
  // Current rating value (can include decimals for half stars)
  rating: {
    type: Number,
    required: true
  },
  // Number of ratings to display next to stars
  count: {
    type: Number,
    default: 0
  },
  // Whether users can click to select a rating
  selectable: {
    type: Boolean,
    default: false
  },
  // Whether to show the rating count
  showCount: {
    type: Boolean,
    default: true
  },
  // Star color (default is gold)
  color: {
    type: String,
    default: "#FFD700"
  }
});

// Define events that this component can emit
const emit = defineEmits(['update:rating']);

// Computed property for star color
const starColor = computed(() => props.color);

// Function to handle rating selection when stars are clicked
const selectRating = (rating: number) => {
  if (props.selectable) {
    emit('update:rating', rating);
  }
};
</script>

<template>
  <div class="rating-stars">
    <!-- Loop through 5 stars -->
    <div v-for="index in 5" :key="index"
         class="star-container"
         :class="{ selectable: selectable }"
         @click="selectable ? selectRating(index) : null"
         :title="selectable ? `Rate ${index} stars` : `${rating} out of 5 stars`">

      <!-- Full star - shown when index is less than or equal to the floor of rating -->
      <Star v-if="index <= Math.floor(rating)"
            :size="20"
            :class="['star', 'filled']"
            :color="starColor"
            :fill="starColor"
            strokeWidth={1.5} />

      <!-- Half star - shown when index minus 0.5 is less than or equal to rating -->
      <div v-else-if="index - 0.5 <= rating" class="half-star-container">
        <!-- Background star (faded) -->
        <Star
          :size="20"
          :class="['star', 'half-filled']"
          :color="starColor"
          strokeWidth={1.5}
          :style="{ position: 'absolute', opacity: 0.3 }" />
        <!-- Half star overlay -->
        <StarHalf
          :size="20"
          :class="['star', 'half-filled']"
          :color="starColor"
          :fill="starColor"
          strokeWidth={1.5} />
      </div>

      <!-- Empty star - shown for remaining positions -->
      <Star v-else
            :size="20"
            :class="['star', 'empty']"
            :color="starColor"
            strokeWidth={1.5}
            :style="{ opacity: 0.3 }" />
    </div>
    <!-- Rating count display (optional) -->
    <span v-if="showCount" class="rating-count">({{ count }})</span>
  </div>
</template>

<style scoped>
.rating-stars {
  display: flex;
  align-items: center;
}

.star-container {
  margin-right: 2px;
  cursor: default;
  display: flex;
  align-items: center;
  position: relative;
}

.half-star-container {
  position: relative;
}

.star-container.selectable {
  cursor: pointer;
}

.star-container.selectable:hover {
  transform: scale(1.2);
  transition: transform 0.2s ease;
}

.star-container.selectable:hover .star {
  fill: v-bind(starColor);
}

.rating-count {
  margin-left: 5px;
  font-size: 14px;
  color: #666;
}

@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); }
}

.star-container.selectable:active .star {
  animation: pulse 0.3s ease;
}
</style>
