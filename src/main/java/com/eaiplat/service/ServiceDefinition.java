package com.eaiplat.service;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlValue;
import java.util.List;

/**
 * 服务定义类 ServiceDefinition
 * 
 * 通过 JAXB 将 XML 配置文件映射为 Java 对象
 * 
 * XML 结构示例：
 * <service type="rhino" code="s_query_users" description="查询用户列表">
 *   <service-config><![CDATA[
 *     // Rhino JavaScript 脚本
 *     var result = plat.invokeStrictSqlNoSplitPage("SELECT * FROM users");
 *     result;
 *   ]]></service-config>
 * </service>
 * 
 * 支持的属性：
 * - id: 服务唯一标识
 * - type: 服务类型（rhino / SQL）
 * - code: 服务编码（用于调用）
 * - description: 服务描述
 * - datasource-id: 数据源 ID（预留）
 */
@XmlRootElement(name = "service")
public class ServiceDefinition {
    
    /** 服务唯一标识 */
    private String id;
    
    /** 服务类型（rhino / SQL） */
    private String type;
    
    /** 服务编码（调用时使用） */
    private String code;
    
    /** 服务描述 */
    private String description;
    
    /** 数据源 ID（预留） */
    private String datasourceId;
    
    /** 服务配置内容（脚本代码） */
    private String serviceConfig;
    
    /** 参数定义列表（预留） */
    private List<Param> params;
    
    @XmlAttribute
    public String getId() {
        return id;
    }
    
    public void setId(String id) {
        this.id = id;
    }
    
    @XmlAttribute
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    @XmlAttribute
    public String getCode() {
        return code;
    }
    
    public void setCode(String code) {
        this.code = code;
    }
    
    @XmlAttribute
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    /**
     * 获取数据源 ID
     * 
     * @XmlAttribute(name = "datasource-id") 指定 XML 属性名（带连字符）
     */
    @XmlAttribute(name = "datasource-id")
    public String getDatasourceId() {
        return datasourceId;
    }
    
    public void setDatasourceId(String datasourceId) {
        this.datasourceId = datasourceId;
    }
    
    /**
     * 获取服务配置（包装为 ServiceConfig 对象，用于 JAXB 映射）
     */
    @XmlElement(name = "service-config")
    public ServiceConfig getServiceConfig() {
        return serviceConfig != null ? new ServiceConfig(serviceConfig) : null;
    }
    
    /**
     * 设置服务配置（从 ServiceConfig 对象提取内容）
     */
    public void setServiceConfig(ServiceConfig serviceConfig) {
        this.serviceConfig = serviceConfig != null ? serviceConfig.getValue() : null;
    }
    
    /**
     * 获取服务配置内容（脚本代码）
     */
    public String getServiceConfigContent() {
        return serviceConfig;
    }
    
    /**
     * 设置服务配置内容
     */
    public void setServiceConfigContent(String serviceConfig) {
        this.serviceConfig = serviceConfig;
    }
    
    /**
     * 获取参数定义列表
     */
    @XmlElement(name = "param")
    public List<Param> getParams() {
        return params;
    }
    
    public void setParams(List<Param> params) {
        this.params = params;
    }
    
    /**
     * 服务配置内部类（用于 JAXB 映射 CDATA 内容）
     */
    public static class ServiceConfig {
        private String value;
        
        public ServiceConfig() {}
        
        public ServiceConfig(String value) {
            this.value = value;
        }
        
        @XmlValue
        public String getValue() {
            return value;
        }
        
        public void setValue(String value) {
            this.value = value;
        }
    }
    
    /**
     * 参数定义内部类（预留，用于定义服务输入参数）
     */
    public static class Param {
        /** 参数名称 */
        private String name;
        
        /** 数据类型 */
        private String dataType;
        
        /** 参数来源 */
        private String source;
        
        @XmlAttribute
        public String getName() {
            return name;
        }
        
        public void setName(String name) {
            this.name = name;
        }
        
        @XmlAttribute(name = "data-type")
        public String getDataType() {
            return dataType;
        }
        
        public void setDataType(String dataType) {
            this.dataType = dataType;
        }
        
        @XmlAttribute
        public String getSource() {
            return source;
        }
        
        public void setSource(String source) {
            this.source = source;
        }
    }
}