package com.eaiplat.engine;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.script.ScriptException;
import java.util.Map;

/**
 * Rhino JavaScript 引擎封装
 * 
 * 使用 JDK 内置的 Rhino 引擎执行 JavaScript 脚本，
 * 支持将 Java 对象绑定到 JavaScript 上下文中，实现 Java-JS 互操作
 * 
 * 对应 eai-plat 中的脚本执行核心
 */
public class RhinoEngine {
    
    /** 
     * ScriptEngineManager 是线程安全的，可以全局共享
     * 用于管理不同类型的脚本引擎实例
     */
    private static final ScriptEngineManager ENGINE_MANAGER = new ScriptEngineManager();
    
    /**
     * 执行 JavaScript 脚本（带配置预加载）
     * 
     * @param script   JavaScript 脚本内容
     * @param bindings 需要绑定到脚本上下文中的 Java 对象（如 plat、SESSION、LOGGER）
     * @return 脚本执行结果
     * @throws ScriptException 脚本执行异常
     */
    public static Object execute(String script, Map<String, Object> bindings) throws ScriptException {
        // 获取 JavaScript 引擎实例（每次调用创建新实例，避免状态污染）
        ScriptEngine engine = ENGINE_MANAGER.getEngineByName("javascript");
        
        // 预加载配置文件（core、util 等）
        RhinoConfigRegistry.preloadConfigsToEngine(engine);
        
        // 将 Java 对象绑定到 JavaScript 上下文
        // 绑定后可以在脚本中直接访问：plat.invokeService()、SESSION.setAttribute() 等
        if (bindings != null) {
            for (Map.Entry<String, Object> entry : bindings.entrySet()) {
                engine.put(entry.getKey(), entry.getValue());
            }
        }
        
        // 执行脚本并返回结果
        return engine.eval(script);
    }
    
    /**
     * 在已有的引擎实例上加载脚本（用于预加载 .rhino 配置文件）
     * 
     * @param engine  脚本引擎实例
     * @param script  JavaScript 脚本内容
     * @throws ScriptException 脚本执行异常
     */
    public static void loadScript(ScriptEngine engine, String script) throws ScriptException {
        engine.eval(script);
    }
}