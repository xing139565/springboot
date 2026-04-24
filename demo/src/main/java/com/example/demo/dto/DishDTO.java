package com.example.demo.dto;

/**
 * =============================
 * 📦 DTO - DishDTO
 * =============================
 *
 * 【核心作用】
 * 数据传输对象，专门用于接收前端传来的数据
 *
 * 【类比餐厅】
 * 客人写的"点菜单"
 * - 只需要写：菜名、价格、备注
 * - 不需要写：菜品ID（那是后厨生成的）
 * - 不需要写：创建时间（那是系统自动记录的）
 *
 * 【为什么需要】
 * - Entity 是给数据库用的，不能让前端随便改所有字段
 * - DTO 可以做校验：比如价格不能是负数、菜名不能为空
 * - 只暴露给前端必要的字段
 *
 * 【和 Entity 的区别】
 * - Entity：完整的数据库映射（有 id、有所有字段）
 * - DTO：只接收前端传来的数据（可能没有 id、字段更少）
 */
public class DishDTO {

    /**
     * 菜名（必填）
     */
    private String name;

    /**
     * 价格（必填）
     */
    private Double price;

    /**
     * 描述（选填）
     */
    private String description;

    // 构造函数
    public DishDTO() {}

    public DishDTO(String name, Double price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }

    // Getters and Setters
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
}