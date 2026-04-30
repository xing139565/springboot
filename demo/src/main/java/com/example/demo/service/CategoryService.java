package com.example.demo.service;

import com.example.demo.entity.Category;
import com.example.demo.exception.CustomException;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.DishRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;

    public CategoryService(CategoryRepository categoryRepository, DishRepository dishRepository) {
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
    }

    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElse(null);
    }

    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    public Category updateCategory(Category category) {
        return categoryRepository.save(category);
    }

    public void deleteCategory(Long id) {
        if(!categoryRepository.existsById(id)) {
            throw new CustomException("要删除的分类不存在！");
        }

        int count = dishRepository.countByCategoryId(id);
        if(count > 0) {
            throw new CustomException("该分类下有菜品，请先删除该分类下的菜品！");
        }
        categoryRepository.deleteById(id);
    }

    public List<Category> getAllCategory() {
        return categoryRepository.findAll(Sort.by(Sort.Direction.ASC, "sort"));
    }

}
