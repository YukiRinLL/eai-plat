package com.eaiplat.engine;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * Rhino Config Registry
 * Scans pluginmeta/config directory for .rhino files at startup
 * Caches config script content
 * Provides preload config to script engine
 */
@Component
public class RhinoConfigRegistry {

    private static final Logger LOGGER = LoggerFactory.getLogger(RhinoConfigRegistry.class);

    private static final String CONFIG_PATTERN = "classpath:pluginmeta/config/**/*.rhino";

    private static final Map<String, String> configCache = new HashMap<>();

    @PostConstruct
    public void init() {
        loadConfigs();
    }

    public void loadConfigs() {
        try {
            PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            Resource[] resources = resolver.getResources(CONFIG_PATTERN);

            if (resources.length == 0) {
                LOGGER.warn("No config files found in: {}", CONFIG_PATTERN);
                return;
            }

            for (Resource resource : resources) {
                try {
                    String content = new String(resource.getInputStream().readAllBytes(), "UTF-8");
                    String filename = resource.getFilename();
                    configCache.put(filename, content);
                    LOGGER.info("Loaded config: {}", filename);
                } catch (Exception e) {
                    LOGGER.error("Failed to load config file: {}", resource.getFilename(), e);
                }
            }

            LOGGER.info("Total configs loaded: {}", configCache.size());
        } catch (Exception e) {
            LOGGER.error("Failed to load configs", e);
        }
    }

    public static Map<String, String> getConfigCache() {
        return configCache;
    }

    public static void preloadConfigsToEngine(javax.script.ScriptEngine engine) {
        if (engine == null || configCache.isEmpty()) {
            return;
        }

        try {
            for (Map.Entry<String, String> entry : configCache.entrySet()) {
                engine.eval(entry.getValue());
                LOGGER.debug("Preloaded config '{}' to engine", entry.getKey());
            }
        } catch (Exception e) {
            LOGGER.error("Failed to preload configs to engine", e);
        }
    }
}