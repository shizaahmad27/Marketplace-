<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useItemStore} from '@/stores/itemStore.ts'
import { useImageStore } from '@/stores/imageStore.ts'

const route = useRoute();
const router = useRouter();
const itemStore = useItemStore()

const itemId = route.params.itemId as string
const item = itemStore.getItemById(parseFloat(itemId))

// Location form variables
const streetAddress = ref('')
const postalCode = ref('')
const city = ref('')
const country = ref('')
const locationError = ref('')

const cardName = ref('')
const cardNumber = ref('')
const expiryDate = ref('')
const cvv = ref('')

// Computed properties for item coordinates
const itemLat = computed(() => item?.location.latitude)
const itemLong = computed(() => item?.location.longitude)

const handleSubmit = () => {
  console.log("buying item with id: ", itemId)

  itemStore.buyItem(parseInt(itemId));

  router.push('/user-profile')
}

const formatCardNumber = (event: Event) => {
  const input = event.target as HTMLInputElement
  // Remove all non-digit characters
  let value = input.value.replace(/\D/g, '')
  // Limit to 16 digits
  value = value.substring(0, 16)
  // Format with spaces every 4 digits
  const formatted = []
  for (let i = 0; i < value.length; i += 4) {
    formatted.push(value.substring(i, i + 4))
  }
  cardNumber.value = formatted.join(' ')
}

const validatePostalCode = (event: Event) => {
  const key = (event as KeyboardEvent).key;
  const allowedKeys = ['Backspace', 'Delete', 'Tab', 'ArrowLeft', 'ArrowRight'];

  if (!/^\d$/.test(key) && !allowedKeys.includes(key)) {
    event.preventDefault();
    return;
  }

}
const formatExpiryDate = (event: Event) => {
  const input = event.target as HTMLInputElement
  // Remove all non-digit characters
  let value = input.value.replace(/\D/g, '')
  // Limit to 4 digits
  value = value.substring(0, 4)
  // Format as MM/YY
  if (value.length > 2) {
    expiryDate.value = value.substring(0, 2) + '/' + value.substring(2)
  } else {
    expiryDate.value = value
  }
}
</script>
<template>
  <div class="container">
    <h1>Payment Information</h1>
    <div class="order-summary">
      <h2>Order Summary</h2>
      <div class="order-item">
        <div class="item-details">
          <span class="item-name">{{ item?.name }}</span>
          <span class="item-price">{{ item?.price }}</span>
        </div>
        <div class="total">
          <span>Total:</span>
          <span>{{ item?.price }}</span>
        </div>
      </div>
    </div>
    <form id="payment-form" @submit="handleSubmit">
      <!-- Card Information -->
      <div class="form-group">
        <label for="card-name">Name on Card</label>
        <input
          type="text"
          id="card-name"
          v-model="cardName"
          placeholder="John Smith"
          maxlength="50"
          required
        >
      </div>

      <div class="form-group">
        <label for="card-number">Card Number</label>
        <input
          type="text"
          id="card-number"
          v-model="cardNumber"
          placeholder="1234 5678 9012 3456"
          maxlength="19"
          @input="formatCardNumber"
          required
        >
      </div>

      <div class="card-details">
        <div class="form-group">
          <label for="expiry-date">Expiration Date</label>
          <input
            type="text"
            id="expiry-date"
            v-model="expiryDate"
            placeholder="MM/YY"
            maxlength="5"
            @input="formatExpiryDate"
            required
          >
        </div>
        <div class="form-group">
          <label for="cvv">CVV</label>
          <input
            type="text"
            id="cvv"
            v-model="cvv"
            placeholder="123"
            maxlength="3"
            required
          >
        </div>
      </div>

      <!-- Location Section -->
      <div class="location-section">
        <h3>Location</h3>
        <div class="form-group">
          <label for="street-address">Street Address*</label>
          <input
            id="street-address"
            v-model="streetAddress"
            type="text"
            placeholder="Storgata 1"
            maxlength="100"
            required
          />
        </div>
        <div class="form-group">
          <label for="postal-code">Postal Code</label>
          <input
            id="postal-code"
            v-model="postalCode"
            type="text"
            placeholder="0157"
            maxlength="4"
            @keydown="validatePostalCode"
          />
        </div>
        <div class="form-group">
          <label for="city">City*</label>
          <input
            id="city"
            v-model="city"
            type="text"
            placeholder="Oslo"
            maxlength="50"
            required
          />
        </div>
        <div class="form-group">
          <label for="country">Country</label>
          <input
            id="country"
            v-model="country"
            type="text"
            maxlength="50"
          />
        </div>
        <div v-if="locationError" class="error-message">
          {{ locationError }}
        </div>
        <div v-if="itemLat && itemLong" class="coordinates-display">
          <small>Coordinates: {{ itemLat }}, {{ itemLong }}</small>
        </div>
      </div>

      <button type="submit" class="btn-submit">Complete Payment</button>
      <div class="secure-info">
        <i class="fas fa-lock"></i> Your payment information is secure and encrypted
      </div>
    </form>
  </div>
</template>

<style scoped>
body {
  font-family: Arial, sans-serif;
  margin: 0;
  padding: 20px;
  background-color: #f5f5f5;
  color: #333;
}
.container {
  max-width: 600px;
  margin: 0 auto;
  background-color: white;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
h1 {
  text-align: center;
  margin-bottom: 30px;
  color: #2c3e50;
}
h2, h3 {
  color: #2c3e50;
  margin-top: 25px;
  margin-bottom: 15px;
}
.form-group {
  margin-bottom: 20px;
}
label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}
input, select {
  width: 100%;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 16px;
}
.card-details {
  display: flex;
  gap: 15px;
}
.card-details .form-group:first-child {
  flex: 2;
}
.card-details .form-group {
  flex: 1;
}
.order-summary {
  background-color: #f9f9f9;
  padding: 15px;
  border-radius: 6px;
  margin-bottom: 25px;
}
.order-item {
  margin-bottom: 10px;
}
.item-details {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #eee;
}
.item-name {
  font-weight: bold;
}
.total {
  display: flex;
  justify-content: space-between;
  padding-top: 15px;
  font-weight: bold;
  font-size: 1.1em;
}
.location-section {
  margin-top: 25px;
  padding-top: 15px;
  border-top: 1px solid #eee;
}
.error-message {
  color: #e74c3c;
  font-size: 14px;
  margin-top: 5px;
}
.coordinates-display {
  margin-top: 10px;
  color: #7f8c8d;
}
.btn-submit {
  background-color: #3498db;
  color: white;
  border: none;
  padding: 12px 20px;
  width: 100%;
  font-size: 16px;
  border-radius: 4px;
  cursor: pointer;
  margin-top: 20px;
  transition: background-color 0.3s;
}
.btn-submit:hover {
  background-color: #2980b9;
}
.secure-info {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #7f8c8d;
}
</style>
