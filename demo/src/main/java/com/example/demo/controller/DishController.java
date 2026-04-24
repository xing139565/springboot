package com.example.demo.controller;

import com.example.demo.dto.DishDTO;
import com.example.demo.entity.Dish;
import com.example.demo.service.DishService;
import com.example.demo.util.DishConverter;
import com.example.demo.vo.DishVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * ==================================
 * 💁 控制层 (Controller) - DishController
 * ==================================
 *
 * 【核心作用】
 * 接收前端的 HTTP 请求，返回 HTTP 响应
 * 是前后端交互的"大门"
 *
 * 【类比餐厅】
 * 这就是"前台接待员"
 * - 客人（前端）进来，接待员接待
 * - 接待员把单子给后厨（Service）
 * - 后厨做好了，接待员端给客人
 *
 * 【前端类比】
 * 后端的 API 接口文档，前端直接调用的就是这里
 *
 * 【重要原则】
 * Controller 只负责接待！不做业务！业务都在 Service 里！
 */
@RestController  // ← 告诉 Spring：这是一个 REST API 控制器
@RequestMapping("/api/dishes")  // ← 所有接口都以 /api/dishes 开头
public class DishController {

    /**
     * 【依赖注入】
     * 让 Spring 自动把 DishService 注入进来
     * 类比：接待员需要和主厨配合
     */
    @Autowired
    private DishService dishService;

    /**
     * 【接口 1】获取所有菜品
     *
     * HTTP: GET /api/dishes
     *
     * 前端调用：
     * axios.get('/api/dishes')
     *
     * 流程：
     * 1. 接收 GET 请求
     * 2. 调用 Service 拿数据
     * 3. 自动把 List<Dish> 转成 JSON 返回
     *
     * 类比：客人说"给我看菜单"，接待员拿菜单给客人
     */
    @GetMapping
    public List<Dish> getAllDishes() {
        return dishService.getAllDishes();
    }

