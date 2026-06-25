package com.eaiplat.service;

import com.eaiplat.engine.PlatObject;
import com.eaiplat.engine.RhinoEngine;
import com.eaiplat.engine.SessionObject;
import com.eaiplat.process.bean.DataSourceContainer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import java.util.HashMap;
import java.util.Map;

/**
 * 服务注册中心 ServiceRegistry
 *
 * 职责：
 *  - 在启动时扫描 classpath 下的 pluginmeta/services/*.xml
 *  - 使用 JAXB 将 XML 反序列化为 ServiceDefinition 对象
 *  - 提供静态 execute 方法给 plat.invokeService 和 HTTP Controller 调用
 *  - 根据服务类型（rhino / SQL）分派到不同执行逻辑
 */
@Component
public class ServiceRegistry {
    
    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(ServiceRegistry.class);
    
    /** 内存中的服务定义缓存，key 为 service code */
    private static final Map<String, ServiceDefinition> services = new HashMap<>();
    /** 扫描服务定义文件的路径模式（支持多级目录） */
    private static final String SERVICE_PATTERN = "classpath:pluginmeta/services/**/*.xml";

    /** 静态单例引用，用于在静态方法中访问 Spring 注入的 bean */
    private static ServiceRegistry instance;

    /** 注入 plat 对象，供 Rhino 服务执行时使用 */
    @Autowired
    private PlatObject platObject;
    
    /** 注入数据源容器（预留，SQL 类型服务可使用） */
    @Autowired
    private DataSourceContainer dataSourceContainer;
    
    /**
     * Spring 完成依赖注入后调用，初始化单例并加载服务
     */
    @PostConstruct
    public void init() {
        instance = this;
        loadServices();
    }
    
    /**
     * 扫描并加载所有服务定义 XML 文件
     */
    public void loadServices() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources(SERVICE_PATTERN);
            
            if (resources.length == 0) {
                LOGGER.warn("No service files found in: {}", SERVICE_PATTERN);
                return;
            }
            
            JAXBContext context = JAXBContext.newInstance(ServiceDefinition.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            
            for (Resource resource : resources) {
                try {
                    ServiceDefinition service = (ServiceDefinition) unmarshaller.unmarshal(resource.getInputStream());
                    String code = service.getCode();
                    services.put(code, service);
                    LOGGER.info("Loaded service: {}", code);
                } catch (Exception e) {
                    LOGGER.error("Failed to load service file: {}", resource.getFilename(), e);
                }
            }
            
            LOGGER.info("Total services loaded: {}", services.size());
        } catch (Exception e) {
            LOGGER.error("Failed to load services", e);
        }
    }
    
    /**
     * 静态入口：对外提供服务执行能力，内部委托给实例方法
     */
    public static Object execute(String serviceCode, Map<String, Object> params) {
        return instance.doExecute(serviceCode, params);
    }
    
    /**
     * 实例方法：根据 serviceCode 分派到具体执行逻辑
     */
    private Object doExecute(String serviceCode, Map<String, Object> params) {
        ServiceDefinition service = services.get(serviceCode);
        if (service == null) {
            LOGGER.error("Service not found: {}", serviceCode);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("message", "Service not found: " + serviceCode);
            return result;
        }
        
        if ("rhino".equalsIgnoreCase(service.getType())) {
            return executeRhinoService(service, params);
        } else if ("SQL".equalsIgnoreCase(service.getType())) {
            // 预留 SQL 类型服务，当前未实现具体 SQL 逻辑
            return executeSqlService(service, params);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("status", "error");
        result.put("message", "Unknown service type: " + service.getType());
        return result;
    }
    
    /**
     * Rhino 类型服务执行：
     *  - 构造 plat / SESSION / LOGGER 绑定
     *  - 调用 RhinoEngine 执行脚本
     */
    private Object executeRhinoService(ServiceDefinition service, Map<String, Object> params) {
        try {
            // 使用 Spring 注入的 platObject，而不是 new 出来的，保持与容器中一致
            PlatObject plat = platObject;
            SessionObject session = new SessionObject();
            
            if (params != null) {
                plat.setRequestParams(params);
            }
            
            Map<String, Object> bindings = new HashMap<>();
            bindings.put("plat", plat);
            bindings.put("SESSION", session);
            bindings.put("LOGGER", LOGGER);
            
            String script = service.getServiceConfigContent();
            return RhinoEngine.execute(script, bindings);
        } catch (Exception e) {
            LOGGER.error("Failed to execute rhino service: {}", service.getCode(), e);
            Map<String, Object> result = new HashMap<>();
            result.put("status", "error");
            result.put("message", e.getMessage());
            return result;
        }
    }
    
    /**
     * SQL 类型服务执行（占位实现，当前返回空列表），可参考 eai-plat 中的实现继续扩展
     */
    private Object executeSqlService(ServiceDefinition service, Map<String, Object> params) {
        LOGGER.info("Executing SQL service: {}", service.getCode());
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("data", new java.util.ArrayList<>());
        return result;
    }
    
    /**
     * 获取所有已加载服务定义
     */
    public Map<String, ServiceDefinition> getServices() {
        return services;
    }
    
    /** 获取注入的 plat 对象（一般用于调试或扩展） */
    public PlatObject getPlatObject() {
        return platObject;
    }
    
    /** 获取数据源容器（预留） */
    public DataSourceContainer getDataSourceContainer() {
        return dataSourceContainer;
    }
}