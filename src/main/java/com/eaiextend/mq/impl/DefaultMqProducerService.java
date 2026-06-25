package com.eaiextend.mq.impl;

import com.eaiextend.mq.MqProducerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * MQ 生产者服务默认实现
 * 
 * 本实现为内存队列版本，用于演示和测试
 * 生产环境可替换为 RocketMQ/Kafka 实现
 */
@Service
public class DefaultMqProducerService implements MqProducerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultMqProducerService.class);

    @Override
    public String sendMessage(String topic, String tag, String body, String messageKeys, boolean isAsync, Long delayTimeMs, String fifoGroup) {
        String messageId = UUID.randomUUID().toString();
        LOGGER.info("MQ Message sent: topic={}, tag={}, messageId={}", topic, tag, messageId);

        if (isAsync) {
            sendAsyncMessage(topic, tag, body, messageKeys, delayTimeMs);
        }

        return messageId;
    }

    @Override
    public String sendAsyncMessage(String topic, String tag, String body, String messageKeys, Long delayTimeMs) {
        String messageId = UUID.randomUUID().toString();
        
        new Thread(() -> {
            if (delayTimeMs != null && delayTimeMs > 0) {
                try {
                    Thread.sleep(delayTimeMs);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            LOGGER.info("MQ Async Message processed: topic={}, tag={}, messageId={}", topic, tag, messageId);
        }).start();

        return messageId;
    }
}