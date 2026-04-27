// ========================
// 📦 数据模型定义 (Types)
// ========================
// 对标 Java 的 Entity、DTO、VO。前端通过 TS 类型系统来规范数据结构。

// 1. 创建菜品时用的数据结构 (对标 Java: DishDTO)
export interface DishCreate {
  name: string;
  price: number;
  description?: string;
}

// 2. 数据库返回的完整菜品实体 (对标 Java: Entity)
export interface Dish extends DishCreate {
  id: number;
}

// 3. 带有业务附加字段的视图对象 (对标 Java: DishVO)
export interface DishVO extends Dish {
  is_today_special: boolean;
  price_range: string;
}