    /**
     * 【接口 2】根据 ID 获取单个菜品
     *
     * HTTP: GET /api/dishes/{id}
     * 示例: GET /api/dishes/3
     *
     * 前端调用：
     * axios.get('/api/dishes/3')
     *
     * @param id 路径参数：菜品 ID
     * @return ResponseEntity - 找到返回 200 + 数据，找不到返回 404
     *
     * 类比：客人说"给我来 3 号菜"
     */
    @GetMapping("/{id}")
    public ResponseEntity<Dish> getDishById(@PathVariable Long id) {
        // @PathVariable：从 URL 路径中取出 id 参数
        Optional<Dish> dish = dishService.getDishById(id);

        // 如果找到，返回 200 OK + 菜品数据
        // 如果找不到，返回 404 Not Found
        return dish.map(ResponseEntity::ok)
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * 【接口 3】创建新菜品
     *
     * HTTP: POST /api/dishes
     *
     * 前端调用：
     * axios.post('/api/dishes', {
     *   name: "宫保鸡丁",
     *   price: 32.0,
     *   description: "香辣可口"
     * })
     *
     * @param dish 请求体：JSON 自动转成 Dish 对象
     * @return 创建后的菜品（包含自动生成的 ID）
     *
     * 类比：店长说"加一道新菜"
     */
    @PostMapping
    public Dish createDish(@RequestBody Dish dish) {
        // @RequestBody：把请求体的 JSON 自动转成 Dish 对象
        // Controller 只负责接单，不做菜！
        // 所有业务逻辑（价格校验等）都在 Service 里
        return dishService.createNewDish(dish);
    }

    /**
     * 【接口 4】删除菜品
     *
     * HTTP: DELETE /api/dishes/{id}
     * 示例: DELETE /api/dishes/3
     *
     * 前端调用：
     * axios.delete('/api/dishes/3')
     *
     * @param id 要删除的菜品 ID
     * @return 204 No Content（成功但无返回数据）
     *
     * 类比：店长说"把 3 号菜下架"
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDish(@PathVariable Long id) {
        dishService.deleteDish(id);
        // 204 No Content：删除成功，没有返回数据
        return ResponseEntity.noContent().build();
    }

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

    /**
     * 【接口 6】搜索菜品
     *
     * HTTP: GET /api/dishes/search?keyword=鱼香
     *
     * 前端调用：
     * axios.get('/api/dishes/search?keyword=鱼香')
     */
    @GetMapping("/search")
    public List<Dish> searchDishes(@RequestParam String keyword) {
        return dishService.searchDishesByName(keyword);
    }

    /**
     * 【接口 7】按价格筛选菜品
     *
     * HTTP: GET /api/dishes/price-less-than?maxPrice=30
     *
     * 前端调用：
     * axios.get('/api/dishes/price-less-than?maxPrice=30')
     */
    @GetMapping("/price-less-than")
    public List<Dish> getDishesByPriceLessThan(@RequestParam Double maxPrice) {
        return dishService.getDishesByPriceLessThan(maxPrice);
    }

    /**
     * 【接口 8】按价格排序的菜品
     *
     * HTTP: GET /api/dishes/sorted-by-price
     *
     * 前端调用：
     * axios.get('/api/dishes/sorted-by-price')
     */
    @GetMapping("/sorted-by-price")
    public List<Dish> getAllDishesSortedByPrice() {
        return dishService.getAllDishesSortedByPrice();
    }

    /**
     * 【接口 9】分页查询菜品
     *
     * HTTP: GET /api/dishes/page?page=0&size=10
     *
     * 前端调用：
     * axios.get('/api/dishes/page?page=0&size=10')
     */
    @GetMapping("/page")
    public Page<Dish> getDishesByPage(
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size
    ) {
        return dishService.getDishesByPage(page, size);
    }

    // ==================== 使用 DTO 和 VO 的示例接口 ====================

    /**
     * 【接口 10】使用 DTO 创建菜品
     *
     * HTTP: POST /api/dishes/with-dto
     *
     * 前端调用：
     * axios.post('/api/dishes/with-dto', {
     *   name: "宫保鸡丁",
     *   price: 32.0,
     *   description: "香辣可口"
     * })
     *
     * 【好处】
     * - DTO 有校验注解，会自动检查数据
     * - 前端不能传 id，防止被篡改
     */
    @PostMapping("/with-dto")
    public DishVO createDishWithDTO(@RequestBody DishDTO dto) {
        // 1. DTO → Entity
        Dish dish = DishConverter.toEntity(dto);
        // 2. 保存到数据库
        Dish savedDish = dishService.createNewDish(dish);
        // 3. Entity → VO，返回给前端
        return DishConverter.toVO(savedDish);
    }

    /**
     * 【接口 11】获取所有菜品（使用 VO）
     *
     * HTTP: GET /api/dishes/with-vo
     *
     * 【返回数据示例】
     * {
     *   "id": 1,
     *   "name": "鱼香肉丝",
     *   "price": 28.0,
     *   "description": "酸甜口味，下饭神器",
     *   "isTodaySpecial": true,  // ← 额外字段！
     *   "priceRange": "实惠"     // ← 额外字段！
     * }
     */
    @GetMapping("/with-vo")
    public List<DishVO> getAllDishesWithVO() {
        List<Dish> dishes = dishService.getAllDishes();
        // 把 List<Dish> 转换成 List<DishVO>
        return dishes.stream()
                     .map(DishConverter::toVO)
                     .collect(Collectors.toList());
    }

    /**
     * 【接口 12】获取单个菜品（使用 VO）
     *
     * HTTP: GET /api/dishes/with-vo/{id}
     */
    @GetMapping("/with-vo/{id}")
    public ResponseEntity<DishVO> getDishByIdWithVO(@PathVariable Long id) {
        Optional<Dish> dish = dishService.getDishById(id);
        // Entity → VO
        return dish.map(d -> ResponseEntity.ok(DishConverter.toVO(d)))
                   .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
