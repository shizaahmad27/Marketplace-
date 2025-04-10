<script setup lang="ts">
/**
 * PaymentView.vue
 * Implements a payment form with credit card and shipping information.
 * It includes real-time validation, input formatting, and cursor position management
 * for payment fields like credit card number and expiration date.
 */
import { computed, ref, onMounted, nextTick } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useItemStore} from '@/stores/itemStore.ts'
import InputComponent from '@/components/input/InputComponent.vue'
import { Lock } from 'lucide-vue-next';
import { useI18n } from "vue-i18n";

const { t } = useI18n()
const route = useRoute();
const router = useRouter();
const itemStore = useItemStore()

// Get the item being purchased from the route params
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

// Validation state tracking
const cardNameValid = ref(true)
const cardNumberValid = ref(true)
const expiryDateValid = ref(true)
const cvvValid = ref(true)
const streetAddressValid = ref(true)
const postalCodeValid = ref(true)
const cityValid = ref(true)
const countryValid = ref(true)

// References to input elements for direct manipulation
const cardNumberInput = ref<HTMLInputElement | null>(null)
const expiryDateInput = ref<HTMLInputElement | null>(null)
const cvvInput = ref<HTMLInputElement | null>(null)
const postalCodeInput = ref<HTMLInputElement | null>(null)

// Validation rules for card holder name
const cardNameRules = {
  required: {
    message: t('payment.nameRequired'),
    validator: (v: string) => v.trim().length > 0
  }
}

// Validation rules for card number (must be 16 digits)
const cardNumberRules = {
  required: {
    message: t('payment.cardNumberRequired'),
    validator: (v: string) => v.trim().length > 0
  },
  format: {
    message: t('payment.cardNumberFormat'),
    validator: (v: string) => {
      const digitsOnly = v.replace(/\D/g, '');
      return digitsOnly.length === 16 && /^\d+$/.test(digitsOnly);
    }
  }
}

// Validation rules for expiration date (MM/YY format and must be in the future)
const expiryDateRules = {
  required: {
    message: t('payment.expirationDateRequired'),
    validator: (v: string) => v.trim().length > 0
  },
  format: {
    message: t('payment.expirationDateFormat'),
    validator: (v: string) => /^\d{2}\/\d{2}$/.test(v)
  },
  validMonth: {
    message: t('payment.expirationDateMonth'),
    validator: (v: string) => {
      if (!/^\d{2}\/\d{2}$/.test(v)) return true; // Let format validator handle this
      const month = parseInt(v.split('/')[0], 10);
      return month >= 1 && month <= 12;
    }
  },
  future: {
    message: t('payment.expirationDateInvalid'),
    validator: (v: string) => isExpiryDateInFuture(v)
  }
}

// Checks if expiration date is in the future
const isExpiryDateInFuture = (value: string): boolean => {
  // Skip validation if format is incorrect
  if (!/^\d{2}\/\d{2}$/.test(value)) {
    return true;
  }

  try {
    const [month, year] = value.split('/');
    const expMonth = parseInt(month, 10);
    const expYear = parseInt(year, 10) + 2000; // Convert to 4-digit year

    // Create date objects for comparison
    const expDate = new Date(expYear, expMonth - 1, 1);
    const currentDate = new Date();

    // Set both dates to the first of the month for accurate comparison
    currentDate.setDate(1);
    currentDate.setHours(0, 0, 0, 0);

    // Compare dates
    return expDate >= currentDate;
  } catch (e) {
    // If any parsing errors occur, let other validators handle it
    return true;
  }
}

// Validation rules for CVV (3 digits)
const cvvRules = {
  required: {
    message: t('payment.cvvRequired'),
    validator: (v: string) => v.trim().length > 0
  },
  format: {
    message: t('payment.cvvFormat'),
    validator: (v: string) => /^\d{3}$/.test(v)
  }
}

// Validation rules for address fields
const streetAddressRules = {
  required: {
    message: t('payment.streetAddressRequired'),
    validator: (v: string) => v.trim().length > 0
  }
}

// Norwegian postal code is 4 digits
const postalCodeRules = {
  format: {
    message: t('payment.postalCodeFormat'),
    validator: (v: string) => v.length === 0 || /^\d{4}$/.test(v)
  }
}

const cityRules = {
  required: {
    message: t('payment.cityRequired'),
    validator: (v: string) => v.trim().length > 0
  }
}

const countryRules = {
  format: {
    message: t('payment.countryRequired'),
    validator: (v: string) => v.length === 0 || v.length >= 2
  }
}

// Get item location coordinates for display
const itemLat = computed(() => item?.location.latitude)
const itemLong = computed(() => item?.location.longitude)

// Determines if the entire form is valid for submission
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

// Processes form submission
const handleSubmit = (event: Event) => {
  event.preventDefault()

  if (!isFormValid.value) {
    return
  }

  console.log("buying item with id: ", itemId)
  itemStore.buyItem(parseInt(itemId))
  router.push('/user-profile')
}

