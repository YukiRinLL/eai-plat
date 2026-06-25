package com.eaiplat.process.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 标准流程上下文实现 StdProcessContext
 * 
 * 使用 ThreadLocal 实现线程隔离，确保每个请求线程拥有独立的数据空间
 * 
 * 核心设计：
 * - LOCAL_DATA_BUS：ThreadLocal<Map>，每个线程独立的 Map
 * - globalData：ConcurrentMap，全局共享数据
 * - 初始容量：512，减少扩容开销
 */
public class StdProcessContext implements ProcessContext {

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(StdProcessContext.class);
    
    /** 本地数据缓存初始容量 */
    private static final int CACHE_INITIAL_CAPACITY = 512;
    
    /**
     * 线程本地数据总线
     * 
     * ThreadLocal 保证每个线程有独立的数据 Map，避免多线程数据污染
     * 流程执行完毕后需调用 clear() 移除，否则可能导致内存泄漏
     */
    private static final ThreadLocal<Map> LOCAL_DATA_BUS = new ThreadLocal<>();

    /**
     * 全局数据 Map（跨线程共享）
     * 
     * 使用 ConcurrentHashMap 保证线程安全，用于存储全局配置等数据
     */
    private final ConcurrentMap<String, Object> globalData = new ConcurrentHashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <V> V get(String key) {
        if (key != null && !key.isEmpty()) {
            // 从当前线程的 Map 中获取数据
            Map<String, V> cache = LOCAL_DATA_BUS.get();
            if (cache != null) {
                return cache.get(key);
            }
        }
        return null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <V> void put(String key, V value) {
        if (key != null && !key.isEmpty()) {
            // 获取当前线程的 Map，如果不存在则创建新的
            Map<String, V> cache = LOCAL_DATA_BUS.get();
            if (cache == null) {
                cache = new HashMap<>(CACHE_INITIAL_CAPACITY);
                LOCAL_DATA_BUS.set(cache);
            }
            cache.put(key, value);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <V> void putAll(Map<String, V> values) {
        if (values != null && !values.isEmpty()) {
            Map<String, V> cache = LOCAL_DATA_BUS.get();
            if (cache == null) {
                cache = new HashMap<>(CACHE_INITIAL_CAPACITY);
                LOCAL_DATA_BUS.set(cache);
            }
            cache.putAll(values);
        }
    }

    @Override
    public void remove(String key) {
        if (key != null && !key.isEmpty()) {
            Map cache = LOCAL_DATA_BUS.get();
            if (cache != null) {
                cache.remove(key);
            }
        }
    }

    @Override
    public boolean contains(String key) {
        Map cache = LOCAL_DATA_BUS.get();
        return cache != null && key != null && !key.isEmpty() && cache.containsKey(key);
    }

    @Override
    public void clear() {
        // 清理 ThreadLocal，防止内存泄漏
        LOGGER.trace("ProcessContext cleared");
        LOCAL_DATA_BUS.remove();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <V> Map<String, V> copy() {
        return new HashMap<>(LOCAL_DATA_BUS.get());
    }

    @Override
    public Map<String, Object> getSource() {
        // 返回原始数据 Map，供脚本引擎直接访问
        return LOCAL_DATA_BUS.get();
    }

    @Override
    public ConcurrentMap<String, Object> getGlobalDataMap() {
        return globalData;
    }
}