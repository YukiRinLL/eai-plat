package com.eaiextend.controller;

import com.eaiextend.bean.HttpRequestResult;
import com.eaiextend.utils.SecurityUtils;
import com.eaiextend.utils.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import javax.crypto.SecretKey;
import java.util.HashMap;
import java.util.Map;

/**
 * API 网关控制器
 * 
 * 统一的 API 调用入口，支持认证、加密、签名验证
 * 通过 HTTP 转发调用 EAI Platform 服务
 */
@RestController
@RequestMapping("/api")
public class ApiController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ApiController.class);
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    @Value("${eai.platform.url:http://localhost:8080/eaiplat}")
    private String eaiPlatformUrl;

    @PostMapping("/invoke")
    public Object invokeApi(
            @RequestBody(required = false) Map<String, Object> body,
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @RequestHeader(value = "timestamp", required = false) String timestamp,
            @RequestHeader(value = "sign", required = false) String sign) {

        LOGGER.info("API invoke request: body={}", body);

        if (body == null) {
            body = new HashMap<>();
        }

        String data = (String) body.get("data");
        String encryptKey = (String) body.get("encryptKey");
        String serviceCode = (String) body.get("serviceCode");

        if (StringUtils.isEmpty(serviceCode)) {
            return HttpRequestResult.error(400, "serviceCode is required");
        }

        Map<String, Object> params = new HashMap<>();

        if (StringUtils.isNotEmpty(data)) {
            if (StringUtils.isNotEmpty(encryptKey)) {
                try {
                    SecretKey key = SecurityUtils.getKeyFromBase64(encryptKey);
                    String decryptedData = SecurityUtils.decrypt(data, key);
                    params.put("data", decryptedData);
                } catch (Exception e) {
                    LOGGER.error("Decryption failed", e);
                    return HttpRequestResult.error(400, "Decryption failed");
                }
            } else {
                params.put("data", data);
            }
        }

        if (StringUtils.isNotEmpty(timestamp) && StringUtils.isNotEmpty(sign) && StringUtils.isNotEmpty(encryptKey)) {
            try {
                boolean valid = SecurityUtils.verifySignature(data, timestamp, sign, encryptKey);
                if (!valid) {
                    return HttpRequestResult.error(400, "Signature verification failed");
                }
            } catch (Exception e) {
                LOGGER.error("Signature verification failed", e);
                return HttpRequestResult.error(400, "Signature verification failed");
            }
        }

        return forwardToPlatform(serviceCode, params);
    }

    @GetMapping("/invoke")
    public Object invokeApiGet(
            @RequestParam("serviceCode") String serviceCode,
            @RequestParam Map<String, Object> params) {

        LOGGER.info("API invoke GET request: serviceCode={}, params={}", serviceCode, params);

        return forwardToPlatform(serviceCode, params);
    }

    private Object forwardToPlatform(String serviceCode, Map<String, Object> params) {
        String url = eaiPlatformUrl + "/api/service/" + serviceCode;

        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            if (params == null || params.isEmpty()) {
                HttpGet httpGet = new HttpGet(url);
                HttpResponse response = httpClient.execute(httpGet);
                String responseBody = EntityUtils.toString(response.getEntity());
                LOGGER.info("Platform response: {}", responseBody);
                return OBJECT_MAPPER.readValue(responseBody, Map.class);
            } else {
                HttpPost httpPost = new HttpPost(url);
                httpPost.setHeader("Content-Type", "application/json");
                StringEntity entity = new StringEntity(OBJECT_MAPPER.writeValueAsString(params));
                httpPost.setEntity(entity);
                HttpResponse response = httpClient.execute(httpPost);
                String responseBody = EntityUtils.toString(response.getEntity());
                LOGGER.info("Platform response: {}", responseBody);
                return OBJECT_MAPPER.readValue(responseBody, Map.class);
            }
        } catch (Exception e) {
            LOGGER.error("Failed to forward to EAI Platform", e);
            return HttpRequestResult.error(500, "EAI Platform is not available: " + e.getMessage());
        }
    }
}