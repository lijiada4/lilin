package com.p3r.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 全局异常处理。
 * <p>
 * 好处是 Controller 里不用再写一堆 try-catch，业务代码只管抛异常，
 * 统一在这里转成前端认识的 R 格式。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 业务异常：错误信息是我们自己写的，可以直接给用户看
     */
    @ExceptionHandler(BizException.class)
    public R handleBizException(BizException e) {
        log.warn("业务异常：{}", e.getMessage());
        return R.error(e.getCode(), e.getMessage());
    }

    /**
     * 参数校验失败：DTO 上的 @NotBlank / @Size 等注解没通过时抛这个。
     * 这里只取第一条错误返回，前端一次只提示一条。
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R handleValidException(MethodArgumentNotValidException e) {
        FieldError fieldError = e.getBindingResult().getFieldError();
        String msg = fieldError != null ? fieldError.getDefaultMessage() : "参数校验失败";
        log.warn("参数校验失败：{}", msg);
        return R.error(msg);
    }

    /**
     * 兜底：其它没预料到的异常。
     * <p>
     * 注意这里**不能**把 e.getMessage() 返回给前端——那可能包含
     * SQL 语句、表名、文件路径之类的内部信息。堆栈打到日志里自己看就行。
     */
    @ExceptionHandler(Exception.class)
    public R handleException(Exception e) {
        log.error("系统异常", e);
        return R.error("服务器开小差了，请稍后再试");
    }

}
