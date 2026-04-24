# 📚 第三章：深入学习 Spring Boot（Vue 双视角版）

恭喜你完成了基础学习！现在我们用**餐厅 + Vue** 双重视角深入探索。

---

## 🎯 本章学习目标

1. 🔧 理解并修复 Bug（前端视角：为什么数据提交不过去？）
2. ✨ 理解更新（Update）功能（Vue 视角：对应 `axios.put`）
3. 📊 数据初始化（Vue 视角：`onMounted` 自动初始化）
4. 📦 理解 DTO 和 VO（Vue 视角：TypeScript 类型分层）
5. 🔍 自定义查询（Vue 视角：搜索功能）
6. 📄 分页查询（Vue 视角：分页组件）

---

## 1️⃣ 修复 Bug：菜品名称校验逻辑错误

### 餐厅视角
```
服务员："您好，请问您要添加什么菜？"
顾客："宫保鸡丁"
服务员："对不起！菜名不能为空！"（这是 Bug！明明说了菜名！）
```

### Vue 视角
```javascript
// 前端
const submit = async () => {
  const res = await dishApi.createDish({ name: "宫保鸡丁", price: 32 });
  // ❌ 报错："菜品名称不能为空！"
  // 明明传了 name，怎么还报错？
};
```

### 问题根源与修复
在 `DishService.java` 里，判断逻辑写反了：

```java
// ❌ 错误的写法
if(dish.getName() != null) {  // 意思是"如果名字不为空"，就报错！
    throw new IllegalArgumentException("菜品名称不能为空！");
}

// ✅ 正确的写法
if(dish.getName() == null || dish.getName().trim().isEmpty()) {  // 只有空才报错
    throw new IllegalArgumentException("菜品名称不能为空！");
}
```

> 💡 记忆诀窍：就像 `if(!value)`，先取反再判断。

---

## 2️⃣ 添加更新菜品功能

### 餐厅视角
```
店长："把宫保鸡丁的价格改成 35 元，描述改成'新改良版'"
服务员："好的，我先确认一下宫保鸡丁（id=3）还在不在"
   ↓
主厨："价格不能是负数，名字不能空"
   ↓
仓管："只改价格和描述，id 不变"
```

### Vue 视角
```typescript
// 对应 Vue 代码
const updateDish = async (id: number) => {
  await dishApi.updateDish(id, {
    name: "宫保鸡丁",
    price: 35,
    description: "新改良版"
  });
  ElMessage.success("修改成功！");
  refreshList();
};
```

### 后端实现

**Service 层**：
```java
public Dish updateDish(Long id, Dish dish) {
    // 1. 先确认原来的菜还在不在（Vue：先检查 item.id 存在吗？）
    Dish existingDish = dishRepository.findById(id)
        .orElseThrow(() -> new IllegalArgumentException("菜品不存在！"));

    // 2. 校验新数据
    if (dish.getPrice() != null && dish.getPrice() < 0) {
        throw new IllegalArgumentException("菜品价格不能为负数！");
    }
    if (dish.getName() == null || dish.getName().trim().isEmpty()) {
        throw new IllegalArgumentException("菜品名称不能为空！");
    }

    // 3. 只更新允许的字段（id 永远不能改！）
    existingDish.setName(dish.getName());
    existingDish.setPrice(dish.getPrice());
    existingDish.setDescription(dish.getDescription());

    // 4. 保存并返回
    return dishRepository.save(existingDish);
}
```

**Controller 层**：
```java
@PutMapping("/{id}")
public ResponseEntity<Dish> updateDish(@PathVariable Long id, @RequestBody Dish dish) {
    Dish updatedDish = dishService.updateDish(id, dish);
    return ResponseEntity.ok(updatedDish);
}
```

---

## 3️⃣ 数据初始化：启动时自动添加测试数据

### 餐厅视角
```
开业前，厨师长先把招牌菜做好放到菜单上
   ↓
一开门营业，顾客就能直接点菜了
```

### Vue 视角
```typescript
// Vue 中我们这样初始化数据
onMounted(async () => {
  // 如果本地没数据，就塞一些默认数据
  if (!localStorage.getItem('dishes')) {
    localStorage.setItem('dishes', JSON.stringify([
      { id: 1, name: "宫保鸡丁", price: 32 },
      { id: 2, name: "鱼香肉丝", price: 28 },
      ...
    ]));
  }
  loadDishes();
});
```

### 后端实现：`CommandLineRunner`
创建 `DataInitializer.java`，实现 `CommandLineRunner` 接口，Spring 启动后会自动执行 `run()` 方法：

```java
@Component  // 给 Spring 看到它
public class DataInitializer implements CommandLineRunner {

    private final DishRepository dishRepository;

    // 构造函数注入（现代推荐写法）
    public DataInitializer(DishRepository dishRepository) {
        this.dishRepository = dishRepository;
    }

    @Override
    public void run(String... args) {
        // 如果数据库是空的，才添加初始数据（避免重复添加）
        if (dishRepository.count() == 0) {
            dishRepository.save(new Dish("宫保鸡丁", 32.0, "经典川菜，香辣可口"));
            dishRepository.save(new Dish("鱼香肉丝", 28.0, "酸甜口味，下饭神器"));
            dishRepository.save(new Dish("麻婆豆腐", 26.0, "麻辣鲜香，豆腐嫩滑"));
            System.out.println("✅ 初始菜品数据已添加！");
        }
    }
}
```

---

## 4️⃣ 理解 DTO 和 VO（Vue 视角：这很重要！）

### 问题：直接用 Entity 给前端有什么问题？

