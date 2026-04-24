package com.example.demo.vo;

import java.time.LocalDateTime;

/**
 * =============================
 * 🎨 VO - DishVO
 * =============================
 *
 * 【核心作用】
 * 视图对象，专门用于返回给前端展示的数据
 *
 * 【类比餐厅】
 * 前台给客人的"结账单"
 * - 包含：菜名、价格、桌号、下单时间
 * - 可能包含一些计算后的数据：比如"这道菜是今天特价！"
 * - 不会包含：后厨的内部备注、进货成本
 *
 * 【为什么需要】
 * - Entity 是给数据库用的，有些字段不能给前端看
 * - VO 可以添加一些前端需要但数据库没有的字段
 * - 可以格式化数据：比如把时间变成"2024-01-01 12:00"
 *
 * 【和 Entity 的区别】
 * - Entity：完整的数据库映射（有所有字段）
 * - VO：只给前端看的数据（可能有额外字段、可能隐藏敏感字段）
 */
public class DishVO {

    private Long id;
    private String name;
    private Double price;
    private String description;

    /**
     * 数据库没有这个字段，是我们额外添加的
     * 比如：是否是今天的特价菜
     */
    private Boolean isTodaySpecial;

    /**
     * 数据库没有这个字段，是我们额外添加的
     * 比如：价格区间标签（"实惠"、"中等"、"较贵"）
     */
    private String priceRange;

    /**
     * 数据库没有这个字段，是我们额外添加的
     * 比如：创建时间（假设我们给 Dish 实体加上了这个字段）
     */
    private LocalDateTime createTime;

    // 构造函数
    public DishVO() {}

    public DishVO(Long id, String name, Double price, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.isTodaySpecial = false;
        this.setPriceRange(price);
    }

    /**
     * 辅助方法：根据价格设置价格区间标签
     */
    public void setPriceRange(Double price) {
        if (price == null) {
            this.priceRange = "未知";
        } else if (price < 30) {
            this.priceRange = "实惠";
        } else if (price < 50) {
            this.priceRange = "中等";
        } else {
            this.priceRange = "较贵";
        }
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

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
        this.setPriceRange(price);
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsTodaySpecial() {
        return isTodaySpecial;
    }

    public void setIsTodaySpecial(Boolean isTodaySpecial) {
        this.isTodaySpecial = isTodaySpecial;
    }

    public String getPriceRange() {
        return priceRange;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}