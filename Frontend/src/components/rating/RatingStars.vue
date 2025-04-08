// src/components/rating/RatingStars.vue
<template>
  <div class="rating-stars">
    <i v-for="index in 5" :key="index"
       :class="[
         'fas',
         index <= Math.floor(rating) ? 'fa-star' :
         (index - 0.5 <= rating) ? 'fa-star-half-alt' : 'far fa-star',
         selectable ? 'selectable' : ''
       ]"
       :style="{ color: starColor }"
       @click="selectable ? selectRating(index) : null"
       :title="selectable ? `Rate ${index} stars` : `${rating} out of 5 stars`">
    </i>
    <span v-if="showCount" class="rating-count">({{ count }})</span>
  </div>
</template>

<script setup lang="ts">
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

.rating-stars i {
  margin-right: 2px;
  cursor: default;
}

.rating-stars i.selectable {
  cursor: pointer;
}

.rating-count {
  margin-left: 5px;
  font-size: 14px;
  color: #666;
}

.rating-stars i.selectable:hover {
  transform: scale(1.2);
  transition: transform 0.2s ease;
}
</style>
