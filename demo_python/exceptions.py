# ========================
# 🚨 异常处理定义 (Exceptions)
# ========================
# 对标 Java 的 Exception 定义，如 IllegalArgumentException

class IllegalArgumentException(Exception):
    """
    业务逻辑验证失败时抛出的自定义异常。
    对标 Java 的 IllegalArgumentException。
    """
    def __init__(self, message: str):
        self.message = message
        super().__init__(self.message)
