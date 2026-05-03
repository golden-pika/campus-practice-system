package com.hnkj.campuspracticesystem.common;

import java.io.Serializable;

/**
 * <p>
 * 统一返回结果封装类 (已移除 Lombok，纯手动实现)
 * </p>
 *
 * @author YourName
 * @since 2026-03-12
 */
// 删除了 @Data 和 @Accessors(chain = true) 注解
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 状态码: 200成功, 500失败, 401未授权等
     */
    private Integer code;

    /**
     * 提示信息
     */
    private String msg;

    /**
     * 返回数据
     */
    private T data;

    // --- 构造函数 ---
    public Result() {
    }

    // --- Getter 和 Setter 方法 (手动实现) ---

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMsg() {
        return msg;
    }

    public void setMsg(String msg) {
        this.msg = msg;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    // ⚠️ 注意：因为移除了 @Accessors(chain = true)，链式调用 (obj.setCode().setMsg()) 将不再支持。
    // 但你的静态工厂方法内部是通过单独调用 setter 实现的，所以不受影响，功能完全正常。

    // --- 静态工厂方法 (保持不变) ---

    /**
     * 成功返回 (无数据)
     */
    public static <T> Result<T> ok() {
        return restResult(200, "操作成功", null);
    }

    /**
     * 成功返回 (带数据)
     */
    public static <T> Result<T> ok(T data) {
        return restResult(200, "操作成功", data);
    }

    /**
     * 成功返回 (带数据和自定义消息)
     */
    public static <T> Result<T> ok(String msg, T data) {
        return restResult(200, msg, data);
    }

    /**
     * 失败返回 (默认500)
     */
    public static <T> Result<T> fail() {
        return restResult(500, "操作失败", null);
    }

    /**
     * 失败返回 (带自定义消息)
     */
    public static <T> Result<T> fail(String msg) {
        return restResult(500, msg, null);
    }

    /**
     * 失败返回 (带状态码和消息)
     */
    public static <T> Result<T> fail(Integer code, String msg) {
        return restResult(code, msg, null);
    }

    /**
     * 核心构造方法
     */
    private static <T> Result<T> restResult(Integer code, String msg, T data) {
        Result<T> apiResult = new Result<>();
        // 这里调用的是上面手动写的 setter，完全兼容
        apiResult.setCode(code);
        apiResult.setMsg(msg);
        apiResult.setData(data);
        return apiResult;
    }
}