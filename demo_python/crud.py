from sqlalchemy.orm import Session
import models
import schemas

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
    # 1. 拿前端传来的 JSON 数据 (dish)，实例化一个对应的“数据库实体模型” (models.Dish)
    db_dish = models.Dish(name=dish.name, price=dish.price, description=dish.description)
    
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
