<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useItemStore} from '@/stores/itemStore.ts'
import InputComponent from '@/components/input/InputComponent.vue'
import { Lock } from 'lucide-vue-next';

const route = useRoute();
const router = useRouter();
const itemStore = useItemStore()

const itemId = route.params.itemId as string
const item = itemStore.getItemById(parseFloat(itemId))

// Form field values
const streetAddress = ref('')
const postalCode = ref('')
const city = ref('')
const country = ref('')
const locationError = ref('')
const cardName = ref('')
const cardNumber = ref('')
const expiryDate = ref('')
const cvv = ref('')

// Add validation states
const cardNameValid = ref(true)
const cardNumberValid = ref(true)
const expiryDateValid = ref(true)
const cvvValid = ref(true)
const streetAddressValid = ref(true)
const postalCodeValid = ref(true)
const cityValid = ref(true)
const countryValid = ref(true)

// Define validation rules that match your InputComponent component's expected format
const cardNameRules = {
  required: {
    message: 'Name on card is required',
    validator: (v: string) => v.trim().length > 0
  }
}

const cardNumberRules = {
  required: {
    message: 'Card number is required',
    validator: (v: string) => v.trim().length > 0
  },
  format: {
    message: 'Card number must have 16 digits',
    validator: (v: string) => v.replace(/\s/g, '').length === 16 && /^\d+$/.test(v.replace(/\s/g, ''))
  }
}

const expiryDateRules = {
  required: {
    message: 'Expiry date is required',
    validator: (v: string) => v.trim().length > 0
  },
  format: {
    message: 'Must be in MM/YY format',
    validator: (v: string) => /^\d{2}\/\d{2}$/.test(v)
  },
  future: {
    message: 'Expiration date cannot be in the past',
    validator: (v: string) => !(/^\d{2}\/\d{2}$/.test(v)) || isExpiryDateInFuture(v)
  }
}

// Replace the existing isExpiryDateValid function with this simpler version
const isExpiryDateInFuture = (value: string): boolean => {
  // Skip validation if format is incorrect (other validators will catch this)
  if (!/^\d{2}\/\d{2}$/.test(value)) {
    return true; // Let the format validator handle this error
  }

  try {
    const [month, year] = value.split('/');
    const expMonth = parseInt(month, 10);
    const expYear = parseInt(year, 10) + 2000; // Convert to 4-digit year

    // Create date objects for comparison
    const expDate = new Date(expYear, expMonth - 1); // Month is 0-indexed in JS
    const currentDate = new Date();

    // Set current date to the beginning of the month for accurate comparison
    currentDate.setDate(1);

    // Compare dates
    return expDate >= currentDate;
  } catch (e) {
    // If any parsing errors occur, let other validators handle it
    return true;
  }
}

const cvvRules = {
  required: {
    message: 'CVV is required',
    validator: (v: string) => v.trim().length > 0
  },
  format: {
    message: 'CVV must be 3 digits',
    validator: (v: string) => v.length === 3 && /^\d+$/.test(v)
  }
}

const streetAddressRules = {
  required: {
    message: 'Street address is required',
    validator: (v: string) => v.trim().length > 0
  }
}

const postalCodeRules = {
  format: {
    message: 'Postal code must be 4 digits',
    validator: (v: string) => v.length === 0 || (v.length === 4 && /^\d+$/.test(v))
  }
}

const cityRules = {
  required: {
    message: 'City is required',
    validator: (v: string) => v.trim().length > 0
  }
}

const countryRules = {
  format: {
    message: 'Enter a valid country name',
    validator: (v: string) => v.length === 0 || v.length >= 2
  }
}

const itemLat = computed(() => item?.location.latitude)
const itemLong = computed(() => item?.location.longitude)

// Check if form is valid before submission
const isFormValid = computed(() =>
  cardNameValid.value &&
  cardNumberValid.value &&
  expiryDateValid.value &&
  cvvValid.value &&
  streetAddressValid.value &&
  cityValid.value &&
  (postalCode.value === '' || postalCodeValid.value) &&
  (country.value === '' || countryValid.value)
)

const handleSubmit = (event: Event) => {
  event.preventDefault()

  if (!isFormValid.value) {
    return
  }

  console.log("buying item with id: ", itemId)
  itemStore.buyItem(parseInt(itemId))
  router.push('/user-profile')
}

// FIXED: Changed to accept Event | string
const formatCardNumber = (event: Event | string) => {
  if (cardNumber.value) {
    // Remove all non-digit characters
    let value = cardNumber.value.replace(/\D/g, '')
    // Limit to 16 digits
    value = value.substring(0, 16)
    // Format with spaces every 4 digits
    const formatted = []
    for (let i = 0; i < value.length; i += 4) {
      formatted.push(value.substring(i, i + 4))
    }
    cardNumber.value = formatted.join(' ')
  }
}

// FIXED: Changed to accept Event | string
const formatExpiryDate = (event: Event | string) => {
  if (expiryDate.value) {
    // Remove all non-digit characters
    let value = expiryDate.value.replace(/\D/g, '')
    // Limit to 4 digits
    value = value.substring(0, 4)
    // Format as MM/YY
    if (value.length > 2) {
      expiryDate.value = value.substring(0, 2) + '/' + value.substring(2)
    } else {
      expiryDate.value = value
    }
  }
}

// FIXED: Changed to accept Event | string
const handleCardNumberInput = (event: Event | string) => {
  formatCardNumber(event)
}

// FIXED: Changed to accept Event | string
const handleExpiryDateInput = (event: Event | string) => {
  formatExpiryDate(event)
}

