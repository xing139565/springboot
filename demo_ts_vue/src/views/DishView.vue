<template>
  <div class="dish-view">
    <h1>🍽️ 餐厅管理系统 (前端架构演示)</h1>
    <p><strong>概念对标：</strong> 这相当于 Java 里的 Controller，负责响应用户操作和展示界面，不写具体的网络请求，统统丢给 Store (Service) 处理。</p>
    
    <div class="actions">
      <!-- 左侧：搜索 -->
      <div class="search-box">
        <input v-model="searchKeyword" placeholder="搜索菜品..." @keyup.enter="handleSearch" />
        <button @click="handleSearch">搜索</button>
      </div>
      
      <!-- 右侧：新增 -->
      <div class="add-box">
        <input v-model="newDish.name" placeholder="菜品名称" />
        <input v-model="newDish.price" type="number" placeholder="价格" />
        <input v-model="newDish.description" placeholder="描述(可选)" />
        <button @click="handleAdd">新增菜品</button>
      </div>
    </div>

    <div v-if="dishStore.loading" class="loading">努力加载菜单中...</div>
    
    <table v-else class="dish-table">
      <thead>
        <tr>
          <th>ID</th>
          <th>菜名 (Entity)</th>
          <th>价格 (Entity)</th>
          <th>描述 (Entity)</th>
          <th>价格区间 (VO扩展)</th>
          <th>今日特价 (VO扩展)</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="dish in dishStore.dishes" :key="dish.id">
          <td>{{ dish.id }}</td>
          <td>{{ dish.name }}</td>
          <td>¥{{ dish.price }}</td>
          <td>{{ dish.description || '-' }}</td>
          <!-- 下面两个字段是 VO 层计算出来的，原生 Entity 里没有！ -->
          <td>
            <span :class="['tag', dish.price_range === '实惠' ? 'tag-green' : (dish.price_range === '中等' ? 'tag-orange' : 'tag-red')]">
              {{ dish.price_range }}
            </span>
          </td>
          <td>
            <span v-if="dish.is_today_special" class="tag tag-special">🔥 特价</span>
          </td>
          <td>
            <button class="btn-delete" @click="dishStore.deleteDish(dish.id)">下架</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useDishStore } from '../stores/dishStore';
import type { DishCreate } from '../types/dish';

// 1. 依赖注入 (对标 @Autowired private DishService dishService)
const dishStore = useDishStore();

// 2. 本地 UI 状态 (组件级别的状态，不需要放到全局 Store 里)
const searchKeyword = ref('');
const newDish = ref<DishCreate>({ name: '', price: 0, description: '' });

// 3. 页面一进来，就找 Service 要数据
onMounted(() => {
  dishStore.fetchDishes();
});

// 4. 接待客人操作：搜索
const handleSearch = () => {
  dishStore.searchDishes(searchKeyword.value);
};

// 5. 接待客人操作：新增
const handleAdd = async () => {
  if (!newDish.value.name) {
    alert('请输入菜品名称！');
    return;
  }
  
  // 传给 Service 去处理
  const success = await dishStore.createDish({ ...newDish.value });
  if (success) {
    // 如果 Service 说新增成功了，那就把桌面的表单清空
    newDish.value = { name: '', price: 0, description: '' };
  }
};
</script>

<style scoped>
.dish-view {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;
  font-family: "Microsoft YaHei", Arial, sans-serif;
  color: #333;
}
h1 { color: #2c3e50; }
.actions {
  display: flex;
  justify-content: space-between;
  margin-bottom: 20px;
  padding: 15px;
  background-color: #f8f9fa;
  border-radius: 8px;
  border: 1px solid #eee;
}
input {
  margin-right: 10px;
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
.dish-table {
  width: 100%;
  border-collapse: collapse;
  background: white;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}
.dish-table th, .dish-table td {
  border: 1px solid #eee;
  padding: 12px;
  text-align: left;
}
.dish-table th {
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
.tag-green { background-color: #4CAF50; }
.tag-orange { background-color: #FF9800; }
.tag-red { background-color: #f44336; }
.tag-special { background-color: #E91E63; font-weight: bold; }
.loading { text-align: center; font-size: 18px; color: #666; padding: 40px; }
</style>
