package com.wiiii.pt.plugins.common;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.regex.Matcher;

@Data
@AllArgsConstructor
public class ResultVO<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = -2926945241441445826L;

    /**
     * 成功状态码
     */
    private final static int SUCCESS = 0;
    /**
     * 失败状态码
     */
    private final static int FAIL = -1;
    /**
     * 默认失败信息
     */
    private final static String FAIL_MSG = "fail";
    /**
     * 默认成功信息
     */
    private final static String SUCCESS_MSG = "success";

    /**
     * 状态码
     */
    private Integer code;

    /**
     * 信息
     */
    private String msg;

    /**
     * 数据
     */
    private T data;


    public static <T> ResultVO<T> success() {
        return new ResultVO<>(SUCCESS, SUCCESS_MSG, null);
    }

    public static <T> ResultVO<T> success(T t) {
        return new ResultVO<>(SUCCESS, SUCCESS_MSG, t);
    }

    public static <T> ResultVO<T> successMsg(String msg, Object... args) {
        String format = format(msg, args);
        return new ResultVO<>(SUCCESS, format, null);
    }

    public static <T> ResultVO<T> success(String msg, T t) {
        return new ResultVO<>(SUCCESS, msg, t);
    }


    public static <T> ResultVO<T> error(T t) {
        return new ResultVO<>(FAIL, FAIL_MSG, t);
    }


    public static <T> ResultVO<T> error(String msg, T t) {
        return new ResultVO<>(FAIL, msg, t);
    }

    public static <T> ResultVO<T> errorNoData() {
        return new ResultVO<>(FAIL, FAIL_MSG, null);
    }

    public static <T> ResultVO<T> errorMsg(String msg, Object... args) {
        String format = format(msg, args);
        return new ResultVO<>(FAIL, format, null);
    }

    public static String format(String msg, Object... args) {
        if (args != null) {
            for (Object arg : args) {
                msg = msg.replaceFirst("\\{}", Matcher.quoteReplacement(arg.toString()));
            }
        }
        return msg;
    }


}
