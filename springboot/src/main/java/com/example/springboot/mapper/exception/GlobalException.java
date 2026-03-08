package com.example.springboot.mapper.exception;

import com.example.springboot.common.Result;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 全局异常处理器
 * 作用：统一捕获和处理项目中抛出的异常，避免异常直接暴露给前端，同时规范异常响应格式
 */
@ControllerAdvice
@ResponseBody // 统一返回JSON，不用每个方法加@ResponseBody
public class GlobalException {

    /**
     * 处理参数校验异常（@Valid校验失败）
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result validException(MethodArgumentNotValidException e) {
        // 获取@NotBlank/@NotNull注解的自定义提示信息（比如“商品名称不能为空”）
        String msg = e.getBindingResult().getFieldError().getDefaultMessage();
        return Result.error("400", msg); // 400表示参数错误，更规范
    }

    /**
     * 处理自定义业务异常(ServiceException)
     */
    @ExceptionHandler(ServiceException.class)
    public Result serviceException(ServiceException e) {
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理Service层抛的RuntimeException（业务逻辑异常）
     */
    @ExceptionHandler(RuntimeException.class)
    public Result runtimeException(RuntimeException e) {
        e.printStackTrace(); // 打印堆栈便于排查
        return Result.error("400", e.getMessage()); // 返回自定义提示，而非“系统错误”
    }

    /**
     * 处理所有未被捕获的异常（兜底）
     */
    @ExceptionHandler(Exception.class)
    public Result globalException(Exception e) {
        e.printStackTrace();
        return Result.error("500", "系统错误");
    }
}