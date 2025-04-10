<script setup lang="ts">
/**
 * AdminView.vue
 * This component is an admin panel that manages categories, items, and users.
 * It provides functionality to create categories, delete categories/items,
 * and manage user permissions (ban users or promote them to admin).
 */
import { computed, onMounted, ref } from 'vue'
import { useCategoryStore } from '@/stores/categoryStore'
import { useItemStore } from '@/stores/itemStore'
import { useUserStore } from '@/stores/userStore'
import type { Category, User } from '@/types/types'
import { useI18n } from 'vue-i18n'
import IconPicker from '@/components/icons/IconPicker.vue'

const categoryStore = useCategoryStore()
const itemStore = useItemStore()
const userStore = useUserStore()
const { t } = useI18n()

const categoryName = ref('')
const categoryDescription = ref('')
const categoryIcon = ref('')

const selectedCategory = ref<number | null>(null)
const selectedItem = ref<number | null>(null)
const selectedUser = ref<number | null>(null)

const categoryError = ref('')
const userError = ref('')

const categories = computed(() => categoryStore.categories)
const items = computed(() => itemStore.items)
const currentUser = computed(() => userStore.user)

// Get details of the currently selected category
const selectedCategoryDetails = computed(() => {
  if (!selectedCategory.value) return null
  return categories.value.find((cat: Category) => cat.id === selectedCategory.value)
})

// Store for users list
const users = ref<User[]>([])

// Initialize data on component mount
onMounted(async () => {
  if (!currentUser.value) {
    await userStore.fetchUserData()
  }

  // Load categories if not already loaded
  if (categories.value.length === 0) {
    await categoryStore.fetchCategories()
  }

  // Load items if not already loaded
  if (items.value.length === 0) {
    await itemStore.fetchItems(1,20)
  }

  // Fetch users for admin
  try {
    users.value = await userStore.fetchAllUsers()
  } catch (error) {
    console.error('Error fetching users:', error)
    userError.value = 'Failed to load users'
  }
})

// Callback for the IconPicker component when an icon is selected
const handleIconSelected = (icon: string) => {
  categoryIcon.value = icon
  console.log('Selected icon:', icon)
}

// Creates a new category with the provided form information
const postCategory = async () => {
  if (!categoryName.value || !categoryDescription.value || !categoryIcon.value) {
    alert('Please fill out all required fields!')
    return
  }

  const newCategory: Omit<Category, 'id'> = {
    name: categoryName.value,
    description: categoryDescription.value,
    iconName: categoryIcon.value,
  }

  // Create the category using the categoryStore
  const categoryId = await categoryStore.addCategory(newCategory)
  console.log('Created category:', categoryId)

  alert('Category posted successfully!')

  // Reset form fields
  categoryName.value = ''
  categoryDescription.value = ''
  categoryIcon.value = ''
}

// Removes a category after confirmation
const deleteCategory = async () => {
  // Validate that a category is selected
  if (!selectedCategory.value) {
    categoryError.value = 'Please select a category to delete'
    return
  }

  // Find the category from the list to display its name in the confirmation
  const categoryToDelete = categories.value.find((cat: Category) => cat.id === selectedCategory.value)
  if (!categoryToDelete) {
    categoryError.value = 'Category not found'
    return
  }

  // Ask for confirmation before deleting
  if (!confirm(`Are you sure you want to delete the category "${categoryToDelete.name}"?`)) {
    // User canceled the deletion
    return
  }

  try {
    // Delete the category using the store method
    await categoryStore.deleteCategory(selectedCategory.value)

    // Reset selected category
    selectedCategory.value = null

    // Show success message
    alert('Category deleted successfully!')

    // Clear any previous error messages
    categoryError.value = ''
  } catch (error) {
    console.error('Error deleting category:', error)
    categoryError.value = error instanceof Error ? error.message : 'Failed to delete category'
  }
}

// Removes an item after confirmation
const deleteItem = async () => {
  // Validate that an item is selected
  if (!selectedItem.value) {
    alert('Please select an item to delete')
    return
  }

  // Ask for confirmation before deleting
  if (!confirm(`Are you sure you want to delete this item?`)) {
    // User canceled the deletion
    return
  }

  try {
    // Delete the item using the store method
    await itemStore.deleteItem(selectedItem.value)

    // Reset selected item
    selectedItem.value = null

    // Show success message
    alert('Item deleted successfully!')
  } catch (error) {
    console.error('Error deleting item:', error)
    alert('Failed to delete item')
  }
}

