package com.example.demo.config;

import com.example.demo.entity.Category;
import com.example.demo.entity.Dish;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.DishRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * =====================================
 * 🎬 数据初始化 - DataInitializer
 * =====================================
 *
 * 【核心作用】
 * 项目启动时自动执行，往数据库里添加一些测试数据
 *
 * 【类比餐厅】
 * 开业前，厨师长先把招牌菜做好放到菜单上
 *
 * 【为什么需要】
 * - 开发时不用每次手动插数据
 * - 演示项目一启动就能看到效果
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final DishRepository dishRepository;
    private final CategoryRepository categoryRepository;

    public DataInitializer(DishRepository dishRepository, CategoryRepository categoryRepository) {
        this.dishRepository = dishRepository;
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        // 如果数据库是空的，才添加初始数据
        if (dishRepository.count() == 0) {
            Category defaultCategory = new Category("初始默认分类", 1, 0, null, null);
            categoryRepository.save(defaultCategory);

            Long cid = defaultCategory.getId();

            // 参数：name, price, description, costPrice, kitchenNote
            Dish dish1 = new Dish("宫保鸡丁", 32.0, "经典川菜，香辣可口", 14.0, "花生要最后放");
            dish1.setCategoryId(cid);
            dishRepository.save(dish1);
            Dish dish2 = new Dish("西红柿鸡蛋汤", 18.0, "汤底鲜香，鸡蛋鲜美", 10.0, "鸡蛋要炸");
            dish2.setCategoryId(cid);
            dishRepository.save(dish2);
            Dish dish3 = new Dish("牛柳", 42.0, "肉质鲜美，入口即化", 20.0, "牛柳要炸");
            dish3.setCategoryId(cid);
            dishRepository.save(dish3);
            Dish dish4 = new Dish("牛排", 52.0, "肉质鲜美，入口即化", 30.0, "牛排要炸");
            dish4.setCategoryId(cid);
            dishRepository.save(dish4);
            System.out.println("✅ 初始菜品数据已添加！");
        }
    }
}