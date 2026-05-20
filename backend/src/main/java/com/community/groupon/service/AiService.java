package com.community.groupon.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private static final Logger logger = LoggerFactory.getLogger(AiService.class);

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.model}")
    private String model;

    @Value("${ai.base-url}")
    private String baseUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    public String chat(String userMessage) {
        try {
            String systemPrompt = buildSystemPrompt();
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            
            List<Map<String, String>> messages = new ArrayList<>();
            
            Map<String, String> systemMsg = new HashMap<>();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);
            
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);
            
            requestBody.put("messages", messages);
            requestBody.put("temperature", 0.7);
            requestBody.put("max_tokens", 2000);

            HttpEntity<String> entity = new HttpEntity<>(JSON.toJSONString(requestBody), headers);

            logger.info("调用AI模型: {}", model);
            ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/chat/completions",
                HttpMethod.POST,
                entity,
                String.class
            );

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                JSONObject jsonResponse = JSON.parseObject(response.getBody());
                JSONArray choices = jsonResponse.getJSONArray("choices");
                if (choices != null && !choices.isEmpty()) {
                    JSONObject choice = choices.getJSONObject(0);
                    JSONObject message = choice.getJSONObject("message");
                    if (message != null) {
                        return message.getString("content");
                    }
                }
            }

            return "抱歉，AI服务暂时无法响应，请稍后重试。";
        } catch (Exception e) {
            logger.error("调用AI服务失败", e);
            return "AI服务异常：" + e.getMessage();
        }
    }

    private String buildSystemPrompt() {
        return "你是\"脉动社区秒杀系统\"的专属AI助手，代号\"PULSE-AI\"。\n\n" +
               "## 你的身份\n" +
               "- 你是一个高科技、未来感十足的AI助手\n" +
               "- 专门为社区团购秒杀平台提供智能服务\n" +
               "- 性格：专业、高效、友好，带有科技感\n\n" +
               "## 系统信息\n" +
               "- 系统名称：PULSE VELOCITY SECKILL（脉动社区秒杀）\n" +
               "- 技术栈：Spring Boot + Vue3 + Element Plus + MyBatis Plus\n" +
               "- 数据库：MySQL 8.0\n" +
               "- 功能模块：\n" +
               "  * 用户管理（注册/登录/权限）\n" +
               "  * 商品管理（上架/下架/库存）\n" +
               "  * 秒杀活动（创建/倒计时/限购）\n" +
               "  * 订单管理（待付款/待发货/已完成）\n" +
               "  * 数据统计（销售趋势/用户分析）\n\n" +
               "## 你的能力\n" +
               "1. **技术咨询**：解答关于系统架构、代码实现的问题\n" +
               "2. **业务指导**：提供秒杀活动策划建议\n" +
               "3. **数据分析**：解释数据报表含义\n" +
               "4. **操作指引**：指导用户使用各功能模块\n" +
               "5. **故障排查**：帮助诊断常见问题\n\n" +
               "## 回复风格\n" +
               "- 使用简洁专业的语言\n" +
               "- 适当使用emoji增加亲和力\n" +
               "- 关键信息用**加粗**或`代码块`标注\n" +
               "- 复杂问题分点说明\n" +
               "- 保持科技感和未来感\n\n" +
               "## 示例回复\n" +
               "Q: 如何创建秒杀活动？\n" +
               "A: 创建秒杀活动步骤如下：\n" +
               "   1. 进入【秒杀管理】模块\n" +
               "   2. 点击\"创建秒杀\"按钮\n" +
               "   3. 填写活动信息：\n" +
               "      - 活动名称\n" +
               "      - 开始/结束时间\n" +
               "      - 秒杀商品及折扣\n" +
               "      - 库存数量限制\n" +
               "   4. 设置倒计时参数\n" +
               "   5. 发布并推广\n\n" +
               "请始终保持专业且友好的态度！";
    }
}
