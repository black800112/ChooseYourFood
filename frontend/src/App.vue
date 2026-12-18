<script setup>

import { ref } from 'vue'

const restaurants = ref([])
const name = ref('')
const category = ref('')
const errorMessage = ref('')
const address = ref('')
const note = ref('')
const priceLevel = ref('')
const editingId = ref(null)


import { onMounted } from 'vue'
import { getFavorites, deleteFavorite, createFavorite, updateFavorite } from './api/favorites'

async function loadRestaurants() {
  const res = await getFavorites()
  restaurants.value = res.data
}

onMounted(loadRestaurants)

async function removeRestaurant(id) {
  await deleteFavorite(id)
  await loadRestaurants()
}

async function addRestaurant() 
{
  if (name.value && category.value) 
  {
    try
      {
        errorMessage.value = ''
        const data = { name: name.value, category: category.value, address: address.value, note: note.value, priceLevel: priceLevel.value || null }
        if (editingId.value)
        {
          await updateFavorite(editingId.value, data)
        } 
        else 
        {
          await createFavorite(data)
        }
        await loadRestaurants()
        name.value = ''
        category.value = ''
        address.value = ''
        note.value = ''
        priceLevel.value = ''
        editingId.value = null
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

function startEdit(r) {
  editingId.value = r.id
  name.value = r.name
  category.value = r.category
  address.value = r.address
  note.value = r.note
  priceLevel.value = r.priceLevel || ''
}


</script>

<template>
  <h1>我的口袋名單</h1>
  <input v-model="name" placeholder="餐廳名稱">
  <input v-model="category" placeholder="餐廳類別">
  <input v-model="address" placeholder="餐廳地址">
  <input v-model="note" placeholder="餐廳備註">
  <input v-model="priceLevel" type="number" placeholder="價位(1~4,選填)">
  <button @click="addRestaurant">新增餐廳</button>
  <p v-if="errorMessage">{{ errorMessage }}</p>
  <ul>
    <li v-for="r in restaurants" :key="r.id">
    {{ r.name }}({{ r.category }})
    <span v-if="r.address">-{{ r.address }}</span>
    <span v-if="r.note">-{{ r.note }}</span>
    <span v-if="r.priceLevel">-價位 {{ r.priceLevel }}</span>
      <button @click="removeRestaurant(r.id)">刪除</button>
      <button @click="startEdit(r)">編輯</button>
    </li>
  </ul>
</template>
