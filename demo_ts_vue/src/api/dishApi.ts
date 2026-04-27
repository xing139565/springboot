import request from '../utils/request';
import type { Dish, DishCreate, DishVO } from '../types/dish';

// ========================
// 🧑‍💼 数据访问层 (Repository)
// ========================
// 对标 Java: DishRepository
// 负责与数据库（后端）直接打交道。不关心业务逻辑，只管拿数据！

export const dishApi = {
  // 1. 获取所有菜品列表 (对标 repository.findAll)
  getAllDishes() {
    return request.get<any, Dish[]>('/dishes/');
  },

  // 1.5 获取带有特价标记的菜品列表 (对标 controller.getAllDishesWithVO)
  getAllDishesVO() {
    return request.get<any, DishVO[]>('/dishes/with-vo/');
  },

  // 2. 创建新菜品 (对标 repository.save)
  createDish(data: DishCreate) {
    return request.post<any, Dish>('/dishes/', data);
  },

  // 3. 更新菜品 (对标 repository.save)
  updateDish(id: number, data: DishCreate) {
    return request.put<any, Dish>(`/dishes/${id}`, data);
  },

  // 4. 删除菜品 (对标 repository.deleteById)
  deleteDish(id: number) {
    return request.delete<any, any>(`/dishes/${id}`);
  },

  // 5. 按名字搜索菜品 (对标 repository.findByNameContaining)
  searchDishes(keyword: string) {
    return request.get<any, Dish[]>(`/dishes/search/?keyword=${keyword}`);
  }
};
