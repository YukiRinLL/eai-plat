package com.eaiplat.process;

import com.eaiplat.process.core.Process;
import com.eaiplat.process.core.ProcessContext;
import com.eaiplat.process.core.StdProcessContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import java.util.HashMap;
import java.util.Map;

/**
 * 流程注册中心 ProcessRegistry
 *
 * 职责：
 *  - 在启动时扫描 pluginmeta/process/*.xml 并加载为 Process 对象
 *  - 提供静态 execute 方法执行指定流程
 *  - 为每次执行创建独立的 StdProcessContext，上下文隔离
 */
@Component
public class ProcessRegistry {

    /** 日志记录器 */
    private static final Logger LOGGER = LoggerFactory.getLogger(ProcessRegistry.class);
    /** 内存中的流程定义缓存，key 为 process code */
    private static final Map<String, Process> processes = new HashMap<>();
    /** 扫描流程定义文件的路径模式（支持多级目录） */
    private static final String PROCESS_PATTERN = "classpath:pluginmeta/process/**/*.xml";

    /**
     * Spring 启动完成后自动加载所有流程定义
     */
    @PostConstruct
    public void init() {
        loadProcesses();
    }

    /**
     * 扫描并加载流程定义 XML 文件
     */
    public void loadProcesses() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources(PROCESS_PATTERN);

            if (resources.length == 0) {
                LOGGER.warn("No process files found in: {}", PROCESS_PATTERN);
                return;
            }

            JAXBContext context = JAXBContext.newInstance(Process.class);
            Unmarshaller unmarshaller = context.createUnmarshaller();

            for (Resource resource : resources) {
                try {
                    Process process = (Process) unmarshaller.unmarshal(resource.getInputStream());
                    processes.put(process.getCode(), process);
                    LOGGER.info("Loaded process: {}", process.getCode());
                } catch (Exception e) {
                    LOGGER.error("Failed to load process from: {}", resource.getFilename(), e);
                }
            }
        } catch (Exception e) {
            LOGGER.error("Failed to load processes", e);
        }
    }

    /**
     * 获取所有已加载流程定义
     */
    public static Map<String, Process> getAllProcesses() {
        return processes;
    }

    /**
     * 根据流程编码获取流程定义
     */
    public static Process getProcess(String code) {
        return processes.get(code);
    }

    /**
     * 静态执行入口：根据流程编码执行对应流程
     */
    public static Object execute(String processCode, Map<String, Object> params) {
        Process process = processes.get(processCode);
        if (process == null) {
            throw new RuntimeException("Process not found: " + processCode);
        }

        // 为当前执行创建独立的流程上下文
        ProcessContext context = new StdProcessContext();
        if (params != null) {
            context.putAll(params);
        }

        try {
            process.execute(context);
            // 这里简单返回整个上下文数据，方便实验观察流程执行结果
            return context.getSource();
        } finally {
            // 清理 ThreadLocal，避免内存泄漏
            context.clear();
        }
    }
}