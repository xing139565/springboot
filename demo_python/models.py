from sqlalchemy import Column, Integer, String, Float
from database import Base

# ========================
# 🥩 实体类 (Entity) - Dish模型
# ========================
# 对标 Java: com.example.demo.entity.Dish
# 继承 Base，宣告自己的“数据库表”身份
class Dish(Base):
    # 告诉框架，我在数据库里的表名叫什么（对标 Java的 @Table(name="dishes")）
    __tablename__ = "dishes"

    # 【主键 ID】菜品的编号，数据库自动生成
    # primary_key=True: 对标 Java的 @Id
    # index=True: 顺便建个索引，根据ID查菜品的时候像翻字典一样快
    id = Column(Integer, primary_key=True, index=True)

    # 【菜品名称】宫保鸡丁
    # nullable=False: 不能为空，对标 Java的 @Column(nullable = false)
    name = Column(String, nullable=False, index=True)

    # 【菜品价格】
    # Float 类型，对标 Java的 Double
    price = Column(Float, nullable=False)

    # 【菜品描述】经典川菜
    # nullable=True 允许为空
    description = Column(String, nullable=True)

    # 【进货成本】
    # nullable=False 不能为空。对标 Java 的 costPrice
    cost_price = Column(Float, nullable=False, default=0.0)

    # 【后厨备注】
    # nullable=True 允许为空。对标 Java 的 kitchenNote
    kitchen_note = Column(String, nullable=True, default="")
