package com.eaiplat.process.http;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpRequestBase;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * HTTP 客户端工具类
 * 
 * 基于 Apache HttpClient 封装，提供简洁的 GET/POST 请求方法
 * 
 * 对应 eai-plat 中的 HTTP 调用能力，支持：
 * - GET 请求（可选带请求头）
 * - POST 请求（JSON 格式请求体，可选带请求头）
 */
public class HttpClient {

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(HttpClient.class);

    /**
     * GET 请求
     * 
     * @param url 请求地址
     * @return 响应结果 Map（包含 statusCode、body、success 等）
     */
    public static Map<String, Object> get(String url) {
        return executeRequest(new HttpGet(url), null);
    }

    /**
     * GET 请求（带请求头）
     * 
     * @param url     请求地址
     * @param headers 请求头 Map
     * @return 响应结果 Map
     */
    public static Map<String, Object> get(String url, Map<String, String> headers) {
        HttpGet httpGet = new HttpGet(url);
        if (headers != null) {
            headers.forEach(httpGet::setHeader);
        }
        return executeRequest(httpGet, null);
    }

    /**
     * POST 请求（JSON 格式）
     * 
     * @param url  请求地址
     * @param body JSON 请求体
     * @return 响应结果 Map
     */
    public static Map<String, Object> post(String url, String body) {
        HttpPost httpPost = new HttpPost(url);
        // 设置 JSON 格式的请求体
        httpPost.setEntity(new StringEntity(body, ContentType.APPLICATION_JSON));
        return executeRequest(httpPost, null);
    }

    /**
     * POST 请求（带请求头）
     * 
     * @param url     请求地址
     * @param body    JSON 请求体
     * @param headers 请求头 Map
     * @return 响应结果 Map
     */
    public static Map<String, Object> post(String url, String body, Map<String, String> headers) {
        HttpPost httpPost = new HttpPost(url);
        httpPost.setEntity(new StringEntity(body, ContentType.APPLICATION_JSON));
        if (headers != null) {
            headers.forEach(httpPost::setHeader);
        }
        return executeRequest(httpPost, null);
    }

    /**
     * 执行 HTTP 请求（内部方法）
     * 
     * @param request HTTP 请求对象
     * @param params  请求参数（暂未使用，预留扩展）
     * @return 响应结果 Map
     */
    private static Map<String, Object> executeRequest(HttpRequestBase request, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        // 使用 try-with-resources 自动关闭资源
        try (CloseableHttpClient httpClient = HttpClients.createDefault();
             CloseableHttpResponse response = httpClient.execute(request)) {
            
            // 获取 HTTP 状态码
            int statusCode = response.getStatusLine().getStatusCode();
            result.put("statusCode", statusCode);
            
            // 读取响应体
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                String responseBody = EntityUtils.toString(entity, StandardCharsets.UTF_8);
                result.put("body", responseBody);
                
                // 判断请求是否成功（2xx 状态码）
                if (statusCode >= 200 && statusCode < 300) {
                    result.put("success", true);
                } else {
                    result.put("success", false);
                    result.put("error", responseBody);
                }
            }
            
        } catch (Exception e) {
            // 请求失败：记录日志并返回错误信息
            LOGGER.error("HTTP request failed: {}", request.getURI(), e);
            result.put("success", false);
            result.put("statusCode", -1);
            result.put("error", e.getMessage());
        }
        
        return result;
    }
}