package com.example.demo.entity;

import jakarta.persistence.*;

/**
 * ========================
 * 🥩 实体类 (Entity) - Dish
 * ========================
 *
 * 【核心作用】
 * 这个类定义了"菜品"的数据结构，它有三个重要身份：
 * 1. 对应数据库中的 dishes 表（一张表 = 一个类）
 * 2. Java 代码中操作的对象（一条记录 = 一个对象）
 * 3. 前后端传输的 JSON 格式（自动转换）
 *
 * 【类比餐厅】
 * 这就好比"菜品"本身 - 一份宫保鸡丁，有名字、价格、描述
 *
 * 【前端类比】
 * TypeScript 接口：
 * interface Dish {
 *   id: number;
 *   name: string;
 *   price: number;
 *   description?: string;
 * }
 */
@Entity
@Table(name = "dishes")  // ← 告诉 JPA：这个类对应数据库里叫 dishes 的表
public class Dish {

    /**
     * 【主键 ID】
     * - @Id：标记这个字段是主键（唯一标识）
     * - @GeneratedValue：主键自动生成策略
     * - GenerationType.IDENTITY：使用数据库的自增功能（MySQL 的 AUTO_INCREMENT）
     *
     * 类比：菜品的编号，自动生成，不会重复
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 【菜品名称】
     * - @Column(nullable = false)：数据库字段，不能为空
     *
     * 类比：宫保鸡丁、鱼香肉丝
     */
    @Column(nullable = false)
    private String name;

    /**
     * 【菜品价格】
     * - @Column(nullable = false)：数据库字段，不能为空
     *
     * 类比：28.0 元、32.0 元
     */
    @Column(nullable = false)
    private Double price;

    /**
     * 【菜品描述】
     * - 没有 @Column，使用默认配置，可以为空
     *
     * 类比：经典川菜、香辣可口
     */
    private String description;

    /**
     * 【所属分类 ID】
     * - 关联 Category 表的主键
     *
     * 类比：热菜(1)、凉菜(2)
     */
    @Column(name = "category_id", nullable = false)
    private Long categoryId;

    /**
     * 【进货成本】
     * - 🔴 敏感字段！不能给前端看！
     * - 只能在内部使用，用于计算利润
     *
     * 类比：一份鱼香肉丝的成本是 12 元
     */
    private Double costPrice;

    /**
     * 【后厨备注】
     * - 🔴 内部字段！不能让前端改！
     * - 厨师用的备注，客人看不到
     *
     * 类比：这道菜需要多炒 2 分钟
     */
    private String kitchenNote;

    /**
     * 【无参构造函数】
     * JPA 强制要求！从数据库查数据时，先创建空对象，再用 setters 填数据
     */
    public Dish() {
    }

    /**
     * 【带参构造函数】
     * 方便我们手动创建对象时直接赋值
     */
    public Dish(String name, Double price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    /**
     * 【完整的带参构造函数】
     * 包含所有字段
     */
    public Dish(String name, Double price, String description, Double costPrice, String kitchenNote) {
        this.name = name;
        this.price = price;
        this.description = description;
        this.costPrice = costPrice;
        this.kitchenNote = kitchenNote;
    }

    // ==================== Getters 和 Setters ====================
    // 这些方法是 Java 的规范：字段私有化，通过方法访问
    // JPA 也需要通过这些方法来读写数据

    public Long getId() {
        return id;
    }

    /**
     * 【注意】ID 一般由数据库自动生成，不要手动设置！
     */
    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(Double costPrice) {
        this.costPrice = costPrice;
    }

    public String getKitchenNote() {
        return kitchenNote;
    }

    public void setKitchenNote(String kitchenNote) {
        this.kitchenNote = kitchenNote;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
