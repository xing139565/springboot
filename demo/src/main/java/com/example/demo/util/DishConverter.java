package com.example.demo.util;

import com.example.demo.dto.DishDTO;
import com.example.demo.entity.Dish;
import com.example.demo.vo.DishVO;

/**
 * =============================
 * 🔄 转换器 - DishConverter
 * =============================
 *
 * 【核心作用】
 * 在 Entity、DTO、VO 之间转换数据
 *
 * 【类比餐厅】
 * "翻译官"
 * - 把客人的点菜单（DTO）翻译成后厨能懂的工作单（Entity）
 * - 把后厨的工作单（Entity）翻译成客人能看懂的结账单（VO）
 *
 * 【为什么需要】
 * - Entity、DTO、VO 各自有不同的字段
 * - 需要一个地方统一处理转换逻辑
 */
public class DishConverter {

    /**
     * DTO → Entity
     * 把前端传来的数据，转换成数据库用的实体
     * 
     * 🔴 注意：costPrice 和 kitchenNote 不会从 DTO 中获取！
     * 这些是内部字段，前端不能修改！
     */
    public static Dish toEntity(DishDTO dto) {
        if (dto == null) {
            return null;
        }
        // 只转换前端能传的字段
        Dish dish = new Dish(
            dto.getName(),
            dto.getPrice(),
            dto.getDescription()
        );
        // ⚠️ costPrice 和 kitchenNote 是必填字段！给默认值
        // costPrice 默认为价格的 60%（成本价）
        dish.setCostPrice(dto.getPrice() * 0.6);
        // kitchenNote 默认为空字符串
        dish.setKitchenNote("");
        return dish;
    }

    /**
     * Entity → VO
     * 把数据库的数据，转换成给前端看的视图对象
     */
    public static DishVO toVO(Dish dish) {
        if (dish == null) {
            return null;
        }
        DishVO vo = new DishVO(
            dish.getId(),
            dish.getName(),
            dish.getPrice(),
            dish.getDescription()
        );

        // 假设：鱼香肉丝今天是特价菜！
        if ("鱼香肉丝".equals(dish.getName())) {
            vo.setIsTodaySpecial(true);
        }

        return vo;
    }

    /**
     * 更新 Entity（用于更新操作）
     */
    public static void updateEntity(Dish dish, DishDTO dto) {
        if (dish == null || dto == null) {
            return;
        }
        if (dto.getName() != null) {
            dish.setName(dto.getName());
        }
        if (dto.getPrice() != null) {
            dish.setPrice(dto.getPrice());
        }
        if (dto.getDescription() != null) {
            dish.setDescription(dto.getDescription());
        }
    }
}