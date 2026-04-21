package com.asd.queue.utils;

import lombok.Data;

import java.util.ArrayList;

/**
 * HTTP结果封装
 *
 * @author zhanqi
 * @since 2020-07-15
 */
@Data
public class HttpResult<T> {

    private int code = 200;
    private String message;
    private T data;

    public static <T> HttpResult<T> error() {
        return error(HttpStatus.SC_INTERNAL_SERVER_ERROR, "未知异常，请联系管理员");
    }

    public static <T> HttpResult<T> error(String msg) {
        return error(HttpStatus.SC_INTERNAL_SERVER_ERROR, msg);
    }

    public static <T> HttpResult<T> error(int code, String msg) {
        HttpResult r = new HttpResult();
        r.setCode(code);
        r.setMessage(msg);
        return r;
    }

    public static <T> HttpResult<T> ok(String msg) {
        HttpResult r = new HttpResult();
        r.setMessage(msg);
        r.setData(new ArrayList<>());
        return r;
    }

    public static <T> HttpResult<T> ok(T data) {
        HttpResult r = new HttpResult();
        r.setMessage("");
        r.setData(data);
        return r;
    }
    public static <T> HttpResult<T> ok(String msg,T data) {
        HttpResult r = new HttpResult();
        r.setMessage(msg);
        r.setData(data);
        return r;
    }

    /**
     * 返回值
     * @param msg
     * @param code
     * @param data
     * @param <T>
     * @return
     */
    public static <T> HttpResult<T> back(String msg,int code,T data) {
        HttpResult r = new HttpResult();
        r.setMessage(msg);
        r.setCode(code);
        r.setData(data);
        return r;
    }

    /**
     * 返回值
     * @param msg
     * @param code
     * @param data
     * @param <T>
     * @return
     */
    public static <T> HttpResult<T> back(String msg,boolean code,T data) {
        HttpResult r = new HttpResult();
        r.setMessage(msg);
        r.setCode(code?0:1);
        r.setData(data);
        return r;
    }

    public static <T> HttpResult<T> ok() {
        return new HttpResult();
    }


}