// Formats card number with spaces after every 4 digits while preserving cursor position
const handleCardNumberInput = (event: Event) => {
  const input = event.target as HTMLInputElement
  const cursorPosition = input.selectionStart || 0

  // Get only digits from the input
  let value = input.value.replace(/\D/g, '')

  // Strictly limit to 16 digits
  value = value.substring(0, 16)

  // Calculate how many digits were in the original value before cursor
  const originalValueBeforeCursor = input.value.substring(0, cursorPosition)
  const digitsBeforeCursor = originalValueBeforeCursor.replace(/\D/g, '').length

  // Format with spaces every 4 digits
  const formatted = []
  for (let i = 0; i < value.length; i += 4) {
    formatted.push(value.substring(i, i + 4))
  }
  const formattedValue = formatted.join(' ')

  cardNumber.value = formattedValue

  // After Vue updates the DOM, reposition the cursor
  nextTick(() => {
    // Calculate new cursor position based on formatting
    let newPosition = 0
    let digitsEncountered = 0

    for (let i = 0; i < formattedValue.length; i++) {
      if (/\d/.test(formattedValue[i])) {
        digitsEncountered++
        if (digitsEncountered > digitsBeforeCursor) {
          break
        }
      }
      newPosition = i + 1
    }

    // Set cursor position
    input.setSelectionRange(newPosition, newPosition)
  })
}

// Formats expiry date in MM/YY format while preserving cursor position and validating month
const handleExpiryDateInput = (event: Event) => {
  const input = event.target as HTMLInputElement
  const cursorPosition = input.selectionStart || 0

  // Get only digits from the input
  let value = input.value.replace(/\D/g, '')

  // Strictly limit to 4 digits
  value = value.substring(0, 4)

  // Apply MM validation (01-12)
  if (value.length >= 1) {
    // If first digit > 1, prepend a 0
    if (value[0] > '1') {
      value = '0' + value[0] + value.substring(1)
    }
  }

  if (value.length >= 2) {
    // If first two digits form a number > 12 or === 00, adjust
    const month = parseInt(value.substring(0, 2), 10)
    if (month > 12) {
      value = '12' + value.substring(2)
    } else if (month === 0) {
      value = '01' + value.substring(2)
    }
  }

  // Format as MM/YY
  let formattedValue = value
  if (value.length > 2) {
    formattedValue = value.substring(0, 2) + '/' + value.substring(2)
  }

  // Calculate how many digits were in the original value before cursor
  const originalValueBeforeCursor = input.value.substring(0, cursorPosition)
  const digitsBeforeCursor = originalValueBeforeCursor.replace(/\D/g, '').length

  // Update the value
  expiryDate.value = formattedValue

  // After Vue updates the DOM, reposition the cursor
  nextTick(() => {
    // Calculate new cursor position based on formatting
    let newPosition = 0
    let digitsEncountered = 0

    for (let i = 0; i < formattedValue.length; i++) {
      if (/\d/.test(formattedValue[i])) {
        digitsEncountered++
        if (digitsEncountered > digitsBeforeCursor) {
          break
        }
      }
      newPosition = i + 1
    }

    // Set cursor position
    input.setSelectionRange(newPosition, newPosition)
  })
}

// Limits CVV to 3 digits
const handleCvvInput = (event: Event) => {
  const input = event.target as HTMLInputElement

  let value = input.value.replace(/\D/g, '')
  value = value.substring(0, 3)
  cvv.value = value
}

// Limits postal code to 4 digits (Norwegian format)
const handlePostalCodeInput = (event: Event) => {
  const input = event.target as HTMLInputElement

  let value = input.value.replace(/\D/g, '')
  value = value.substring(0, 4)
  postalCode.value = value
}

// Prevents non-numeric key presses for numeric-only fields
const onlyNumberInput = (event: KeyboardEvent) => {
  // Allow: backspace, delete, tab, escape, enter, arrow keys, home, end
  if ([46, 8, 9, 27, 13, 37, 38, 39, 40, 35, 36].indexOf(event.keyCode) !== -1 ||
    // Allow: Ctrl+A, Ctrl+C, Ctrl+V, Ctrl+X
    (event.keyCode === 65 && event.ctrlKey) ||
    (event.keyCode === 67 && event.ctrlKey) ||
    (event.keyCode === 86 && event.ctrlKey) ||
    (event.keyCode === 88 && event.ctrlKey)) {
    return
  }
  // Ensure that it is a number and stop the keypress if not
  if ((event.shiftKey || (event.keyCode < 48 || event.keyCode > 57)) &&
    (event.keyCode < 96 || event.keyCode > 105)) {
    event.preventDefault()
  }
}

// Set up global paste event handler and other initializations
onMounted(() => {
  // Set up global paste event handler to enforce limits immediately after paste
  document.addEventListener('paste', () => {
    // Get the active element to check if it's one of our inputs
    const activeElement = document.activeElement as HTMLInputElement

    // Handle paste events on targeted inputs
    if (activeElement && activeElement.id) {
      const targetId = activeElement.id
      if (['card-number', 'expiry-date', 'cvv', 'postal-code'].includes(targetId)) {
        // Let the paste happen, then immediately apply validation
        setTimeout(() => {
          // Create a proper input event
          const inputEvent = new Event('input', { bubbles: true });

          // Dispatch the event on the element
          activeElement.dispatchEvent(inputEvent);
        }, 0)
      }
    }
  })
})
</script>

