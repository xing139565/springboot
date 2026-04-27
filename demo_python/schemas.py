from pydantic import BaseModel, Field
from typing import Optional

# ========================
# 📦 数据传输模型 (Schema / Pydantic)
# ========================
# Python 的好习惯：把“存进数据库里的格式(Model)”和“前后端接口传输的格式(Schema)”拆开。
# 对标前端：这里相当于 TypeScript 里的 Interface / Type 定义。
# 它的超能力是：自动帮你校验前端传过来的 JSON 数据格式对不对，不对直接报错拦截（比如少传了必填项，或者把数字填成了字符串）。

# 1. 客户点单专用的点菜单（前端传给后端时用的模型，比如创建新菜品，不需要传 id，因为id是后台生成的）
class DishCreate(BaseModel):
    # Field可以用来加校验规则，比如名称必须在 1-50 个字符之间
    name: str = Field(..., title="菜品名称", description="例如：宫保鸡丁", max_length=50)
    price: float = Field(..., gt=0, title="价格", description="价格必须大于0")
    description: Optional[str] = None # 可以不传（Optional）

# 2. 厨房做完端给客户的托盘（后端返回给前端时用的模型，必须包含数据库里生成的唯一编号 id）
class DishResponse(DishCreate):
    id: int

    class Config:
        # 这个魔法配置让 Pydantic 能够看懂 SQLAlchemy 的数据库模型 (models.Dish)
        # 直接把数据库查出来的对象，自动转换成前端需要的这套 JSON 格式
        from_attributes = True

# 3. 专门用于前端展示的视图对象 (VO)
# 对标 Java 的 com.example.demo.vo.DishVO
class DishVO(DishResponse):
    is_today_special: bool = Field(False, description="是否是今日特价菜")
    price_range: str = Field(..., description="价格区间（实惠/中等/较贵）")

    class Config:
        from_attributes = True
