package com.eaiplat.process.element;

import com.eaiplat.engine.RhinoConfigRegistry;
import com.eaiplat.process.core.ProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.script.ScriptEngine;
import javax.script.ScriptEngineManager;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 脚本元素类 ScriptElement
 * 
 * 对应 XML 配置文件中的 <script> 节点，是流程段中实际执行的脚本内容
 * 
 * XML 结构：
 * <script type="javascript">
 *   <content><![CDATA[
 *     // JavaScript 脚本内容
 *     context.put("key", value);
 *   ]]></content>
 * </script>
 * 
 * 执行时会将 ProcessContext 的数据 Map 绑定到脚本的 context 变量中
 */
@XmlRootElement(name = "script")
public class ScriptElement {

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(ScriptElement.class);
    
    /** 脚本引擎管理器（全局共享） */
    private static final ScriptEngineManager SCRIPT_ENGINE_MANAGER = new ScriptEngineManager();
    
    /** 默认上下文变量名 */
    private static final String DEFAULT_CONTEXT_KEY = "context";

    /** 脚本类型（默认为 javascript） */
    private String type = "javascript";
    
    /** 上下文变量名（脚本中通过此名称访问上下文数据） */
    private String contextKey = DEFAULT_CONTEXT_KEY;
    
    /** 脚本内容 */
    private String content;

    /**
     * 预处理检查
     * 
     * 简单检查脚本内容是否为空，不为空则允许执行
     * 
     * @param context 流程上下文
     * @return 检查状态（SUCCESS/FAIL）
     */
    public ProcessContext.PreProcessCheckState doPreExecute(ProcessContext context) {
        return (content != null && !content.trim().isEmpty()) 
            ? ProcessContext.PreProcessCheckState.SUCCESS 
            : ProcessContext.PreProcessCheckState.FAIL;
    }

    /**
     * 执行脚本（带配置预加载）
     * 
     * 将流程上下文数据绑定到脚本引擎，然后执行脚本内容
     * 
     * @param context 流程上下文
     * @return 脚本执行结果
     */
    public Object execute(ProcessContext context) {
        try {
            // 获取脚本引擎实例
            ScriptEngine engine = SCRIPT_ENGINE_MANAGER.getEngineByName(type);
            
            // 预加载配置文件（core、util 等）
            RhinoConfigRegistry.preloadConfigsToEngine(engine);
            
            // 将上下文数据 Map 绑定到脚本的 context 变量
            // 在脚本中可以通过 context.put() / context.get() 访问数据
            engine.put(contextKey, context.getSource());
            
            // 执行脚本并返回结果
            return engine.eval(content);
        } catch (Exception e) {
            LOGGER.error("Script execution failed", e);
            throw new RuntimeException("Script execution failed: " + e.getMessage(), e);
        }
    }

    // ==================== Getter / Setter ====================

    public String getType() {
        return type;
    }

    @XmlAttribute
    public void setType(String type) {
        this.type = type;
    }

    public String getContextKey() {
        return contextKey;
    }

    @XmlAttribute
    public void setContextKey(String contextKey) {
        this.contextKey = contextKey;
    }

    public String getContent() {
        return content;
    }

    @XmlElement
    public void setContent(String content) {
        this.content = content;
    }
}