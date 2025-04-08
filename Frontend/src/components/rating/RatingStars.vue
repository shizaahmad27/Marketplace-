<template>
  <div class="rating-stars">
    <div v-for="index in 5" :key="index"
         class="star-container"
         :class="{ selectable: selectable }"
         @click="selectable ? selectRating(index) : null"
         :title="selectable ? `Rate ${index} stars` : `${rating} out of 5 stars`">

      <!-- Full star -->
      <Star v-if="index <= Math.floor(rating)"
            :size="20"
            :class="['star', 'filled']"
            :color="starColor"
            :fill="starColor"
            strokeWidth={1.5} />

      <!-- Half star -->
      <div v-else-if="index - 0.5 <= rating" class="half-star-container">
        <Star
          :size="20"
          :class="['star', 'half-filled']"
          :color="starColor"
          strokeWidth={1.5}
          :style="{ position: 'absolute', opacity: 0.3 }" />
        <StarHalf
          :size="20"
          :class="['star', 'half-filled']"
          :color="starColor"
          :fill="starColor"
          strokeWidth={1.5} />
      </div>

      <!-- Empty star -->
      <Star v-else
            :size="20"
            :class="['star', 'empty']"
            :color="starColor"
            strokeWidth={1.5}
            :style="{ opacity: 0.3 }" />
    </div>
    <span v-if="showCount" class="rating-count">({{ count }})</span>
  </div>
</template>

<script setup lang="ts">
import { Star, StarHalf } from 'lucide-vue-next';
import { computed } from 'vue';

const props = defineProps({
  rating: {
    type: Number,
    required: true
  },
  count: {
    type: Number,
    default: 0
  },
  selectable: {
    type: Boolean,
    default: false
  },
  showCount: {
    type: Boolean,
    default: true
  },
  color: {
    type: String,
    default: "#FFD700" // Gold color for stars
  }
});

const emit = defineEmits(['update:rating']);

const starColor = computed(() => props.color);

const selectRating = (rating: number) => {
  if (props.selectable) {
    emit('update:rating', rating);
  }
};
</script>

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

/* Animation for when stars are clicked */
@keyframes pulse {
  0% { transform: scale(1); }
  50% { transform: scale(1.2); }
  100% { transform: scale(1); }
}

.star-container.selectable:active .star {
  animation: pulse 0.3s ease;
}
</style>
