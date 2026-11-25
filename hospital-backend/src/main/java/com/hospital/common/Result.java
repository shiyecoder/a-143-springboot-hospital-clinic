package com.hospital.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 统一响应结果封装类
 * <p>
 * 所有后端接口统一使用该类作为返回值，包含：
 * - code：状态码（200 表示成功，其他表示失败）
 * - message：提示信息
 * - data：响应数据
 * </p>
 * <p>
 * 使用泛型 T 支持不同类型的响应数据。
 * </p>
 *
 * @param <T> 响应数据的类型
 * @author hospital
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 状态码：200 表示成功 */
    private int code;

    /** 提示信息 */
    private String message;

    /** 响应数据 */
    private T data;

    /**
     * 成功响应（无数据）
     *
     * @param <T> 数据类型
     * @return 成功的 Result 对象
     */
    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    /**
     * 成功响应（携带数据）
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return 成功的 Result 对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 成功响应（自定义提示信息 + 携带数据）
     *
     * @param message 自定义提示信息
     * @param data    响应数据
     * @param <T>     数据类型
     * @return 成功的 Result 对象
     */
    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data);
    }

    /**
     * 失败响应（自定义错误信息，默认状态码 500）
     *
     * @param message 错误提示信息
     * @param <T>     数据类型
     * @return 失败的 Result 对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 失败响应（自定义状态码 + 错误信息）
     *
     * @param code    自定义状态码
     * @param message 错误提示信息
     * @param <T>     数据类型
     * @return 失败的 Result 对象
     */
    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }
}
