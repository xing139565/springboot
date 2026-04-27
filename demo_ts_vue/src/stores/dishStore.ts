import { defineStore } from 'pinia';
import { dishApi } from '../api/dishApi';
import type { DishVO, DishCreate } from '../types/dish';
import { ref } from 'vue';

// ========================
// 👨‍🍳 业务状态管理层 (Service)
// ========================
// 对标 Java: DishService
// 这里管理前端的数据状态，并把复杂的业务流程写在这里。
// Controller (Vue视图) 只需要调用这里的函数，不用关心底层是怎么掉接口的。

export const useDishStore = defineStore('dish', () => {
  // 数据仓库 (对标 Java 中存放在内存或传给前端的数据)
  const dishes = ref<DishVO[]>([]);
  const loading = ref(false);

  // 1. 获取菜单 (对标 DishService.getAllDishes)
  const fetchDishes = async () => {
    loading.value = true;
    try {
      // 让仓管员 (API) 去拿数据
      const data = await dishApi.getAllDishesVO();
      dishes.value = data;
    } finally {
      loading.value = false;
    }
  };

  // 2. 搜索菜品 (对标 DishService.searchDishesByName)
  const searchDishes = async (keyword: string) => {
    loading.value = true;
    try {
      if (!keyword.trim()) {
        await fetchDishes();
        return;
      }
      // 假设后端的 search 接口返回的是 Dish 基础模型，没有 VO 的字段
      const data = await dishApi.searchDishes(keyword);
      
      // 【业务转换】把底层的 Entity 转换成我们要的 VO 对象 (对标 Java DishConverter.toVO)
      dishes.value = data.map(d => ({
        ...d,
        is_today_special: d.name === '鱼香肉丝',
        price_range: d.price < 30 ? '实惠' : (d.price < 50 ? '中等' : '较贵')
      }));
    } finally {
      loading.value = false;
    }
  };

  // 3. 添加新菜 (对标 DishService.createNewDish)
  const createDish = async (dish: DishCreate) => {
    // 【前端也可以做业务校验，双重保险！】
    if (dish.price < 0) {
      alert("前端拦截：菜品价格不能为负数！");
      return false;
    }
    
    // 如果走到这里，再发给后端
    // （如果后端再报错，就会被 request.ts 拦截器弹出提示框）
    await dishApi.createDish(dish);
    await fetchDishes(); // 重新拉取菜单刷新页面
    return true;
  };

  // 4. 下架菜品
  const deleteDish = async (id: number) => {
    if(confirm("确定要下架这道菜吗？")) {
      await dishApi.deleteDish(id);
      await fetchDishes();
    }
  };

  return {
    dishes,
    loading,
    fetchDishes,
    searchDishes,
    createDish,
    deleteDish
  };
});