想象你有一个用户表：
```java
@Entity
public class User {
    private Long id;
    private String username;
    private String password;  // 敏感字段！绝对不能返回给前端！
    private String email;
}
```

如果你直接返回 User 给前端，就会把 `password` 也一起返回！这是**重大安全隐患**。

### 解决方案：分层！Entity → DTO → VO

| 概念 | 全称 | Vue 类比 | 作用 | 餐厅类比 |
|------|------|---------|------|---------|
| Entity | 实体 | TypeScript 原始接口 | 对应数据库表 | 生肉（带血水、骨头） |
| DTO | Data Transfer Object | 前端提交的表单 data | 接收前端传来的数据 | 切好的菜（半成品） |
| VO | View Object | 后端返回给前端的 response data | 返回给前端的视图数据 | 装盘上桌的成品菜 |

### 示例：DishDTO（接收前端创建/更新请求）
```java
package com.example.demo.dto;

public class DishDTO {
    private String name;
    private Double price;
    private String description;
    // 注意：没有 id！创建时不需要前端传 id，由数据库自增
    // getters and setters...
}
```

### 示例：DishVO（返回给前端）
```java
package com.example.demo.vo;

public class DishVO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private String priceRange;  // 前端需要的额外字段，数据库里没有！
    // getters and setters...
}
```

### 为什么需要 Converter（转换器）？

餐厅里，生肉不能直接上桌，需要经过切配、烹饪、装盘 → 这就是 Converter 的作用。

Vue 里，你也会写 mapper 函数：
```typescript
// Vue 里常见的 mapper
const toDishVO = (raw: DishEntity): DishVO => ({
  id: raw.id,
  name: raw.name,
  price: raw.price,
  priceRange: raw.price < 30 ? "亲民" : "正常"  // 额外字段
});
```

看 `DishConverter.java` 就是做这个事的。

---

## 5️⃣ 自定义查询（Vue 视角：搜索功能）

### 餐厅视角
```
顾客："我想吃带'鱼'字的菜"
服务员："好的，我去菜单里找一下"
   ↓
仓管："SELECT * FROM dishes WHERE name LIKE '%鱼%'"
```

### Vue 视角
```typescript
// 前端搜索
const keyword = ref("");
const handleSearch = async () => {
  const res = await dishApi.searchDishes(keyword.value);
  dishes.value = res.data;
};
```

### 后端实现：JPA 方法命名规则

在 `DishRepository.java` 里，你不需要写 SQL，只需要按规则写方法名：

```java
// 模糊查询：SELECT * FROM dishes WHERE name LIKE '%xxx%'
List<Dish> findByNameContaining(String name);

// 小于查询：SELECT * FROM dishes WHERE price < xxx
List<Dish> findByPriceLessThan(Double price);

// 排序查询：SELECT * FROM dishes ORDER BY price ASC
List<Dish> findAllByOrderByPriceAsc();
```

> 💡 记忆诀窍：方法名 = SQL 的伪代码，Spring Data JPA 会自动帮你生成 SQL！

### Controller 调用
```java
@GetMapping("/search")
public List<Dish> searchDishes(@RequestParam String keyword) {
    return dishRepository.findByNameContaining(keyword);
}
```

---

## 6️⃣ 分页查询（Vue 视角：分页组件）

### 为什么需要分页？

如果菜单有 1000 道菜，一次性返回：
- 后端查询慢
- 网络传输慢
- 前端渲染慢
- 浏览器卡死

分页：每页 10 条，想看更多翻页。

### Vue 视角
```vue
<template>
  <el-pagination
    v-model:current-page="page"
    v-model:page-size="size"
    :total="total"
    @current-change="loadDishes"
  />
</template>

<script setup>
const page = ref(1);  // 注意：前端从 1 开始，后端 Spring 默认从 0 开始！
const size = ref(10);
const total = ref(0);

const loadDishes = async () => {
  const res = await dishApi.getDishesByPage(page.value - 1, size.value);  // 转成 0
  dishes.value = res.data.content;
  total.value = res.data.totalElements;
};
</script>
```

### 后端实现

`JpaRepository` 已经内置了分页支持，直接用 `Pageable`：

```java
// Service
public Page<Dish> getDishesByPage(int page, int size) {
    // page: 第几页（从 0 开始！）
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

### 前端收到的 Page 结构（很重要！）
```json
{
  "content": [...],        // 当前页的数据（你要渲染的列表）
  "totalElements": 5,      // 总条数（用于 el-pagination 的 :total）
  "totalPages": 1,         // 总页数
  "size": 10,              // 每页条数
  "number": 0,             // 当前第几页（从 0 开始）
  "first": true,           // 是否第一页
  "last": true             // 是否最后一页
}
```

---

## 💡 给前端的一句话总结

本章新增的内容，你只需要关心：

1. **接口变多了**：
   - `PUT /api/dishes/{id}` - 更新
   - `GET /api/dishes/search?keyword=xxx` - 搜索
   - `GET /api/dishes/page?page=0&size=10` - 分页

2. **数据结构变了**：
   - 前端发请求用 DTO（不要 id）
   - 前端收响应用 VO（可能有额外字段）
   - 分页返回 Page 对象（有 content、totalElements 等）

3. **启动就有数据**：
   - 不用每次手动 Postman 插数据了

---

## 📋 完整学习路线

```
第一章：初识 Spring Boot
  ↓
第二章：餐厅比喻理解架构（Entity → Repository → Service → Controller）
  ↓
第三章：深入学习 ✨（当前位置）
  - Bug 修复
  - 更新功能
  - 数据初始化
  - DTO/VO 分层
  - 自定义查询
  - 分页查询
  ↓
第四章（可选）：前端工程师学习指南
```
