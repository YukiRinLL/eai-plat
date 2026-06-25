package com.eaiextend.controller;

import com.eaiextend.bean.HttpRequestResult;
import com.eaiextend.mq.MqProducerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * MQ 消息队列控制器
 * 
 * 提供消息发送和监听器管理接口
 */
@RestController
@RequestMapping("/mq")
public class MqController {

    @Autowired
    private MqProducerService mqProducerService;

    @PostMapping("/send")
    public HttpRequestResult sendMessage(@RequestBody Map<String, Object> params) {
        String topic = (String) params.get("topic");
        String tag = (String) params.get("tag");
        String body = (String) params.get("body");
        String messageKeys = (String) params.get("messageKeys");
        Boolean isAsync = (Boolean) params.get("isAsync");
        Long delayTimeMs = (Long) params.get("delayTimeMs");
        String fifoGroup = (String) params.get("fifoGroup");

        if (topic == null || body == null) {
            return HttpRequestResult.error(400, "topic and body are required");
        }

        try {
            String messageId = mqProducerService.sendMessage(
                    topic, tag, body, messageKeys,
                    isAsync != null && isAsync, delayTimeMs, fifoGroup);
            return HttpRequestResult.success().put("messageId", messageId);
        } catch (Exception e) {
            return HttpRequestResult.error(500, e.getMessage());
        }
    }

    @PostMapping("/sendAsync")
    public HttpRequestResult sendAsyncMessage(@RequestBody Map<String, Object> params) {
        String topic = (String) params.get("topic");
        String tag = (String) params.get("tag");
        String body = (String) params.get("body");
        String messageKeys = (String) params.get("messageKeys");
        Long delayTimeMs = (Long) params.get("delayTimeMs");

        if (topic == null || body == null) {
            return HttpRequestResult.error(400, "topic and body are required");
        }

        try {
            String messageId = mqProducerService.sendAsyncMessage(topic, tag, body, messageKeys, delayTimeMs);
            return HttpRequestResult.success().put("messageId", messageId);
        } catch (Exception e) {
            return HttpRequestResult.error(500, e.getMessage());
        }
    }
}