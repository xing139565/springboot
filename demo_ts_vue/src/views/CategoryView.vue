<template>
  <div class="category-view">
    <h1>📂 分类管理</h1>
    
    <div class="actions">
      <div class="add-box">
        <input v-model="newCategory.name" placeholder="分类名称" />
        <select v-model="newCategory.type">
          <option :value="1">菜品分类</option>
          <option :value="2">套餐分类</option>
        </select>
        <input v-model="newCategory.sort" type="number" placeholder="排序值(越小越靠前)" />
        <button @click="handleAdd">新增分类</button>
      </div>
    </div>

    <div v-if="categoryStore.loading" class="loading">加载中...</div>
    
    <table v-else class="category-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>分类名称</th>
          <th>类型</th>
          <th>排序值</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="cat in categoryStore.categories" :key="cat.id">
          <td>{{ cat.id }}</td>
          <td>{{ cat.name }}</td>
          <td>
            <span :class="['tag', cat.type === 1 ? 'tag-dish' : 'tag-meal']">
              {{ cat.type === 1 ? '菜品分类' : '套餐分类' }}
            </span>
          </td>
          <td>{{ cat.sort }}</td>
          <td>
            <!-- 此处偷懒只做了删除，真实场景还会有编辑功能 -->
            <button class="btn-delete" @click="cat.id && categoryStore.deleteCategory(cat.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useCategoryStore } from '../stores/categoryStore';
import type { Category } from '../types/category';

const categoryStore = useCategoryStore();

const newCategory = ref<Category>({ name: '', type: 1, sort: 0 });

onMounted(() => {
  categoryStore.fetchCategories();
});

const handleAdd = async () => {
  if (!newCategory.value.name) {
    alert('请输入分类名称！');
    return;
  }
  
  const success = await categoryStore.createCategory({ ...newCategory.value });
  if (success) {
    newCategory.value = { name: '', type: 1, sort: 0 };
  }
};
</script>

<style scoped>
.category-view {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: "Microsoft YaHei", Arial, sans-serif;
  color: #333;
}
h1 { color: #2c3e50; }
.actions {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #eee;
}
.add-box {
  display: flex;
  gap: 10px;
}
input, select {
  padding: 8px 12px;
  border: 1px solid #ddd;
  border-radius: 4px;
}
button {
  padding: 8px 16px;
  cursor: pointer;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 4px;
  font-weight: bold;
}
button:hover { background-color: #45a049; }
.btn-delete {
  background-color: #f44336;
}
.btn-delete:hover { background-color: #da190b; }
.category-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.category-table th, .category-table td {
  border: 1px solid #eee;
  padding: 12px;
  text-align: left;
}
.category-table th {
  background-color: #fafafa;
  color: #666;
  font-weight: 600;
}
.tag {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  color: white;
}
.tag-dish { background-color: #2196F3; }
.tag-meal { background-color: #9C27B0; }
.loading { text-align: center; font-size: 18px; color: #666; padding: 40px; }
</style>