// Permanently bans/deletes a user from the system
const banUser = async () => {
  if (!selectedUser.value) {
    userError.value = 'Please select a user to delete'
    return
  }

  const userToDelete = users.value.find((u: User) => u.id === selectedUser.value)
  if (!userToDelete) {
    userError.value = 'User not found'
    return
  }

  if (
    !confirm(
      `Are you sure you want to delete ${userToDelete.username} ? This action cannot be undone.`,
    )
  ) {
    return
  }

  try {
    // Call the method to delete the user
    await userStore.deleteUser(selectedUser.value)
    console.log('User deleted:', selectedUser.value)

    // Refresh the users list
    users.value = await userStore.fetchAllUsers()

    selectedUser.value = null
    alert('User deleted successfully!')
    userError.value = ''
  } catch (error) {
    console.error('Error deleting user:', error)
    userError.value = error instanceof Error ? error.message : 'Failed to delete user'
  }
}

// Promotes a regular user to admin status
const makeUserAdmin = async () => {
  if (!selectedUser.value) {
    userError.value = 'Please select a user to make admin'
    return
  }

  const userToPromote = users.value.find((u: User) => u.id === selectedUser.value)
  if (!userToPromote) {
    userError.value = 'User not found'
    return
  }

  if (!confirm(`Are you sure you want to make ${userToPromote.email} an admin?`)) {
    return
  }

  try {
    // Call method to promote the user
    await userStore.makeUserAdmin(selectedUser.value)

    // Refresh the users list
    users.value = await userStore.fetchAllUsers()

    selectedUser.value = null
    alert('User promoted to admin successfully!')
    userError.value = ''
  } catch (error) {
    console.error('Error promoting user:', error)
    userError.value = error instanceof Error ? error.message : 'Failed to make user admin'
  }
}
</script>

<template>
  <div class="admin-container">
    <h1>{{ t('admin.title') }}</h1>

    <section>
      <h2>{{ t('admin.categories') }}</h2>
      <div class="form-container">
        <!-- Category Name Input -->
        <div class="input-container">
          <input
            id="category-name"
            v-model="categoryName"
            type="text"
            class="input-field"
            :placeholder="t('admin.categoryName')"
          />
        </div>
        <div class="input-container">
          <input
            id="category-description"
            v-model="categoryDescription"
            type="text"
            class="input-field"
            :placeholder="t('admin.categoryDescription')"
          />
        </div>
        <!-- IconPicker and Icon Display Section -->
        <div class="icon-selection-container">
          <div class="icon-picker-wrapper">
            <IconPicker @selected="handleIconSelected" />
          </div>
          <div class="icon-display-box" v-if="categoryIcon">
            <span class="material-icons">{{ categoryIcon }}</span>
          </div>
        </div>

        <!-- Error Message -->
        <div v-if="categoryError" class="error-message">
          {{ categoryError }}
        </div>

        <!-- Button Section -->
        <div class="button-container">
          <button @click="postCategory" class="button post-button">
            {{ t('admin.newCategory') }}
          </button>
        </div>

        <!-- Category Select Dropdown with Icon Display -->
        <div class="category-select-container">
          <div class="select">
            <select id="category" v-model="selectedCategory" data-cy="category-select" class="dropdown">
              <option :value="null" disabled>{{ t('newPost.selectCategory') }}</option>
              <option
                v-for="category in categories.filter((c: Category) => c.id !== 39)"
                :key="category.id"
                :value="category.id"
              >
                {{ category.name }}
              </option>
            </select>
          </div>

          <!-- Display selected category with icon -->
          <div v-if="selectedCategoryDetails && selectedCategoryDetails.iconName" class="selected-category-display">
            <span class="material-icons">{{ selectedCategoryDetails.iconName }}</span>
            <span>{{ selectedCategoryDetails.name }}</span>
          </div>

          <button data-cy="category-delete" @click="deleteCategory" class="button delete-button">
            {{ t('admin.deleteCategory') }}
          </button>
        </div>
      </div>
    </section>

    <section>
      <h2>{{ t('admin.Items') }}</h2>
      <div class="form-container">
        <!-- Item Select Dropdown -->
        <div class="select">
          <select id="item" v-model="selectedItem" data-cy="item-select" class="dropdown">
            <option :value="null" disabled>{{ t('admin.selectItem') }}</option>
            <option v-for="item in items" :key="item.id" :value="item.id">
              {{ item.name }}
            </option>
          </select>

          <button data-cy="item-delete" @click="deleteItem" class="button delete-button">
            {{ t('admin.deleteItem') }}
          </button>
        </div>
      </div>
    </section>

    <section>
      <h2>{{ t('admin.users') }}</h2>
      <div class="form-container">
        <!-- User Select Dropdown -->
        <div class="select">
          <select id="user" v-model="selectedUser" data-cy="user-select" class="dropdown">
            <option :value="null" disabled>{{ t('admin.selectUser') }}</option>
            <option v-for="userItem in users" :key="userItem.id" :value="userItem.id">
              {{ userItem.email }}
            </option>
          </select>

          <!-- Error Message for User Actions -->
          <div v-if="userError" class="error-message">
            {{ userError }}
          </div>

          <div class="button-row">
            <button data-cy="user-delete" @click="banUser" class="button delete-button">
              {{ t('admin.deleteUser') }}
            </button>
            <button @click="makeUserAdmin" class="button make-admin-button">
              {{ t('admin.makeAdmin') }}
            </button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/icon?family=Material+Icons');

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
}

