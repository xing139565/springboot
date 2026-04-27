from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from typing import List

import crud
import schemas
from database import SessionLocal

# ========================
# 💁 前台接待员 (Router / Controller)
# ========================
# 对标 Java: com.example.demo.controller.DishController
# 给员工穿上前台接待的制服 (在 FastAPI 里叫 APIRouter，在 Spring 里叫 @RestController)
# 接收客人的 HTTP 点单请求，把单子传给后厨主厨 (调用 crud.py)

router = APIRouter(
    prefix="/api/dishes", # 这就是大门上挂的牌子，对标 Java: @RequestMapping("/api/dishes")
    tags=["Dishes"]
)

# 【核心概念：依赖注入 (Dependency Injection)】
# 这是一个依赖项，用于在每次请求时给前台发一把“冷库钥匙”
# 这里的 Depends 就对标 Java里的 @Autowired
def get_db():
    db = SessionLocal() # 拿到一把新钥匙
    try:
        yield db # 把钥匙借给当前正在处理请求的前台接待员
    finally:
        db.close() # 前台接待完客人，不管成功失败，都必须把钥匙还回去！

# 接待员：客人说“我要看菜单” (GET请求)
# 对标 Java: @GetMapping
# response_model: 告诉框架，我要端给客人的盘子长啥样。框架会自动把数据库里捞出来的大鱼大肉，按 schemas.DishResponse 的要求摆盘好，变成 JSON。
@router.get("/", response_model=List[schemas.DishResponse])
def read_all_dishes(db: Session = Depends(get_db)):
    # db: Session = Depends(get_db) -> 这就是依赖注入，自动给这个函数安排一个带着钥匙的仓管员 (db)
    # 接待员不炒菜，直接找主厨拿所有的菜
    return crud.get_all_dishes(db)

# 接待员：客人点了一个具体的菜 (GET by id)
# 对标 Java: @GetMapping("/{id}")
@router.get("/{dish_id}", response_model=schemas.DishResponse)
def read_dish(dish_id: int, db: Session = Depends(get_db)):
    dish = crud.get_dish_by_id(db, dish_id)
    if dish is None:
        # 如果主厨说没这道菜，前台就要给客人道个歉，返回 HTTP 404
        # 对标 Java: ResponseEntity.notFound().build()
        raise HTTPException(status_code=404, detail="哎呀，没找到这道菜！")
    return dish

# 店长/大堂经理：新增一道新菜 (POST请求)
# 对标 Java: @PostMapping
@router.post("/", response_model=schemas.DishResponse)
def create_dish(dish: schemas.DishCreate, db: Session = Depends(get_db)):
    # 前台接待员接到了一个叫 dish 的 JSON 数据
    # 然后全部丢给主厨去处理
    return crud.create_dish(db=db, dish=dish)

# 店长/大堂经理：下架某道菜 (DELETE请求)
# 对标 Java: @DeleteMapping("/{id}")
@router.delete("/{dish_id}")
def delete_dish(dish_id: int, db: Session = Depends(get_db)):
    success = crud.delete_dish(db, dish_id)
    if not success:
        raise HTTPException(status_code=404, detail="没找到这道菜，无法下架！")
    return {"message": "这道菜已经从菜单上划掉了！"}

# 【接口 5】更新菜品 (PUT请求)
# 对标 Java: @PutMapping("/{id}")
@router.put("/{dish_id}", response_model=schemas.DishResponse)
def update_dish(dish_id: int, dish: schemas.DishCreate, db: Session = Depends(get_db)):
    return crud.update_dish(db=db, dish_id=dish_id, dish=dish)

# 【接口 6】搜索菜品
# 对标 Java: @GetMapping("/search")
@router.get("/search/", response_model=List[schemas.DishResponse])
def search_dishes(keyword: str, db: Session = Depends(get_db)):
    return crud.search_dishes_by_name(db, keyword)

# 【接口 7】按价格筛选菜品
# 对标 Java: @GetMapping("/price-less-than")
@router.get("/price-less-than/", response_model=List[schemas.DishResponse])
def get_dishes_by_price_less_than(maxPrice: float, db: Session = Depends(get_db)):
    return crud.get_dishes_by_price_less_than(db, maxPrice)

# 【接口 8】按价格排序的菜品
# 对标 Java: @GetMapping("/sorted-by-price")
@router.get("/sorted-by-price/", response_model=List[schemas.DishResponse])
def get_all_dishes_sorted_by_price(db: Session = Depends(get_db)):
    return crud.get_all_dishes_sorted_by_price(db)

# 【接口 9】分页查询菜品
# 对标 Java: @GetMapping("/page")
@router.get("/page/", response_model=List[schemas.DishResponse])
def get_dishes_by_page(page: int = 0, size: int = 10, db: Session = Depends(get_db)):
    return crud.get_dishes_by_page(db, page, size)

# ==================== 使用 DTO 和 VO 的示例接口 ====================

def convert_to_vo(dish) -> schemas.DishVO:
    """内部辅助方法：将数据库模型转换为 VO，补充额外字段"""
    is_special = (dish.name == "鱼香肉丝")
    
    if dish.price < 30:
        price_range = "实惠"
    elif dish.price < 50:
        price_range = "中等"
    else:
        price_range = "较贵"
        
    # Pydantic 提供了一个直接从 ORM 对象构建的方法 from_orm / model_validate
    # 这里为了手动加上字段，我们可以将 ORM 转化为 dict 然后添加
    dish_dict = {
        "id": dish.id,
        "name": dish.name,
        "price": dish.price,
        "description": dish.description,
        "is_today_special": is_special,
        "price_range": price_range
    }
    return schemas.DishVO(**dish_dict)

# 【接口 10】使用 DTO 创建菜品
# 其实在 Python 里面，我们在 create_dish 中使用的 schemas.DishCreate 本身就是 DTO
@router.post("/with-dto/", response_model=schemas.DishVO)
def create_dish_with_dto(dto: schemas.DishCreate, db: Session = Depends(get_db)):
    # 接收 DTO，存入数据库，返回 VO
    saved_dish = crud.create_dish(db=db, dish=dto)
    return convert_to_vo(saved_dish)

# 【接口 11】获取所有菜品（使用 VO）
@router.get("/with-vo/", response_model=List[schemas.DishVO])
def get_all_dishes_with_vo(db: Session = Depends(get_db)):
    dishes = crud.get_all_dishes(db)
    return [convert_to_vo(d) for d in dishes]

# 【接口 12】获取单个菜品（使用 VO）
@router.get("/with-vo/{dish_id}", response_model=schemas.DishVO)
def get_dish_by_id_with_vo(dish_id: int, db: Session = Depends(get_db)):
    dish = crud.get_dish_by_id(db, dish_id)
    if not dish:
        raise HTTPException(status_code=404, detail="哎呀，没找到这道菜！")
    return convert_to_vo(dish)
