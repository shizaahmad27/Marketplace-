<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useCategoryStore } from '@/stores/categoryStore';
import { useItemStore } from '@/stores/itemStore';
import { useUserStore } from '@/stores/userStore';
import type { Category, User } from "@/types/types";

const categoryStore = useCategoryStore();
const itemStore = useItemStore();
const userStore = useUserStore();

// Category fields
const categoryName = ref('');
const categoryDescription = ref('');

const selectedCategory = ref<number | null>(null);
const selectedItem = ref<number | null>(null);
const selectedUser = ref<number | null>(null);

// Error message handling
const categoryError = ref('');
const userError = ref('');

// Computed properties
const categories = computed(() => categoryStore.categories);
const items = computed(() => itemStore.items);
const currentUser = computed(() => userStore.user);

// Add a new ref for users list
const users = ref<User[]>([]);

onMounted(async () => {
  if (!currentUser.value) {
    await userStore.fetchUserData();
  }

  // Load categories if not already loaded
  if (categories.value.length === 0) {
    await categoryStore.fetchCategories();
  }

  // Load items if not already loaded
  if (items.value.length === 0) {
    await itemStore.fetchItems();
  }

  // Fetch users for admin
  try {
    // You'll need to implement this method in your userStore
    // This is assuming you'll create a fetchAllUsers method
    const fetchedUsers = await userStore.fetchAllUsers();
    users.value = fetchedUsers;
  } catch (error) {
    console.error("Error fetching users:", error);
    userError.value = "Failed to load users";
  }
})

const postCategory = async () => {
  if (
    !categoryName.value ||
    !categoryDescription.value
  ){
    alert('Please fill out all required fields!')
    return
  }

  const newCategory: Omit<Category, "id"> = {
    name: categoryName.value,
    description: categoryDescription.value,
  }

  // Create the category using the categoryStore
  const categoryId = await categoryStore.addCategory(newCategory)
  console.log("Created category:", categoryId)

  alert('Category posted successfully!')

  // Reset form fields
  categoryName.value = ''
  categoryDescription.value = ''
}

const deleteCategory = async () => {
  // Validate that a category is selected
  if (!selectedCategory.value) {
    categoryError.value = 'Please select a category to delete';
    return;
  }

  // Find the category from the list to display its name in the confirmation
  const categoryToDelete = categories.value.find(cat => cat.id === selectedCategory.value);
  if (!categoryToDelete) {
    categoryError.value = 'Category not found';
    return;
  }

  // Ask for confirmation before deleting
  if (!confirm(`Are you sure you want to delete the category "${categoryToDelete.name}"?`)) {
    // User canceled the deletion
    return;
  }

  try {
    // Delete the category using the store method
    await categoryStore.deleteCategory(selectedCategory.value);

    // Reset selected category
    selectedCategory.value = null;

    // Show success message
    alert('Category deleted successfully!');

    // Clear any previous error messages
    categoryError.value = '';
  } catch (error) {
    console.error("Error deleting category:", error);
    categoryError.value = error instanceof Error ? error.message : 'Failed to delete category';
  }
}

const deleteItem = async () => {
  // Validate that an item is selected
  if (!selectedItem.value) {
    alert('Please select an item to delete');
    return;
  }

  // Ask for confirmation before deleting
  if (!confirm(`Are you sure you want to delete this item?`)) {
    // User canceled the deletion
    return;
  }

  try {
    // Delete the item using the store method
    await itemStore.deleteItem(selectedItem.value);

    // Reset selected item
    selectedItem.value = null;

    // Show success message
    alert('Item deleted successfully!');
  } catch (error) {
    console.error("Error deleting item:", error);
    alert('Failed to delete item');
  }
};

// Implement user management methods
const banUser = async () => {
  if (!selectedUser.value) {
    userError.value = 'Please select a user to delete';
    return;
  }

  const userToDelete = users.value.find(u => u.id === selectedUser.value);
  if (!userToDelete) {
    userError.value = 'User not found';
    return;
  }

  if (!confirm(`Are you sure you want to delete ${userToDelete.username} ? This action cannot be undone.`)) {
    return;
  }

  try {
    // Call the method to delete the user
    await userStore.deleteUser(selectedUser.value);
    console.log("User deleted:", selectedUser.value);

    // Refresh the users list
    const updatedUsers = await userStore.fetchAllUsers();
    users.value = updatedUsers;

    selectedUser.value = null;
    alert('User deleted successfully!');
    userError.value = '';
  } catch (error) {
    console.error("Error deleting user:", error);
    userError.value = error instanceof Error ? error.message : 'Failed to delete user';
  }
};

