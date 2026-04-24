package com.example.demo.config;

import com.example.demo.entity.Dish;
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

    public DataInitializer(DishRepository dishRepository) {
        this.dishRepository = dishRepository;
    }

    @Override
    public void run(String... args) {
        // 如果数据库是空的，才添加初始数据
        if (dishRepository.count() == 0) {
            // 参数：name, price, description, costPrice, kitchenNote
            dishRepository.save(new Dish("宫保鸡丁", 32.0, "经典川菜，香辣可口", 14.0, "花生要最后放"));
            dishRepository.save(new Dish("鱼香肉丝", 28.0, "酸甜口味，下饭神器", 12.0, "肉丝要切细"));
            dishRepository.save(new Dish("麻婆豆腐", 26.0, "麻辣鲜香，豆腐嫩滑", 10.0, "豆腐要嫩"));
            dishRepository.save(new Dish("糖醋排骨", 38.0, "酸甜适中，排骨入味", 16.0, "排骨要先焯水"));
            dishRepository.save(new Dish("水煮鱼", 48.0, "鲜嫩鱼片，麻辣过瘾", 20.0, "鱼片要上浆"));
            System.out.println("✅ 初始菜品数据已添加！");
        }
    }
}