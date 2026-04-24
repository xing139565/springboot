# 📚 第三章：深入学习 Spring Boot

恭喜你完成了基础学习！现在我们来深入探索更多实用功能。

---

## 🎯 本章学习目标

1. 🔧 修复现有代码中的 bug
2. ✨ 添加更新（Update）功能
3. 📊 学习数据初始化
4. 📦 理解 DTO 和 VO
5. 🔍 添加自定义查询
6. 📄 学习分页查询

---

## 1️⃣ 修复 Bug：菜品名称校验逻辑错误

在 `DishService.java` 的第 93 行，有一个逻辑错误：

```java
// ❌ 错误的写法
if(dish.getName() != null) {
    throw new IllegalArgumentException("菜品名称不能为空！");
}

// ✅ 正确的写法
if(dish.getName() == null || dish.getName().trim().isEmpty()) {
    throw new IllegalArgumentException("菜品名称不能为空！");
}
```

**解释**：
- 原代码是：如果名字**不为**空，就报错 → 这完全反了！
- 应该是：如果名字**为**空，才报错

---

## 2️⃣ 添加更新菜品功能

### 为什么需要单独的更新方法？

在餐厅里，"更新菜品"就像是"修改菜单"：
- 可以改价格
- 可以改描述
- 但不能随便改 ID（就像菜品编号不能乱改）

### 在 Service 层添加更新方法

```java
/**
 * 【业务 5】更新菜品
 *
 * @param id   要更新的菜品 ID
 * @param dish 更新的菜品信息
 * @return 更新后的菜品
 *
 * 类比：店长说"把宫保鸡丁的价格改成 35 元"
 */
public Dish updateDish(Long id, Dish dish) {
    // 1. 先查找原来的菜品
    Dish existingDish = dishRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("菜品不存在！"));

    // 2. 校验新数据
    if (dish.getPrice() != null && dish.getPrice() < 0) {
        throw new IllegalArgumentException("菜品价格不能为负数！");
    }
    if (dish.getName() == null || dish.getName().trim().isEmpty()) {
        throw new IllegalArgumentException("菜品名称不能为空！");
    }

    // 3. 更新字段（ID 不变！）
    existingDish.setName(dish.getName());
    existingDish.setPrice(dish.getPrice());
    existingDish.setDescription(dish.getDescription());

    // 4. 保存并返回
    return dishRepository.save(existingDish);
}
```

### 在 Controller 层添加接口

```java
/**
 * 【接口 5】更新菜品
 *
 * HTTP: PUT /api/dishes/{id}
 *
 * 前端调用：
 * axios.put('/api/dishes/3', {
 *   name: "宫保鸡丁",
 *   price: 35.0,
 *   description: "新改良版"
 * })
 */
@PutMapping("/{id}")
public ResponseEntity<Dish> updateDish(@PathVariable Long id, @RequestBody Dish dish) {
    Dish updatedDish = dishService.updateDish(id, dish);
    return ResponseEntity.ok(updatedDish);
}
```

---

## 3️⃣ 数据初始化：启动时自动添加测试数据

### 类比餐厅

餐厅开业前，厨师长会先把一些经典菜做好放到菜单上，这样一开门就能营业！

### 实现方式：CommandLineRunner

创建一个新类 `DataInitializer.java`：

```java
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
            dishRepository.save(new Dish("宫保鸡丁", 32.0, "经典川菜，香辣可口"));
            dishRepository.save(new Dish("鱼香肉丝", 28.0, "酸甜口味，下饭神器"));
            dishRepository.save(new Dish("麻婆豆腐", 26.0, "麻辣鲜香，豆腐嫩滑"));
            dishRepository.save(new Dish("糖醋排骨", 38.0, "酸甜适中，排骨入味"));
            dishRepository.save(new Dish("水煮鱼", 48.0, "鲜嫩鱼片，麻辣过瘾"));
            System.out.println("✅ 初始菜品数据已添加！");
        }
    }
}
```

---

## 4️⃣ 理解 DTO 和 VO

### 问题：直接返回 Entity 有什么问题？

想象一下：
- 你有一个 User 实体，里面有密码字段
- 你直接把 User 返回给前端，密码就泄露了！
- 或者你需要返回的数据结构和数据库表不一样

