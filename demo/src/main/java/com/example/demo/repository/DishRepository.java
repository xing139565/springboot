package com.example.demo.repository;

import com.example.demo.entity.Dish;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * ================================
 * 🧑‍💼 仓库层 (Repository) - DishRepository
 * ================================
 *
 * 【核心作用】
 * 专门负责数据库操作（增删改查），是 Java 代码和数据库之间的桥梁
 *
 * 【类比餐厅】
 * 这就是"仓库管理员" - 负责去冷库（数据库）存取菜品
 *
 * 【前端类比】
 * Prisma Client：
 * prisma.dish.findMany()  ← 类似 findAll()
 * prisma.dish.findUnique() ← 类似 findById()
 * prisma.dish.create()     ← 类似 save()
 *
 * 【关键】
 * 继承 JpaRepository 就自动拥有了所有基础方法，不用写 SQL！
 */
@Repository  // ← 告诉 Spring：这是一个仓库管理类
public interface DishRepository extends JpaRepository<Dish, Long> {
    //                                 ↓      ↓
    //                           操作的实体  主键类型

    // ==================== 自动拥有的方法 ====================
    // 继承 JpaRepository 后，以下方法自动可用：
    //
    // findAll()         - 查询所有菜品
    // findById(id)      - 根据 ID 查询单个菜品
    // save(dish)        - 保存/更新菜品
    // delete(dish)      - 删除菜品
    // deleteById(id)    - 根据 ID 删除
    // count()           - 统计数量
    // ... 还有很多

    int countByCategoryId(Long categoryId);

    // ==================== 自定义查询 ====================
    // 如果想要自定义查询，在这里声明方法名，Spring Data JPA 会自动实现

    /**
     * 根据菜品名称模糊查询
     * 类比：SELECT * FROM dishes WHERE name LIKE '%鱼香%'
     */
    java.util.List<Dish> findByNameContaining(String name);

    /**
     * 查询价格低于某个值的菜品
     * 类比：SELECT * FROM dishes WHERE price < 30
     */
    java.util.List<Dish> findByPriceLessThan(Double price);

    /**
     * 按价格升序查询所有菜品
     * 类比：SELECT * FROM dishes ORDER BY price ASC
     */
    java.util.List<Dish> findAllByOrderByPriceAsc();

    /**
     * 分页查询所有菜品（内置方法，无需定义，但我们可以在这里说明）
     */
    @Override
    Page<Dish> findAll(Pageable pageable);
}