.admin-container {
  max-width: 800px;
  margin: 30px auto;
  background-color: #fff;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 6px 18px rgba(0, 0, 0, 0.08);
}

h1 {
  text-align: center;
  color: #2c3e50;
  font-size: 32px;
  margin-bottom: 40px;
  font-weight: 600;
  position: relative;
}

h1::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background-color: #3498db;
  border-radius: 2px;
}

h2 {
  color: #34495e;
  font-size: 22px;
  font-weight: 500;
  padding-bottom: 12px;
  margin-bottom: 20px;
  border-bottom: 2px solid #f1f1f1;
  display: flex;
  align-items: center;
}

section {
  background-color: #f9fafc;
  padding: 25px;
  margin-bottom: 30px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition:
    transform 0.2s ease,
    box-shadow 0.2s ease;
}

.form-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.select,
.input-container,
.button-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* New styles for icon selection */
.icon-selection-container {
  display: flex;
  align-items: center;
  gap: 20px;
}

.icon-picker-wrapper {
  flex: 1;
}

.icon-display-box {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 15px;
  background-color: #e8f4fe;
  border-radius: 8px;
  border: 1px solid #a0cdf5;
  min-width: 100px;
  height: 100px;
}

.icon-display-box .material-icons {
  font-size: 48px;
  color: #3498db;
}

/* Style for category selection with icon */
.category-select-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.selected-category-display {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 15px;
  background-color: #e8f4fe;
  border-radius: 6px;
  border: 1px solid #a0cdf5;
}

.selected-category-display .material-icons {
  font-size: 24px;
  color: #3498db;
}

.selected-category-display span:not(.material-icons) {
  font-weight: 500;
  color: #2c3e50;
}

.input-label {
  font-size: 14px;
  font-weight: 500;
  color: #4a5568;
  margin-bottom: -5px;
}

.dropdown {
  padding: 12px 15px;
  font-size: 15px;
  border: 1px solid #e1e5eb;
  border-radius: 6px;
  outline: none;
  background-color: #fff;
  transition: all 0.2s ease;
  color: #2d3748;
}

.dropdown:focus {
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.15);
}

.dropdown option[value=''] {
  color: #a0aec0;
}

.input-field {
  padding: 12px 15px;
  font-size: 15px;
  border: 1px solid #e1e5eb;
  border-radius: 6px;
  outline: none;
  background-color: #fff;
  transition: all 0.2s ease;
  color: #2d3748;
}

.input-field:focus {
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.15);
}

.input-field::placeholder {
  color: #a0aec0;
}

.button {
  margin-top: 8px;
  padding: 12px 20px;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.post-button {
  background-color: #3498db;
  color: white;
}

.post-button:hover {
  background-color: #2980b9;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.25);
}

.post-button:active {
  transform: translateY(0);
}

.error-message {
  color: #e53e3e;
  font-size: 14px;
  padding: 10px 12px;
  background-color: #fff5f5;
  border-left: 3px solid #e53e3e;
  border-radius: 4px;
  margin-top: 5px;
}

.button-row {
  display: flex;
  gap: 12px;
  width: 100%;
}

.button-row .button {
  flex: 1;
}

.delete-button {
  background-color: #fff;
  color: #e53e3e;
  border: 1px solid #e53e3e;
}

.delete-button:hover {
  background-color: #e53e3e;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(229, 62, 62, 0.25);
}

.delete-button:active {
  transform: translateY(0);
}

.make-admin-button {
  background-color: #fff;
  color: #3498db;
  border: 1px solid #3498db;
}

.make-admin-button:hover {
  background-color: #3498db;
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(52, 152, 219, 0.25);
}

.make-admin-button:active {
  transform: translateY(0);
}

@media (max-width: 768px) {
  .admin-container {
    max-width: 95%;
    padding: 20px;
  }

  .button-row {
    flex-direction: column;
  }

  .icon-selection-container {
    flex-direction: column;
    align-items: stretch;
  }

  .icon-display-box {
    height: auto;
    padding: 12px;
  }
}
</style>
