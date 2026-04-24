package com.example.demo.service;

import com.example.demo.entity.Dish;
import com.example.demo.repository.DishRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * =============================
 * 👨‍🍳 业务层 (Service) - DishService
 * =============================
 *
 * 【核心作用】
 * 处理核心业务逻辑和规则，是整个系统的"大脑"
 *
 * 【类比餐厅】
 * 这就是"主厨" - 负责做菜、研发新菜、质量检查
 * - 前台（Controller）把单子给主厨
 * - 主厨让仓管（Repository）拿食材
 * - 主厨处理好后交还给前台
 *
 * 【前端类比】
 * Vuex/Redux 中的 actions，或者专门的 API 封装层
 *
 * 【分层原则】
 * Controller 只负责接待，不做业务！业务都在这里！
 */
@Service  // ← 告诉 Spring：这是一个业务处理类
public class DishService {

    /**
     * 【依赖注入】
     * - @Autowired：让 Spring 自动把 DishRepository 注入进来
     * - 类比：主厨需要仓管员配合，Spring 自动安排一个
     */
    @Autowired
    private DishRepository dishRepository;

    /**
     * 【业务 1】获取所有菜品
     *
     * 流程：
     * 1. 调用仓库查所有菜品
     * 2. （可选）可以在这里过滤掉售罄的菜
     * 3. 返回给 Controller
     *
     * 类比：主厨看一眼菜单上有什么菜
     */
    public List<Dish> getAllDishes() {
        // TODO: 实际业务中可能需要：
        // - 过滤已下架的菜品
        // - 按价格排序
        // - 分页查询
        return dishRepository.findAll();
    }

    /**
     * 【业务 2】根据 ID 获取单个菜品
     *
     * @param id 菜品 ID
     * @return Optional<Dish> - 可能找到也可能找不到
     *
     * 类比：客人说"给我来 3 号菜"，主厨看一下有没有
     */
    public Optional<Dish> getDishById(Long id) {
        // Optional 是 Java 8 的特性，避免空指针异常
        // 如果找不到，返回 Optional.empty()
        return dishRepository.findById(id);
    }

    /**
     * 【业务 3】创建新菜品
     *
     * @param dish 要创建的菜品对象
     * @return 创建后的菜品（包含自动生成的 ID）
     *
     * 【业务规则】
     * - 价格不能为负数
     * - （可选）菜品名称不能重复
     * - （可选）描述长度限制
     *
     * 类比：研发新菜，先检查食材是否合格，再入库
     */
    public Dish createNewDish(Dish dish) {
        // ==================== 业务校验 ====================
        // 价格不能为负数
        if (dish.getPrice() != null && dish.getPrice() < 0) {
            throw new IllegalArgumentException("菜品价格不能为负数！");
        }
        if(dish.getName() != null) {
            throw new IllegalArgumentException("菜品名称不能为空！");
        }

        // TODO: 可以在这里加更多业务逻辑
        // - 检查菜品名称是否已存在
        // - 检查价格是否合理（比如不能超过 10000）
        // - 记录操作日志

        // ==================== 保存到数据库 ====================
        return dishRepository.save(dish);
    }

    /**
     * 【业务 4】删除菜品
     *
     * @param id 要删除的菜品 ID
     *
     * 类比：这道菜下架了，从菜单里删掉
     *
     * TODO: 实际业务中可能需要：
     * - 检查这个菜品是否有订单关联
     * - 记录删除操作日志
     * - 软删除（标记为已删除，不是真的删）
     */
    public void deleteDish(Long id) {
        dishRepository.deleteById(id);
    }
}
