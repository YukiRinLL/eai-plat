package com.eaiplat.process.core;

import java.util.Map;
import java.util.concurrent.ConcurrentMap;

/**
 * 流程上下文接口 ProcessContext
 * 
 * 定义流程执行过程中传递数据的标准接口，类似于 eai-plat 中的流程上下文概念
 * 
 * 核心特点：
 * - 线程隔离：实现类使用 ThreadLocal 保证每个线程拥有独立的数据空间
 * - 全局数据：提供全局数据 Map，供跨线程共享数据使用
 * - 生命周期管理：支持 clear() 清理资源，避免内存泄漏
 */
public interface ProcessContext {

    /**
     * 预处理检查状态枚举
     * 
     * 在执行流程段之前进行检查，决定是否继续执行
     */
    enum PreProcessCheckState {
        FAIL,    // 检查失败，不执行
        SUCCESS  // 检查成功，继续执行
    }

    /**
     * 获取指定 key 的值
     * 
     * @param key 数据键名
     * @return 对应的值
     */
    <V> V get(String key);

    /**
     * 设置键值对
     * 
     * @param key   数据键名
     * @param value 数据值
     */
    <V> void put(String key, V value);

    /**
     * 批量设置键值对
     * 
     * @param values 键值对 Map
     */
    <V> void putAll(Map<String, V> values);

    /**
     * 移除指定 key 的值
     * 
     * @param key 数据键名
     */
    void remove(String key);

    /**
     * 检查是否包含指定 key
     * 
     * @param key 数据键名
     * @return 是否包含
     */
    boolean contains(String key);

    /**
     * 清空上下文数据
     * 
     * 注意：调用此方法会清理 ThreadLocal，避免内存泄漏
     */
    void clear();

    /**
     * 复制当前上下文数据
     * 
     * @return 数据副本
     */
    <V> Map<String, V> copy();

    /**
     * 获取原始数据 Map（用于在脚本中直接访问）
     * 
     * @return 当前线程的数据 Map
     */
    Map<String, Object> getSource();

    /**
     * 获取全局数据 Map（跨线程共享）
     * 
     * @return 全局数据 Map
     */
    ConcurrentMap<String, Object> getGlobalDataMap();
}