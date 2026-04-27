from fastapi import FastAPI, Request
from fastapi.responses import JSONResponse
from database import engine, Base, SessionLocal
import routers
import models
from exceptions import IllegalArgumentException

# ========================
# 🚀 整个项目的启动入口 (Entry Point)
# ========================
# 对标 Java: DemoApplication.java 和 @SpringBootApplication

# 1. 开工前的一声令下：建表！
# 它是让 SQLAlchemy 在数据库里自动建表。
# 对标 Java application.properties 里的 `spring.jpa.hibernate.ddl-auto=update`
# 如果数据库里还没有 dishes 这张表，它会帮你瞬间建好。
Base.metadata.create_all(bind=engine)

# 2. 初始化 FastAPI 框架应用对象
# 这就对标整个 Spring Boot 引擎实体！
app = FastAPI(
    title="我的餐厅菜单系统 (Python 版)",
    description="这是一个用来对比学习 Spring Boot 和 Python FastAPI 的示例项目！"
)

# 3. 告诉主程序：“去把前台接待员（router）拉过来上班！”
# 对标 Spring Boot 的“组件扫描”(Component Scan) ，Spring会自动发现 @Controller，
# 而在 Python/FastAPI 里，我们需要显式地 include 进来。
app.include_router(routers.router)

# 4. 全局异常处理
# 对标 Java 的 @RestControllerAdvice 和 @ExceptionHandler
@app.exception_handler(IllegalArgumentException)
async def illegal_argument_exception_handler(request: Request, exc: IllegalArgumentException):
    return JSONResponse(
        status_code=400,
        content={"status": 400, "message": exc.message},
    )

# 5. 启动时初始化数据
# 对标 Java 的 CommandLineRunner / DataInitializer
@app.on_event("startup")
def init_data():
    db = SessionLocal()
    try:
        # 如果数据库是空的，才添加初始数据
        if db.query(models.Dish).count() == 0:
            initial_dishes = [
                models.Dish(name="宫保鸡丁", price=32.0, description="经典川菜，香辣可口", cost_price=14.0, kitchen_note="花生要最后放"),
                models.Dish(name="鱼香肉丝", price=28.0, description="酸甜口味，下饭神器", cost_price=12.0, kitchen_note="肉丝要切细"),
                models.Dish(name="麻婆豆腐", price=26.0, description="麻辣鲜香，豆腐嫩滑", cost_price=10.0, kitchen_note="豆腐要嫩"),
                models.Dish(name="糖醋排骨", price=38.0, description="酸甜适中，排骨入味", cost_price=16.0, kitchen_note="排骨要先焯水"),
                models.Dish(name="水煮鱼", price=48.0, description="鲜嫩鱼片，麻辣过瘾", cost_price=20.0, kitchen_note="鱼片要上浆")
            ]
            db.add_all(initial_dishes)
            db.commit()
            print("✅ 初始菜品数据已添加！")
    finally:
        db.close()

# 到这里，入口文件就写完了。简单吧？
# 在命令行里，我们会使用 `uvicorn main:app --reload --port 8000` 来启动。
# 这里的 uvicorn 就是那个真正的“启动开关”，等价于 Java 里的 SpringApplication.run() 和内置的 Tomcat 服务器。
