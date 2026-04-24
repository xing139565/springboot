from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.ext.declarative import declarative_base

# 【冷库大门密码】
# 对标 Java: application.properties 里的 spring.datasource.* 配置
# 这里定义了如何连接到 PostgreSQL 数据库 (studyboot)
# 格式: postgresql://用户名:密码@主机地址:端口/数据库名
SQLALCHEMY_DATABASE_URL = "postgresql://postgres:root@localhost:5432/studyboot"

# 【建造一条通往冷库的高速公路】
# Engine 是底层引擎，负责真正和数据库说话
engine = create_engine(SQLALCHEMY_DATABASE_URL)

# 【冷库大门钥匙分配处】
# 每次来 HTTP 请求时，系统都要来这里领一把临时钥匙（Session）进去拿数据，用完就还回来（释放连接）
# 相当于你前端每次发请求，后端都会新建一个上下文来处理
SessionLocal = sessionmaker(autocommit=False, autoflush=False, bind=engine)

# 【所有数据模型的祖师爷】
# 在 Java JPA 里有 @Entity，在 Python SQLAlchemy 里，我们让所有的模型类继承这个 Base 类
# 这样框架一扫描，就能认出“哦！原来你是一个数据库模型！”
Base = declarative_base()
