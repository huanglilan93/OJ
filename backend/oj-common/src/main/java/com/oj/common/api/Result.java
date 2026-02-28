package com.oj.common.api;

import lombok.Data;

import java.io.Serializable;

/**
 * 全局统一 REST API 响应体结构包装
 *
 * @param <T> 泛型数据承载体
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 业务状态码 (200 代表成功，其他代表具体业务错误代码)
     */
    private Integer code;

    /**
     * 响应信息 (成功为 Success，失败则为具体错误提醒)
     */
    private String message;

    /**
     * 真正承载的业务数据体
     */
    private T data;

    protected Result() {
    }

    protected Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    /**
     * 快捷返回成功构建器
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "Success", null);
    }

    /**
     * 快捷返回带数据的成功构建器
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "Success", data);
    }

    /**
     * 快捷返回带数据与信息的成功构建器
     */
    public static <T> Result<T> success(T data, String msg) {
        return new Result<>(200, msg, data);
    }

    /**
     * 快捷返回失败构建器
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 自定义结构异常反馈器
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }
}
