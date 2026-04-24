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
