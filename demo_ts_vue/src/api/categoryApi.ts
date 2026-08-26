import request from '../utils/request';
import type { Category } from '../types/category';

export const categoryApi = {
  getCategoryList() {
    return request.get<unknown, Category[]>('/category/list');
  },
  addCategory(category: Category) {
    return request.post<unknown, Category>('/category', category);
  },
  updateCategory(category: Category) {
    return request.put<unknown, Category>('/category', category);
  },
  deleteCategory(id: number) {
    return request.delete(`/category/${id}`);
  }
};
