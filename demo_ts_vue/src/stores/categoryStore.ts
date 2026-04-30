import { defineStore } from 'pinia';
import { categoryApi } from '../api/categoryApi';
import type { Category } from '../types/category';
import { ref } from 'vue';

export const useCategoryStore = defineStore('category', () => {
  const categories = ref<Category[]>([]);
  const loading = ref(false);

  const fetchCategories = async () => {
    loading.value = true;
    try {
      const data = await categoryApi.getCategoryList();
      categories.value = data;
    } finally {
      loading.value = false;
    }
  };

  const createCategory = async (category: Category) => {
    try {
      await categoryApi.addCategory(category);
      await fetchCategories();
      return true;
    } catch (e) {
      return false;
    }
  };

  const updateCategory = async (category: Category) => {
    try {
      await categoryApi.updateCategory(category);
      await fetchCategories();
      return true;
    } catch (e) {
      return false;
    }
  };

  const deleteCategory = async (id: number) => {
    if (confirm("确定要删除这个分类吗？")) {
      try {
        await categoryApi.deleteCategory(id);
        await fetchCategories();
      } catch (e) {
        // 全局异常拦截器会处理报错提示
      }
    }
  };

  return {
    categories,
    loading,
    fetchCategories,
    createCategory,
    updateCategory,
    deleteCategory
  };
});
