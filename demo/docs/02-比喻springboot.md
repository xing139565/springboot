## 🍽️ 餐厅比喻：各文件的角色和关系

### 📋 人物角色表

| 文件 | 角色 | 职责 |
|------|------|------|
| `DemoApplication.java` | 🔌 餐厅电闸 | 一键启动整个餐厅 |
| `Dish.java` | 🥩 食材/菜品 | 定义菜品长什么样（数据结构） |
| `DishController.java` | 💁 前台接待 | 接待顾客（前端），接单递单 |
| `DishService.java` | 👨‍🍳 主厨 | 处理核心业务，做菜逻辑 |
| `DishRepository.java` | 🧑‍💼 仓管员 | 管理冷库（数据库），存取食材 |

---

### 🔄 完整点餐流程

```
1. 顾客（前端）来到餐厅
   ↓
2. 顾客说："给我一份菜单！" (GET /api/dishes)
   ↓
3. 💁 前台接待 (DishController) 收到请求
   ↓
4. 💁 喊："主厨，给我整份菜单！" (调用 dishService.getAllDishes())
   ↓
5. 👨‍🍳 主厨 (DishService) 收到
   ↓
6. 👨‍🍳 喊："仓管，把所有菜品拿出来！" (调用 dishRepository.findAll())
   ↓
7. 🧑‍💼 仓管员 (DishRepository) 去冷库（数据库）把所有 🥩 菜品 (Dish) 拿出来
   ↓
8. 🥩 菜品 → 👨‍🍳 主厨 → 💁 前台 → 👤 顾客（前端拿到 JSON 数据）
```

---

### 🎯 另一个场景：点一道特定的菜

```
顾客："给我来 3 号菜！" (GET /api/dishes/3)
        ↓
    💁 Controller：收到！
        ↓
    👨‍🍳 Service：好的，我看看 3 号菜是什么
        ↓
    🧑‍💼 Repository：去冷库找 id=3 的菜品
        ↓
    返回：{ id: 3, name: "鱼香肉丝", price: 28 }
```

---

### 📦 数据流向图

```
前端请求 
  ↓
Controller (接收请求，路由分发)
  ↓
Service (业务逻辑处理)
  ↓
Repository (数据库操作)
  ↓
数据库 (数据存储)
  ↓
返回数据原路返回 ← Repository ← Service ← Controller ← 前端
```

---

### 💡 前端视角总结

作为前端开发者，你主要关注：
- **Controller** → 看有哪些 API 可以调用
- **Entity** → 看数据格式是什么样的
- **Service/Repository** → 知道有这回事就行，不用太深入