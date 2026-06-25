package com.eaiextend.mq;

/**
 * MQ 生产者服务接口
 */
public interface MqProducerService {
    String sendMessage(String topic, String tag, String body, String messageKeys, boolean isAsync, Long delayTimeMs, String fifoGroup);
    String sendAsyncMessage(String topic, String tag, String body, String messageKeys, Long delayTimeMs);
}
