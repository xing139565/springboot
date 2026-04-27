import axios from 'axios';

// ========================
// 🚨 网络请求拦截器
// ========================
// 对标 Java: GlobalExceptionHandler
// 统一拦截后端的报错，并转换为前端的友好提示（比如 Alert弹窗）

const request = axios.create({
  baseURL: '/api', // 自动走 vite 代理到 http://127.0.0.1:8000/api
  timeout: 5000,
});

// 响应拦截器
request.interceptors.response.use(
  (response) => {
    // 成功收到数据，直接把 data 剥离出来返回给业务层
    return response.data;
  },
  (error) => {
    // 发生错误了，这里相当于 @ExceptionHandler
    if (error.response) {
      const status = error.response.status;
      const data = error.response.data;

      // 这里的 data.message 就是 Python/Java 后端返回的自定义错误信息
      if (status === 400) {
        alert(`❌ 业务报错: ${data.message || '参数异常'}`);
      } else if (status === 404) {
        alert(`🤔 找不到资源: ${data.detail || '未找到该对象'}`);
      } else {
        alert(`💥 系统异常: ${status}`);
      }
    } else {
      alert('📶 网络连接失败，请检查后端是否启动！');
    }
    return Promise.reject(error);
  }
);

export default request;