<template>
  <div class="container">
    <h1>{{ t('payment.paymentInformation') }}</h1>
    <div class="order-summary">
      <h2>{{ t('payment.orderSummary') }}</h2>
      <div class="order-item">
        <div class="item-details">
          <span class="item-name">{{ item?.name }}</span>
          <span class="item-price">{{ item?.price }}</span>
        </div>
        <div class="total">
          <span>{{ t('payment.total') }}</span>
          <span>{{ item?.price }}</span>
        </div>
      </div>
    </div>
    <form id="payment-form" @submit.prevent="handleSubmit">
      <!-- Card Information -->
      <div class="form-group">
        <label for="card-name">{{ t('payment.nameOnCard') }}</label>
        <InputComponent
          field-id="card-name"
          v-model="cardName"
          :placeholder="t('payment.nameOnCardPlaceholder')"
          :is-password="false"
          :is-valid="cardNameValid"
          :validation-rules="cardNameRules"
          @update:is-valid="cardNameValid = $event"
        />
      </div>

      <div class="form-group">
        <label for="card-number">{{ t('payment.cardNumber') }}</label>
        <InputComponent
          field-id="card-number"
          v-model="cardNumber"
          :placeholder="t('payment.cardNumberPlaceholder')"
          :is-password="false"
          :is-valid="cardNumberValid"
          :validation-rules="cardNumberRules"
          @update:is-valid="cardNumberValid = $event"
          @input="handleCardNumberInput"
          @keydown="onlyNumberInput"
          ref="cardNumberInput"
          inputmode="numeric"
        />
      </div>

      <div class="card-details">
        <div class="form-group">
          <label for="expiry-date">{{ t('payment.expirationDate') }}</label>
          <InputComponent
            field-id="expiry-date"
            v-model="expiryDate"
            :placeholder="t('payment.expirationDatePlaceholder')"
            :is-password="false"
            :is-valid="expiryDateValid"
            :validation-rules="expiryDateRules"
            @update:is-valid="expiryDateValid = $event"
            @input="handleExpiryDateInput"
            @keydown="onlyNumberInput"
            ref="expiryDateInput"
            inputmode="numeric"
          />
        </div>
        <div class="form-group">
          <label for="cvv">{{ t('payment.cvv') }}</label>
          <InputComponent
            field-id="cvv"
            v-model="cvv"
            :placeholder="t('payment.cvvPlaceholder')"
            :is-password="false"
            :is-valid="cvvValid"
            :validation-rules="cvvRules"
            @update:is-valid="cvvValid = $event"
            @input="handleCvvInput"
            @keydown="onlyNumberInput"
            ref="cvvInput"
            inputmode="numeric"
          />
        </div>
      </div>

      <!-- Location Section -->
      <div class="location-section">
        <h3>{{ t('payment.location') }}</h3>
        <div class="form-group">
          <label for="street-address">{{ t('payment.streetAddress') }}</label>
          <InputComponent
            field-id="street-address"
            v-model="streetAddress"
            :placeholder="t('payment.streetAddressPlaceholder')"
            :is-password="false"
            :is-valid="streetAddressValid"
            :validation-rules="streetAddressRules"
            @update:is-valid="streetAddressValid = $event"
          />
        </div>
        <div class="form-group">
          <label for="postal-code">{{ t('payment.postalCode') }}</label>
          <InputComponent
            field-id="postal-code"
            v-model="postalCode"
            :placeholder="t('payment.postalCodePlaceholder')"
            :is-password="false"
            :is-valid="postalCodeValid"
            :validation-rules="postalCodeRules"
            @update:is-valid="postalCodeValid = $event"
            @input="handlePostalCodeInput"
            @keydown="onlyNumberInput"
            ref="postalCodeInput"
            inputmode="numeric"
          />
        </div>
        <div class="form-group">
          <label for="city">{{ t('payment.city') }}</label>
          <InputComponent
            field-id="city"
            v-model="city"
            :placeholder="t('payment.cityPlaceholder')"
            :is-password="false"
            :is-valid="cityValid"
            :validation-rules="cityRules"
            @update:is-valid="cityValid = $event"
          />
        </div>
        <div class="form-group">
          <label for="country">{{ t('payment.country') }}</label>
          <InputComponent
            field-id="country"
            v-model="country"
            :placeholder="t('payment.countryPlaceholder')"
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
          <small>{{ t('newPost.coordinates') }}: {{ itemLat }}, {{ itemLong }}</small>
        </div>
      </div>

      <button type="submit" data-cy="pay-button" class="btn-submit" :disabled="!isFormValid">{{ t('payment.completePayment') }}</button>
      <div class="secure-info">
        <Lock/>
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
  width: 60% !important;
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
  margin-bottom: 5px;
}
:deep(.error-message) {
  margin-top: 5px;
}
:deep(input)::placeholder {
  color: #aaa;
}
</style>
