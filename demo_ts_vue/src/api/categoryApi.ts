import request from '../utils/request';
import type { Category } from '../types/category';

export const categoryApi = {
  getCategoryList() {
    return request.get<Category[]>('/category/list');
  },
  addCategory(category: Category) {
    return request.post<Category>('/category', category);
  },
  updateCategory(category: Category) {
    return request.put<Category>('/category', category);
  },
  deleteCategory(id: number) {
    return request.delete(`/category/${id}`);
  }
};
