package com.eaiplat.engine;

import com.eaiplat.process.ProcessRegistry;
import com.eaiplat.process.bean.DataSourceContainer;
import com.eaiplat.process.http.HttpClient;
import com.eaiplat.service.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * 平台核心对象 plat 的最小实现版本
 *
 * 用于在 Rhino 脚本中提供统一的 API：
 * - 服务调用：invokeService
 * - 数据库访问：invokeStrictSqlNoSplitPage / invokeStrictSql
 * - HTTP 调用：httpGet / httpPost / httpUtils
 * - 流程执行：executeProcess
 */
@Component
public class PlatObject {

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(PlatObject.class);

    /** 数据源容器，用于执行 SQL */
    @Autowired
    private DataSourceContainer dataSourceContainer;

    /** 当前请求参数（由 Controller 填充） */
    private Map<String, Object> requestParams = new HashMap<>();
    /** 会话数据（实验版，简单用 Map 保存） */
    private Map<String, Object> session = new HashMap<>();

    /**
     * 无参服务调用
     */
    public Object invokeService(String serviceCode) {
        return invokeService(serviceCode, null);
    }

    /**
     * 带参数服务调用，对应 eai-plat 中的 plat.invokeService
     */
    public Object invokeService(String serviceCode, Map<String, Object> params) {
        LOGGER.info("Calling service: {}", serviceCode);
        return ServiceRegistry.execute(serviceCode, params);
    }

    /**
     * 执行 SQL 查询（不分页），返回 data 列表，模拟 eai-plat 的 invokeStrictSqlNoSplitPage
     */
    public Map<String, Object> invokeStrictSqlNoSplitPage(String sql) {
        LOGGER.info("Executing SQL: {}", sql);
        return dataSourceContainer.executeSql(null, sql);
    }

    /**
     * 执行带参数的 SQL 查询（不分页）
     */
    public Map<String, Object> invokeStrictSqlNoSplitPage(String sql, Map<String, Object> params) {
        LOGGER.info("Executing SQL with params: {}", sql);
        return dataSourceContainer.executeSql(null, sql, params);
    }

    /**
     * 执行严格 SQL（可用于非查询语句），与 eai-plat 中保持概念一致
     */
    public Map<String, Object> invokeStrictSql(String sql) {
        LOGGER.info("Executing strict SQL: {}", sql);
        return dataSourceContainer.executeSql(null, sql);
    }

    /**
     * 执行带参数的严格 SQL
     */
    public Map<String, Object> invokeStrictSql(String sql, Map<String, Object> params) {
        LOGGER.info("Executing strict SQL with params: {}", sql);
        return dataSourceContainer.executeSql(null, sql, params);
    }

    /**
     * 获取请求参数，对应 eai-plat 的 plat.req
     */
    public String req(String key) {
        Object value = requestParams.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * 获取原始参数值，对应 eai-plat 的 plat.paraValue
     */
    public Object paraValue(String key) {
        return requestParams.get(key);
    }

    /**
     * HTTP 通用调用工具，对应 eai-plat 中的 httpUtils（简化版）
     * options:
     *  - url: 请求地址
     *  - method: GET/POST
     *  - body: POST 请求体（JSON 字符串）
     */
    public Map<String, Object> httpUtils(Map<String, Object> options) {
        String url = (String) options.get("url");
        String method = (String) options.get("method");
        String body = (String) options.get("body");
        
        LOGGER.info("HTTP request: {} {}", method, url);
        
        if ("POST".equalsIgnoreCase(method)) {
            return HttpClient.post(url, body);
        } else {
            return HttpClient.get(url);
        }
    }

    /**
     * HTTP GET 请求封装
     */
    public Map<String, Object> httpGet(String url) {
        LOGGER.info("HTTP GET: {}", url);
        return HttpClient.get(url);
    }

    /**
     * HTTP POST 请求封装
     */
    public Map<String, Object> httpPost(String url, String body) {
        LOGGER.info("HTTP POST: {}", url);
        return HttpClient.post(url, body);
    }

    /**
     * 执行流程（不带参数），对应 eai-plat 的流程引擎入口
     */
    public Object executeProcess(String processCode) {
        return executeProcess(processCode, null);
    }

    /**
     * 执行流程（带参数），由 ProcessRegistry 负责实际调度
     */
    public Object executeProcess(String processCode, Map<String, Object> params) {
        LOGGER.info("Executing process: {}", processCode);
        return ProcessRegistry.execute(processCode, params);
    }

    /**
     * 获取会话数据（实验版）
     */
    public Map<String, Object> getSession() {
        return session;
    }

    /**
     * 设置会话数据
     */
    public void setSession(Map<String, Object> session) {
        this.session = session;
    }

    /**
     * 设置当前请求参数（由 Controller 调用）
     */
    public void setRequestParams(Map<String, Object> params) {
        this.requestParams = params;
    }

    /**
     * 获取当前请求参数
     */
    public Map<String, Object> getRequestParams() {
        return requestParams;
    }
}