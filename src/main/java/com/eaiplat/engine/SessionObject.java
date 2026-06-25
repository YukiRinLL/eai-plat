package com.eaiplat.engine;

import java.util.HashMap;
import java.util.Map;

/**
 * 会话对象 SESSION 的最小实现
 * 
 * 在 Rhino 脚本中通过 SESSION 全局变量访问，用于存储和获取会话级别的数据
 * 
 * 对应 eai-plat 中的 SESSION 对象，本版本简化为内存 Map 存储
 */
public class SessionObject {
    
    /** 会话属性存储（简单用 Map 实现） */
    private Map<String, Object> attributes = new HashMap<>();
    
    /**
     * 设置会话属性
     * 
     * @param key   属性名称
     * @param value 属性值
     */
    public void setAttribute(String key, Object value) {
        attributes.put(key, value);
    }
    
    /**
     * 获取会话属性
     * 
     * @param key 属性名称
     * @return 属性值（不存在返回 null）
     */
    public Object getAttribute(String key) {
        return attributes.get(key);
    }
    
    /**
     * 移除会话属性
     * 
     * @param key 属性名称
     */
    public void removeAttribute(String key) {
        attributes.remove(key);
    }
    
    /**
     * 获取所有会话属性
     * 
     * @return 属性 Map
     */
    public Map<String, Object> getAttributes() {
        return attributes;
    }
}