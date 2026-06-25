package com.eaiplat.process.core;

import com.eaiplat.process.element.ScriptElement;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.List;

/**
 * 流程定义类 Process
 * 
 * 对应 XML 配置文件中的 <process> 节点，通过 JAXB 自动映射
 * 
 * 结构：
 * <process code="p_user_query" name="用户查询流程">
 *   <segments>
 *     <segment>...</segment>
 *   </segments>
 * </process>
 * 
 * 流程由多个 ProcessSegment（流程段）组成，执行时按顺序依次执行每个段
 */
@XmlRootElement(name = "process")
public class Process {

    /** 流程编码（唯一标识） */
    private String code;
    
    /** 流程名称（描述性名称） */
    private String name;
    
    /** 流程段列表 */
    private List<ProcessSegment> segments;

    public String getCode() {
        return code;
    }

    @XmlAttribute
    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    @XmlAttribute
    public void setName(String name) {
        this.name = name;
    }

    public List<ProcessSegment> getSegments() {
        return segments;
    }

    @XmlElement(name = "segment")
    public void setSegments(List<ProcessSegment> segments) {
        this.segments = segments;
    }

    /**
     * 执行流程
     * 
     * 按顺序执行所有流程段，每个段通过 ProcessContext 传递数据
     * 
     * @param context 流程上下文
     */
    public void execute(ProcessContext context) {
        if (segments != null) {
            for (ProcessSegment segment : segments) {
                segment.execute(context);
            }
        }
    }
}