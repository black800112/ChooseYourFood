<script setup>

import { ref } from 'vue'

const restaurants = ref([])
const name = ref('')
const category = ref('')
const errorMessage = ref('')


import { onMounted } from 'vue'
import { getFavorites, deleteFavorite, createFavorite } from './api/favorites'

async function loadRestaurants() {
  const res = await getFavorites()
  restaurants.value = res.data
}

onMounted(loadRestaurants)

async function removeRestaurant(id) {
  await deleteFavorite(id)
  await loadRestaurants()
}

async function addRestaurant() {
  if (name.value && category.value) 
  {
    try
      {
        errorMessage.value = ''
        await createFavorite({ name: name.value, category: category.value })
        await loadRestaurants()
        name.value = ''
        category.value = ''
      }
    catch (error)
{
  if (error.response) 
    {
      errorMessage.value = error.response.data
    } 
  else 
    {
      errorMessage.value = '無法連線到後端'
    }
}
  }
}


</script>

<template>
  <h1>我的口袋名單</h1>
  <input v-model="name" placeholder="餐廳名稱">
  <input v-model="category" placeholder="餐廳類別">
  <button @click="addRestaurant">新增餐廳</button>
  <p v-if="errorMessage">{{ errorMessage }}</p>
  <ul>
    <li v-for="r in restaurants" :key="r.id">
      {{ r.name }}({{ r.category }})
      <button @click="removeRestaurant(r.id)">刪除</button>
    </li>
  </ul>
</template>
