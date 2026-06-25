package com.eaiextend.bean;

import java.util.HashMap;
import java.util.Map;

/**
 * HTTP 请求结果封装
 */
public class HttpRequestResult {

    private int code;
    private String message;
    private Map<String, Object> data = new HashMap<>();

    public HttpRequestResult() {
    }

    public HttpRequestResult(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static HttpRequestResult success() {
        return new HttpRequestResult(200, "success");
    }

    public static HttpRequestResult success(Map<String, Object> data) {
        HttpRequestResult result = new HttpRequestResult(200, "success");
        result.setData(data);
        return result;
    }

    public static HttpRequestResult error(int code, String message) {
        return new HttpRequestResult(code, message);
    }

    public static HttpRequestResult error(String message) {
        return new HttpRequestResult(500, message);
    }

    public HttpRequestResult put(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public void setData(Map<String, Object> data) {
        this.data = data;
    }
}