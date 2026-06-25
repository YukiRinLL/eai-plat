package com.eaiplat.process.bean;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 数据源容器 DataSourceContainer
 * 
 * 管理多个数据源，并提供统一的 SQL 执行接口
 * 
 * 核心功能：
 * - 默认数据源：使用 Spring 自动配置的 H2 内存数据库
 * - 多数据源支持：可动态添加/移除数据源
 * - SQL 执行：支持查询、更新、插入（返回自增主键）
 * - 线程安全：使用 ConcurrentHashMap 和 ReentrantLock 保证并发安全
 */
@Component
public class DataSourceContainer {

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(DataSourceContainer.class);
    
    /** 数据源池（key 为数据源编码） */
    private static final ConcurrentMap<String, DataSource> DATA_SOURCE_POOL = new ConcurrentHashMap<>();
    
    /** 锁池（每个数据源独立的锁，避免锁竞争） */
    private static final ConcurrentMap<String, ReentrantLock> DATA_SOURCE_LOCKS = new ConcurrentHashMap<>();

    /** 默认数据源（Spring 自动注入，H2 内存数据库） */
    @Autowired
    private DataSource defaultDataSource;

    /**
     * 获取数据源
     * 
     * 如果指定了数据源编码，则从池中获取；否则返回默认数据源
     * 
     * @param dataSourceCode 数据源编码（可为 null）
     * @return 数据源实例
     */
    public DataSource getDataSource(String dataSourceCode) {
        if (dataSourceCode == null || dataSourceCode.isEmpty()) {
            return defaultDataSource;
        }
        
        // 获取数据源对应的锁，保证线程安全
        ReentrantLock lock = DATA_SOURCE_LOCKS.computeIfAbsent(dataSourceCode, k -> new ReentrantLock());
        lock.lock();
        try {
            return DATA_SOURCE_POOL.getOrDefault(dataSourceCode, defaultDataSource);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 动态添加数据源
     * 
     * @param dataSourceCode 数据源编码
     * @param dataSource     数据源实例
     */
    public void addDataSource(String dataSourceCode, DataSource dataSource) {
        ReentrantLock lock = DATA_SOURCE_LOCKS.computeIfAbsent(dataSourceCode, k -> new ReentrantLock());
        lock.lock();
        try {
            DATA_SOURCE_POOL.put(dataSourceCode, dataSource);
            LOGGER.info("Added data source: {}", dataSourceCode);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 动态移除数据源
     * 
     * @param dataSourceCode 数据源编码
     */
    public void removeDataSource(String dataSourceCode) {
        ReentrantLock lock = DATA_SOURCE_LOCKS.computeIfAbsent(dataSourceCode, k -> new ReentrantLock());
        lock.lock();
        try {
            DATA_SOURCE_POOL.remove(dataSourceCode);
            LOGGER.info("Removed data source: {}", dataSourceCode);
        } finally {
            lock.unlock();
        }
    }

    /**
     * 执行 SQL（无参数）
     * 
     * @param dataSourceCode 数据源编码
     * @param sql            SQL 语句
     * @return 执行结果 Map（包含 status、data/affectedRows 等）
     */
    public Map<String, Object> executeSql(String dataSourceCode, String sql) {
        return executeSql(dataSourceCode, sql, null);
    }

    /**
     * 执行 SQL（带参数）
     * 
     * @param dataSourceCode 数据源编码
     * @param sql            SQL 语句
     * @param params         参数 Map
     * @return 执行结果 Map
     */
    public Map<String, Object> executeSql(String dataSourceCode, String sql, Map<String, Object> params) {
        Map<String, Object> result = new HashMap<>();
        
        // 使用 try-with-resources 自动关闭资源
        try (Connection conn = getDataSource(dataSourceCode).getConnection();
             PreparedStatement stmt = prepareStatement(conn, sql, params)) {
            
            // 判断是否为查询语句
            boolean isQuery = sql.trim().toUpperCase().startsWith("SELECT");
            
            if (isQuery) {
                // 查询：返回结果列表
                try (ResultSet rs = stmt.executeQuery()) {
                    result.put("status", "success");
                    result.put("data", convertResultSetToList(rs));
                }
            } else {
                // 更新/插入：返回影响行数
                int affectedRows = stmt.executeUpdate();
                result.put("status", "success");
                result.put("affectedRows", affectedRows);
                
                // 如果是 INSERT 语句，尝试获取自增主键
                if (sql.trim().toUpperCase().startsWith("INSERT")) {
                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            result.put("generatedKey", rs.getObject(1));
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            // 执行失败：记录日志并返回错误信息
            LOGGER.error("SQL execution failed: {}", sql, e);
            result.put("status", "error");
            result.put("message", e.getMessage());
        }
        
        return result;
    }

    /**
     * 准备预处理语句
     * 
     * 将参数绑定到 PreparedStatement 中，防止 SQL 注入
     * 
     * @param conn   数据库连接
     * @param sql    SQL 语句（支持 ? 占位符）
     * @param params 参数 Map
     * @return PreparedStatement
     * @throws SQLException SQL 异常
     */
    private PreparedStatement prepareStatement(Connection conn, String sql, Map<String, Object> params) throws SQLException {
        // RETURN_GENERATED_KEYS：允许获取插入后的自增主键
        PreparedStatement stmt = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS);
        
        // 绑定参数到占位符
        if (params != null && !params.isEmpty()) {
            int index = 1;
            for (Object value : params.values()) {
                stmt.setObject(index++, value);
            }
        }
        
        return stmt;
    }

    /**
     * 将 ResultSet 转换为 List<Map>
     * 
     * 遍历结果集，将每行数据转换为 Map（key 为列名）
     * 
     * @param rs 结果集
     * @return 数据列表
     * @throws SQLException SQL 异常
     */
    private List<Map<String, Object>> convertResultSetToList(ResultSet rs) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        
        while (rs.next()) {
            Map<String, Object> row = new HashMap<>();
            // 遍历所有列，将列名和值存入 Map
            for (int i = 1; i <= rs.getMetaData().getColumnCount(); i++) {
                String columnName = rs.getMetaData().getColumnName(i);
                row.put(columnName, rs.getObject(i));
            }
            list.add(row);
        }
        
        return list;
    }
}