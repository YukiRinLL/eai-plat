package com.eaiplat.engine;

import org.mozilla.javascript.Context;
import org.mozilla.javascript.Scriptable;
import org.mozilla.javascript.ScriptableObject;

import javax.script.ScriptException;
import java.util.Map;

/**
 * Rhino JavaScript 引擎封装
 * 
 * 使用 Rhino 原生 API 执行 JavaScript 脚本，
 * 支持将 Java 对象绑定到 JavaScript 上下文中，实现 Java-JS 互操作
 */
public class RhinoEngine {
    
    public static Object execute(String script, Map<String, Object> bindings) throws ScriptException {
        Context cx = Context.enter();
        try {
            Scriptable scope = cx.initStandardObjects();
            
            if (bindings != null) {
                for (Map.Entry<String, Object> entry : bindings.entrySet()) {
                    ScriptableObject.putProperty(scope, entry.getKey(), Context.javaToJS(entry.getValue(), scope));
                }
            }
            
            for (Map.Entry<String, String> entry : RhinoConfigRegistry.getConfigCache().entrySet()) {
                cx.evaluateString(scope, entry.getValue(), entry.getKey(), 1, null);
            }
            
            return cx.evaluateString(scope, script, "<script>", 1, null);
        } catch (Exception e) {
            throw new ScriptException(e.getMessage());
        } finally {
            Context.exit();
        }
    }
    
    public static void loadScript(Scriptable scope, String script) {
        if (scope != null && script != null) {
            Context cx = Context.getCurrentContext();
            cx.evaluateString(scope, script, "<script>", 1, null);
        }
    }
}