// New function to handle CVV input to allow only numbers
const handleCvvInput = (event: Event | string) => {
  if (typeof event === 'string') {
    return
  }

  if (cvv.value) {
    // Remove any non-digit characters
    cvv.value = cvv.value.replace(/\D/g, '')
    // Limit to 3 digits
    cvv.value = cvv.value.substring(0, 3)
  }
}

// New function to prevent non-numeric key presses
const onlyNumberInput = (event: KeyboardEvent) => {
  // Allow: backspace, delete, tab, escape, enter
  if ([46, 8, 9, 27, 13].indexOf(event.keyCode) !== -1 ||
    (event.keyCode === 65 && event.ctrlKey) ||
    (event.keyCode === 67 && event.ctrlKey) ||
    (event.keyCode === 86 && event.ctrlKey) ||
    (event.keyCode === 88 && event.ctrlKey) ||
    // Allow: home, end, left, right, down, up
    (event.keyCode >= 35 && event.keyCode <= 40)) {
    return
  }
  // Ensure that it is a number and stop the keypress if not
  if ((event.shiftKey || (event.keyCode < 48 || event.keyCode > 57)) &&
    (event.keyCode < 96 || event.keyCode > 105)) {
    event.preventDefault()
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
    <form id="payment-form" @submit.prevent="handleSubmit">
      <!-- Card Information -->
      <div class="form-group">
        <label for="card-name">Name on Card</label>
        <InputComponent
          field-id="card-name"
          v-model="cardName"
          placeholder="John Smith"
          :is-password="false"
          :is-valid="cardNameValid"
          :validation-rules="cardNameRules"
          @update:is-valid="cardNameValid = $event"
        />
      </div>

      <div class="form-group">
        <label for="card-number">Card Number</label>
        <InputComponent
          field-id="card-number"
          v-model="cardNumber"
          placeholder="1234 5678 9012 3456"
          :is-password="false"
          :is-valid="cardNumberValid"
          :validation-rules="cardNumberRules"
          @update:is-valid="cardNumberValid = $event"
          @update:modelValue="handleCardNumberInput($event)"
        />
      </div>

      <div class="card-details">
        <div class="form-group">
          <label for="expiry-date">Expiration Date</label>
          <InputComponent
            field-id="expiry-date"
            v-model="expiryDate"
            placeholder="MM/YY"
            :is-password="false"
            :is-valid="expiryDateValid"
            :validation-rules="expiryDateRules"
            @update:is-valid="expiryDateValid = $event"
            @update:modelValue="handleExpiryDateInput($event)"
          />
        </div>
        <div class="form-group">
          <label for="cvv">CVV</label>
          <InputComponent
            field-id="cvv"
            v-model="cvv"
            placeholder="123"
            :is-password="false"
            :is-valid="cvvValid"
            :validation-rules="cvvRules"
            @update:is-valid="cvvValid = $event"
            @update:modelValue="handleCvvInput($event)"
            @keydown="onlyNumberInput"
            inputmode="numeric"
          />
        </div>
      </div>

      <!-- Location Section -->
      <div class="location-section">
        <h3>Location</h3>
        <div class="form-group">
          <label for="street-address">Street Address*</label>
          <InputComponent
            field-id="street-address"
            v-model="streetAddress"
            placeholder="Storgata 1"
            :is-password="false"
            :is-valid="streetAddressValid"
            :validation-rules="streetAddressRules"
            @update:is-valid="streetAddressValid = $event"
          />
        </div>
        <div class="form-group">
          <label for="postal-code">Postal Code</label>
          <InputComponent
            field-id="postal-code"
            v-model="postalCode"
            placeholder="0157"
            :is-password="false"
            :is-valid="postalCodeValid"
            :validation-rules="postalCodeRules"
            @update:is-valid="postalCodeValid = $event"
          />
        </div>
        <div class="form-group">
          <label for="city">City*</label>
          <InputComponent
            field-id="city"
            v-model="city"
            placeholder="Oslo"
            :is-password="false"
            :is-valid="cityValid"
            :validation-rules="cityRules"
            @update:is-valid="cityValid = $event"
          />
        </div>
        <div class="form-group">
          <label for="country">Country</label>
          <InputComponent
            field-id="country"
            v-model="country"
            placeholder="Norway"
            :is-password="false"
            :is-valid="countryValid"
            :validation-rules="countryRules"
            @update:is-valid="countryValid = $event"
          />
        </div>
        <div v-if="locationError" class="error-message">
          {{ locationError }}
        </div>
        <div v-if="itemLat && itemLong" class="coordinates-display">
          <small>Coordinates: {{ itemLat }}, {{ itemLong }}</small>
        </div>
      </div>

      <button type="submit" class="btn-submit" :disabled="!isFormValid">Complete Payment</button>
      <div class="secure-info">
        <Lock/> Your payment information is secure and encrypted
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
  margin: 20px auto;
  background-color: white;
  padding: 30px;
  border-radius: 30px;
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
  margin-bottom: 30px;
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
  background-color: #7fc3f1;
  color: black;
}

.btn-submit:disabled {
  background-color: #a0c4de;
  cursor: not-allowed;
}
.secure-info {
  text-align: center;
  margin-top: 20px;
  font-size: 14px;
  color: #7f8c8d;
}

:deep(.input) {
  margin-bottom: 5px; /* Reduce the bottom margin to prevent large gaps */
}
:deep(.error-message) {
  margin-top: 5px;
}
:deep(input)::placeholder {
  color: #aaa;
}

</style>
