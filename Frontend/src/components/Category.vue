<template>
  <div class="category-container">

    <!-- Liste over eksisterende kategorier -->
    <ul>
      <li v-for="(category, index) in categories" :key="index">
        <!-- Kategorinavn som kan redigeres -->
        <input
        v-if="editingCategoryIndex === index"
        v-model="categories[index]"
        @blur="stopEditing"
        class="category-input"
        />
        <span v-else>{{ category }}</span>

        <!-- Rediger- og slett-knapper -->
        <button class="hidden" v-if="editingCategoryIndex !== index" @click="editCategory(index)">Rediger</button>
        <button class="hidden" @click="removeCategory(index)">Fjern</button>
      </li>
    </ul>

    <!-- Legg til kategori DENNE JEG VIL FJERNE-->
    <div class="add-category">
      <input v-model="newCategory" placeholder="Legg til ny kategori" />
      <button class="hidden" @click="addCategory">Legg til</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';

// Reaktivt array for å lagre kategoriene
const categories = ref<string[]>(['Mat', 'Teknologi', 'Sport']);

// Reaktivt felt for ny kategori
const newCategory = ref<string>('');

// Reaktivt felt for å holde styr på hvilken kategori som er under redigering
const editingCategoryIndex = ref<number | null>(null);

// Metode for å legge til en ny kategori
const addCategory = () => {
  if (newCategory.value.trim()) {
    categories.value.push(newCategory.value.trim());
    newCategory.value = ''; // Tøm input-feltet etterpå
  }
};

// Metode for å fjerne en kategori
const removeCategory = (index: number) => {
  categories.value.splice(index, 1);
};

// Metode for å starte redigering av en kategori
const editCategory = (index: number) => {
  editingCategoryIndex.value = index;
};

// Metode for å stoppe redigering
const stopEditing = () => {
  editingCategoryIndex.value = null;
};
</script>

<style scoped>

/*Gjemmer knappen, skal kun vises for admin-brukere*/

.hidden {
  display: none;
}

.add-category {
  display: none;
}

.category-container {
  padding: 20px;
}

.category-container h2 {
  margin-bottom: 20px;
}

ul {
  list-style-type: none;
  padding: 0;
}

li {
  display: inline-block;
  margin-right: 20px;
  align-items: center;
  margin-bottom: 10px;
}

.category-input {
  width: 200px;
  margin-right: 10px;
}

button {
  margin-left: 10px;
  cursor: pointer;
}

.add-category input {
  margin-right: 10px;
  padding: 5px;
}
</style>
