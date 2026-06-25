package com.eaiplat.process.core;

import com.eaiplat.process.element.ScriptElement;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;

/**
 * 流程段类 ProcessSegment
 * 
 * 对应 XML 配置文件中的 <segment> 节点，是流程的最小执行单元
 * 
 * 每个流程段包含一个 ScriptElement（脚本元素），用于执行业务逻辑
 * 
 * 执行流程：
 * 1. doPreExecute() - 预处理检查
 * 2. postExecute()   - 执行脚本内容（仅当预处理成功时）
 */
@XmlRootElement(name = "segment")
public class ProcessSegment {

    /** 脚本元素（核心执行逻辑） */
    private ScriptElement script;

    public ScriptElement getScript() {
        return script;
    }

    @XmlElement(name = "script")
    public void setScript(ScriptElement script) {
        this.script = script;
    }

    /**
     * 预处理检查
     * 
     * 在执行脚本之前进行检查，决定是否继续执行
     * 
     * @param context 流程上下文
     * @return 检查状态（SUCCESS/FAIL）
     */
    public ProcessContext.PreProcessCheckState doPreExecute(ProcessContext context) {
        if (script != null) {
            return script.doPreExecute(context);
        }
        return ProcessContext.PreProcessCheckState.FAIL;
    }

    /**
     * 执行脚本内容
     * 
     * 仅当 doPreExecute 返回 SUCCESS 时调用
     * 
     * @param context 流程上下文
     */
    public void postExecute(ProcessContext context) {
        if (script != null) {
            script.execute(context);
        }
    }

    /**
     * 执行流程段（完整流程）
     * 
     * 先执行预处理检查，成功后再执行脚本内容
     * 
     * @param context 流程上下文
     */
    public void execute(ProcessContext context) {
        if (doPreExecute(context) == ProcessContext.PreProcessCheckState.SUCCESS) {
            postExecute(context);
        }
    }
}