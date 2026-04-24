from fastapi import FastAPI
from database import engine, Base
import routers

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

# 到这里，入口文件就写完了。简单吧？
# 在命令行里，我们会使用 `uvicorn main:app --reload --port 8000` 来启动。
# 这里的 uvicorn 就是那个真正的“启动开关”，等价于 Java 里的 SpringApplication.run() 和内置的 Tomcat 服务器。
