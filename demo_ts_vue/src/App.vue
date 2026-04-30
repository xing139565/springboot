<script setup lang="ts">
import { ref } from 'vue'
import DishView from './views/DishView.vue'
import CategoryView from './views/CategoryView.vue'

const currentTab = ref('dish') // 'dish' or 'category'
</script>

<template>
  <div class="nav-bar">
    <button :class="{ active: currentTab === 'dish' }" @click="currentTab = 'dish'">🍔 菜品管理</button>
    <button :class="{ active: currentTab === 'category' }" @click="currentTab = 'category'">📂 分类管理</button>
  </div>
  
  <DishView v-if="currentTab === 'dish'" />
  <CategoryView v-if="currentTab === 'category'" />
</template>

<style>
body {
  margin: 0;
  padding: 0;
  background-color: #f0f2f5;
}
.nav-bar {
  background-color: #fff;
  padding: 10px 20px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
  margin-bottom: 20px;
  display: flex;
  gap: 15px;
  justify-content: center;
}
.nav-bar button {
  padding: 10px 20px;
  font-size: 16px;
  border: none;
  background: transparent;
  cursor: pointer;
  border-bottom: 3px solid transparent;
  font-weight: bold;
  color: #666;
}
.nav-bar button:hover {
  color: #2196F3;
}
.nav-bar button.active {
  color: #2196F3;
  border-bottom-color: #2196F3;
}
</style>
