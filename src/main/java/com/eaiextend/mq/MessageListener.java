package com.eaiextend.mq;

import java.util.Map;

/**
 * MQ 消息监听器接口
 */
public interface MessageListener {
    void onMessage(String message);
}
