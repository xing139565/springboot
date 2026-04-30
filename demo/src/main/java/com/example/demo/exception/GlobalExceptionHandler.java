package com.example.demo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * ======================================
 * 🚨 全局异常处理 - GlobalExceptionHandler
 * ======================================
 *
 * 【核心作用】
 * 统一处理系统中抛出的异常，返回友好的错误信息给前端
 *
 * 【类比餐厅】
 * 这就是"投诉处理专员"
 * - 客人抱怨（异常）时，不是让前台胡乱回复
 * - 而是由专门的人来处理，给出标准的回复
 *
 * 【为什么需要】
 * 没有它时：Spring 返回通用的 500 错误
 * {
 *   "timestamp": "...",
 *   "status": 500,
 *   "error": "Internal Server Error",
 *   "path": "/api/dishes"
 * }
 *
 * 有了它时：返回具体的中文错误信息
 * {
 *   "status": 400,
 *   "message": "菜品价格不能为负数！"
 * }
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 【处理非法参数异常】
     *
     * 当 Service 抛出 IllegalArgumentException 时，这里会捕获
     *
     * @param e 异常对象，包含错误信息
     * @return 统一的错误响应格式
     *
     * 示例场景：
     * - 价格为负数
     * - 必填字段为空
     * - 参数格式不对
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException e) {
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            e.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(org.springframework.dao.DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(org.springframework.dao.DataIntegrityViolationException e) {
        String niceMessage = "对不起，这个分类名称已经存在啦，请换个名字！";
        ErrorResponse error = new ErrorResponse(
            HttpStatus.BAD_REQUEST.value(),
            niceMessage
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(CustomException.class)
    public ResponseEntity<ErrorResponse> handleCustomException(CustomException e) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                e.getMessage()
        );
        return new ResponseEntity<>(error, HttpStatus.BAD_REQUEST);
    }
}

/**
 * 【统一错误响应格式】
 *
 * 前端收到的 JSON 格式：
 * {
 *   "status": 400,
 *   "message": "菜品价格不能为负数！"
 * }
 */
class ErrorResponse {
    private int status;
    private String message;

    public ErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public String getMessage() {
        return message;
    }
}