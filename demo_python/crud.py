from sqlalchemy.orm import Session
import models
import schemas
from exceptions import IllegalArgumentException

# ========================
# 🧑‍🍳 餐厅主厨 + 仓管员合体 (CRUD 操作)
# ========================
# 对标 Java: 这里相当于把 DishService.java (主厨) 和 DishRepository.java (仓管员) 放在了一起
# 因为 Python 提倡"简单胜于复杂"，在不那么庞大的项目里，通常直接用一个 crud.py 来封装所有针对某张表的增删改查(CRUD)动作。

def get_all_dishes(db: Session):
    """
    主厨：去冷库把所有菜都拿出来 
    (对标 Java: dishRepository.findAll())
    """
    # db.query(models.Dish) 就是告诉数据库：我要查询 dishes 表
    # .all() 就是不带条件，全部拿走
    return db.query(models.Dish).all()

def get_dish_by_id(db: Session, dish_id: int):
    """
    主厨：根据客人的点单编号，做那道特定的菜 
    (对标 Java: dishRepository.findById(id))
    """
    # .filter() 就相当于 SQL 里的 WHERE 语句
    # .first() 就是只拿符合条件的第一条记录（因为 id 是唯一的，所以拿第一条就行）
    return db.query(models.Dish).filter(models.Dish.id == dish_id).first()

def create_dish(db: Session, dish: schemas.DishCreate):
    """
    主厨：研发新菜，让仓管员存到数据库里 
    (对标 Java: dishRepository.save(dish))
    """
    # ==================== 业务校验 ====================
    if dish.price < 0:
        raise IllegalArgumentException("菜品价格不能为负数！")
    if not dish.name or not dish.name.strip():
        raise IllegalArgumentException("菜品名称不能为空！")

    # 1. 拿前端传来的 JSON 数据 (dish)，实例化一个对应的“数据库实体模型” (models.Dish)
    db_dish = models.Dish(
        name=dish.name, 
        price=dish.price, 
        description=dish.description,
        cost_price=dish.price * 0.6, # 对标 Java，默认成本为售价的60%
        kitchen_note=""              # 对标 Java，默认无备注
    )
    
    # 2. 告诉数据库：这是新菜，先放到暂存区
    db.add(db_dish)
    
    # 3. 告诉数据库：确实弄好了，真正写进硬盘吧！(Commit / 提交)
    db.commit()
    
    # 4. 存进去之后，数据库自动给它分配了一个新 ID，我们刷新一下，把这个带有 ID 的完整对象拿回来
    db.refresh(db_dish)
    
    return db_dish

def delete_dish(db: Session, dish_id: int):
    """
    主厨：这道菜太难吃了，把它从菜单和数据库里撤销！ 
    (对标 Java: dishRepository.deleteById(id))
    """
    db_dish = get_dish_by_id(db, dish_id)
    if db_dish:
        db.delete(db_dish)
        db.commit()
        return True
    return False

def update_dish(db: Session, dish_id: int, dish: schemas.DishCreate):
    """
    主厨：修改菜品信息
    (对标 Java: dishService.updateDish)
    """
    db_dish = get_dish_by_id(db, dish_id)
    if not db_dish:
        raise IllegalArgumentException("菜品不存在！")
    
    if dish.price < 0:
        raise IllegalArgumentException("菜品价格不能为负数！")
    if not dish.name or not dish.name.strip():
        raise IllegalArgumentException("菜品名称不能为空！")

    db_dish.name = dish.name
    db_dish.price = dish.price
    db_dish.description = dish.description
    
    db.commit()
    db.refresh(db_dish)
    return db_dish

def search_dishes_by_name(db: Session, keyword: str):
    """按名称模糊搜索 (对标 Java: searchDishesByName)"""
    return db.query(models.Dish).filter(models.Dish.name.contains(keyword)).all()

def get_dishes_by_price_less_than(db: Session, max_price: float):
    """按价格上限筛选 (对标 Java: getDishesByPriceLessThan)"""
    return db.query(models.Dish).filter(models.Dish.price < max_price).all()

def get_all_dishes_sorted_by_price(db: Session):
    """按价格升序排序 (对标 Java: getAllDishesSortedByPrice)"""
    return db.query(models.Dish).order_by(models.Dish.price.asc()).all()

def get_dishes_by_page(db: Session, page: int = 0, size: int = 10):
    """分页查询 (对标 Java: getDishesByPage)"""
    # SQLAlchemy 的 offset 和 limit 对应 Java 的 Pageable
    # 注意：Java 的 Page 从 0 开始，所以这里也是 page * size
    dishes = db.query(models.Dish).order_by(models.Dish.id.asc()).offset(page * size).limit(size).all()
    # 为了简化，我们这里直接返回列表。真实的 Page 对象还包含 total_elements 等信息
    return dishes