### 解决方案：DTO 和 VO

| 概念 | 全称 | 作用 | 类比餐厅 |
|------|------|------|----------|
| Entity | 实体 | 对应数据库表 | 生的食材（带血水） |
| DTO | Data Transfer Object | 数据传输对象 | 半成品（切好的菜） |
| VO | View Object | 视图对象 | 成品菜（装盘上桌） |

### 示例：创建 DishDTO

```java
package com.example.demo.dto;

/**
 * =============================
 * 📦 DTO - DishDTO
 * =============================
 *
 * 用于接收前端传来的创建/更新菜品请求
 * 可以在这里做更精细的数据验证
 */
public class DishDTO {
    private String name;
    private Double price;
    private String description;

    // getters and setters...
}
```

### 示例：创建 DishVO

```java
package com.example.demo.vo;

/**
 * =============================
 * 🎨 VO - DishVO
 * =============================
 *
 * 用于返回给前端的数据
 * 可以在这里组合多个实体的数据，或者添加额外字段
 */
public class DishVO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private String formattedPrice; // "¥32.00" 这种格式化后的价格

    // getters and setters...
}
```

---

## 5️⃣ 添加自定义查询

### 在 Repository 中添加方法

```java
/**
 * 根据菜品名称模糊查询
 * 类比：SELECT * FROM dishes WHERE name LIKE '%鱼香%'
 */
List<Dish> findByNameContaining(String name);

/**
 * 查询价格低于某个值的菜品
 * 类比：SELECT * FROM dishes WHERE price < 30
 */
List<Dish> findByPriceLessThan(Double price);

/**
 * 按价格升序查询所有菜品
 * 类比：SELECT * FROM dishes ORDER BY price ASC
 */
List<Dish> findAllByOrderByPriceAsc();
```

### 在 Service 和 Controller 中使用

```java
// Service
public List<Dish> searchDishesByName(String keyword) {
    return dishRepository.findByNameContaining(keyword);
}

// Controller
@GetMapping("/search")
public List<Dish> searchDishes(@RequestParam String keyword) {
    return dishService.searchDishesByName(keyword);
}
```

**前端调用**：
```javascript
axios.get('/api/dishes/search?keyword=鱼香')
```

---

## 6️⃣ 分页查询

### 为什么需要分页？

如果菜单有 1000 道菜，一次性返回给前端会很慢！
分页就是每页只返回 10 道菜，想看更多翻页。

### 在 Repository 中支持分页

JpaRepository 已经内置了分页方法！

```java
// Service
public Page<Dish> getDishesByPage(int page, int size) {
    // page: 第几页（从 0 开始）
    // size: 每页几条
    Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    return dishRepository.findAll(pageable);
}

// Controller
@GetMapping("/page")
public Page<Dish> getDishesByPage(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "10") int size
) {
    return dishService.getDishesByPage(page, size);
}
```

**返回的 Page 对象包含**：
```json
{
  "content": [...],        // 当前页的数据
  "totalElements": 5,      // 总条数
  "totalPages": 1,         // 总页数
  "size": 10,              // 每页条数
  "number": 0,             // 当前第几页
  "first": true,           // 是否第一页
  "last": true             // 是否最后一页
}
```

---

## 📝 完整的学习路线总结

```
第一章：基础概念
  ↓
第二章：架构分层（Entity → Repository → Service → Controller）
  ↓
第三章：深入学习 ✨（当前位置）
  - 修复 Bug
  - 添加更新功能
  - 数据初始化
  - DTO/VO
  - 自定义查询
  - 分页查询
  ↓
第四章（未来）：
  - 数据验证 (@Valid)
  - 多表关系 (@OneToMany, @ManyToMany)
  - 安全认证 (Spring Security)
  - 文件上传
  - API 文档 (Swagger)
```

---

## 💡 前端视角总结

作为前端开发者，你现在需要关注：
- **新增了 PUT 接口** - 用于更新数据
- **新增了搜索接口** - `GET /api/dishes/search?keyword=xxx`
- **新增了分页接口** - `GET /api/dishes/page?page=0&size=10`
- **启动就有数据** - 不用手动插入测试数据了