package com.wiiii.pt.plugins.config.exception;

import com.wiiii.pt.plugins.common.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    //特定异常处理
    @ExceptionHandler(BankException.class)
    public ResultVO<String> handleEducateException(BankException e) {
        log.error(e.getMessage());
        return ResultVO.errorMsg(e.getMsg());
    }

    @ExceptionHandler(NullPointerException.class)
    public ResultVO<String> handleNullPointerException(NullPointerException e) {
        log.error("空指针异常", e);
        return ResultVO.errorMsg("服务端异常");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResultVO<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        //将错误信息返回给前台
        return ResultVO.errorMsg(Objects.requireNonNull(e.getBindingResult().getFieldError()).getDefaultMessage());
    }


    @ExceptionHandler(RedisConnectionFailureException.class)
    public ResultVO<String> handleRedisConnectionFailureException(RedisConnectionFailureException e) {
        log.error("Redis连接失败", e);
        return ResultVO.errorMsg("服务网络链路异常");
    }

    @ExceptionHandler(Exception.class)
    public ResultVO<String> exceptionHandler(Exception e) {
        log.error("异常：", e);
        return ResultVO.errorMsg(e.getMessage());
    }


}