const makeUserAdmin = async () => {
  if (!selectedUser.value) {
    userError.value = 'Please select a user to make admin';
    return;
  }

  const userToPromote = users.value.find(u => u.id === selectedUser.value);
  if (!userToPromote) {
    userError.value = 'User not found';
    return;
  }

  if (!confirm(`Are you sure you want to make ${userToPromote.email} an admin?`)) {
    return;
  }

  try {
    // Call a method to promote the user - you need to implement this in userStore
    await userStore.makeUserAdmin(selectedUser.value);

    // Refresh the users list
    const updatedUsers = await userStore.fetchAllUsers();
    users.value = updatedUsers;

    selectedUser.value = null;
    alert('User promoted to admin successfully!');
    userError.value = '';
  } catch (error) {
    console.error("Error promoting user:", error);
    userError.value = error instanceof Error ? error.message : 'Failed to make user admin';
  }
};
</script>

<template>
  <div class="admin-container">
    <h1>Admin Dashboard</h1>

    <section>
      <h2>Categories</h2>
      <div class="form-container">
        <!-- Category Name Input -->
        <div class="input-container">
          <input id="category-name" v-model="categoryName" type="text" class="input-field" placeholder="Enter category name" />
        </div>
        <div class="input-container">
          <input id="category-description" v-model="categoryDescription" type="text" class="input-field" placeholder="Enter category description" />
        </div>

        <!-- Error Message -->
        <div v-if="categoryError" class="error-message">
          {{ categoryError }}
        </div>

        <!-- Button Section -->
        <div class="button-container">
          <button @click="postCategory" class="button post-button">
            Add new Category
          </button>
        </div>
        <!-- Category Select Dropdown -->
        <div class="select">
          <select id="category" v-model="selectedCategory" class="dropdown">
            <option value="" disabled selected>Select a category</option>
            <option v-for="category in categories.filter(c => c.id !== 11)" :key="category.id" :value="category.id">
              {{ category.name }}
            </option>
          </select>
          <button @click="deleteCategory" class="button delete-button">
            Delete Category
          </button>
        </div>
      </div>
    </section>

    <section>
      <h2>Items</h2>
      <div class="form-container">
        <!-- Item Select Dropdown -->
        <div class="select">
          <select id="item" v-model="selectedItem" class="dropdown">
            <option value="" disabled selected>Select an item</option>
            <option v-for="item in items" :key="item.id" :value="item.id">
              {{ item.name }}
            </option>
          </select>

          <button @click="deleteItem" class="button delete-button">
            Delete Item
          </button>
        </div>
      </div>
    </section>
    <section>
      <h2>Users</h2>
      <div class="form-container">
        <!-- User Select Dropdown -->
        <div class="select">
          <select id="user" v-model="selectedUser" class="dropdown">
            <option value="" disabled selected>Select a user</option>
            <option v-for="userItem in users" :key="userItem.id" :value="userItem.id">
              {{ userItem.email}}
            </option>
          </select>

          <!-- Error Message for User Actions -->
          <div v-if="userError" class="error-message">
            {{ userError }}
          </div>

          <div class="button-row">
            <button @click="banUser" class="button delete-button">
              Delete User
            </button>
            <button @click="makeUserAdmin" class="button make-admin-button">
              Make Admin
            </button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: Arial, sans-serif;
}

body {
  background-color: #f4f7fc;
  padding: 20px;
}

.admin-container {
  max-width: 1200px;
  margin: 0 auto;
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
}

/* Heading Styles */
h1 {
  text-align: center;
  color: #333;
  font-size: 32px;
  margin-bottom: 40px;
}

h2 {
  color: #4a4a4a;
  font-size: 24px;
  border-bottom: 2px solid #f0f0f0;
  padding-bottom: 8px;
}

section {
  margin-bottom: 40px;
}

.form-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.select, .input-container, .button-container {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.dropdown {
  padding: 12px;
  font-size: 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  outline: none;
  background-color: #f9f9f9;
}

.input-field {
  padding: 12px;
  font-size: 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  outline: none;
  background-color: #f9f9f9;
}

.input-field::placeholder {
  color: #888;
}

.button {
  margin-top: 5px;
  padding: 12px 20px;
  background-color: #3498db;
  color: #fff;
  border: none;
  border-radius: 4px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
}

.button:hover {
  background-color: #2980b9;
}

.error-message {
  color: #d9534f;
  font-size: 14px;
  padding: 5px;
  background-color: #f2dede;
  border: 1px solid #d9534f;
  border-radius: 4px;
  margin-top: 10px;
}

.button-row {
  display: flex;
  gap: 10px;
  width: 100%;
}

.button-row .button {
  flex: 1; /* This makes both buttons take up equal space */
}

/* Red Delete Button */
.delete-button {
  background-color: #e74c3c;
}

.delete-button:hover {
  background-color: #c0392b;
}

/* Blue Admin Button */
.make-admin-button {
  background-color: #3498db;
}

.make-admin-button:hover {
  background-color: #2980b9;
}
</style>
