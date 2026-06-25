package com.eaiplat.controller;

import com.eaiplat.process.ProcessRegistry;
import com.eaiplat.service.ServiceRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * REST API 控制器
 * 
 * 提供服务调用和流程执行的 HTTP 接口，对应 eai-plat 的前端访问入口
 * 
 * API 路由：
 * - /api/service/{code}    - 调用服务（GET/POST）
 * - /api/service/list      - 获取服务列表
 * - /api/process/{code}    - 执行流程（GET/POST）
 * - /api/process/list      - 获取流程列表
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ServiceController {
    
    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceController.class);
    
    /** 注入服务注册中心 */
    private final ServiceRegistry serviceRegistry;
    
    /** 构造函数注入 */
    public ServiceController(ServiceRegistry serviceRegistry) {
        this.serviceRegistry = serviceRegistry;
    }
    
    /**
     * POST 方式调用服务
     * 
     * @param code   服务编码
     * @param params 请求参数（JSON 格式）
     */
    @PostMapping("/service/{code}")
    public Object invokeService(@PathVariable String code, @RequestBody(required = false) Map<String, Object> params) {
        LOGGER.info("API call: POST /api/service/{}", code);
        return ServiceRegistry.execute(code, params);
    }
    
    /**
     * GET 方式调用服务
     * 
     * @param code   服务编码
     * @param params URL 查询参数
     */
    @GetMapping("/service/{code}")
    public Object invokeServiceGet(@PathVariable String code, @RequestParam Map<String, String> params) {
        LOGGER.info("API call: GET /api/service/{}", code);
        // 将 String 类型参数转为 Object 类型
        Map<String, Object> paramMap = new HashMap<>();
        params.forEach(paramMap::put);
        return ServiceRegistry.execute(code, paramMap);
    }
    
    /**
     * 获取所有已加载的服务列表
     */
    @GetMapping("/service/list")
    public Object listServices() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("services", serviceRegistry.getServices().keySet());
        return result;
    }
    
    /**
     * POST 方式执行流程
     * 
     * @param code   流程编码
     * @param params 流程参数（JSON 格式）
     */
    @PostMapping("/process/{code}")
    public Object executeProcess(@PathVariable String code, @RequestBody(required = false) Map<String, Object> params) {
        LOGGER.info("API call: POST /api/process/{}", code);
        return ProcessRegistry.execute(code, params);
    }
    
    /**
     * GET 方式执行流程
     * 
     * @param code   流程编码
     * @param params URL 查询参数
     */
    @GetMapping("/process/{code}")
    public Object executeProcessGet(@PathVariable String code, @RequestParam Map<String, String> params) {
        LOGGER.info("API call: GET /api/process/{}", code);
        Map<String, Object> paramMap = new HashMap<>();
        params.forEach(paramMap::put);
        return ProcessRegistry.execute(code, paramMap);
    }
    
    /**
     * 获取所有已加载的流程列表
     */
    @GetMapping("/process/list")
    public Object listProcesses() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("processes", ProcessRegistry.getAllProcesses().keySet());
        return result;
    }
}