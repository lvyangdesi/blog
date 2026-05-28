package com.example.blog.service;

import com.example.blog.entity.Article;
import com.example.blog.repository.ArticleRepository;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class AIService {

    @Value("${deepseek.api.key}")
    private String apiKey;

    private RestTemplate restTemplate = new RestTemplate();


    // 通用 AI 对话方法
    public String chat(String prompt) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("temperature", 0.7);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            String url = "https://api.deepseek.com/v1/chat/completions";
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            String body = response.getBody();

            // 解析 content
            Pattern pattern = Pattern.compile("\"content\"\\s*:\\s*\"(.*?)\"");
            Matcher matcher = pattern.matcher(body);
            if (matcher.find()) {
                return matcher.group(1);
            }
            return "AI 响应解析失败";
        } catch (Exception e) {
            e.printStackTrace();
            return "AI 调用失败：" + e.getMessage();
        }
    }

    public String generateSummary(String content) {
        // 限制内容长度，防止 token 消耗太多
        // 设置超时时间，长文本需要更长时间
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);   // 连接超时 30 秒
        factory.setReadTimeout(60000);      // 读取超时 60 秒
        this.restTemplate = new RestTemplate(factory);

        String truncated = content.length() > 2000 ? content.substring(0, 2000) : content;
        String prompt = "请用50字以内总结以下文章内容：\n" + truncated;

        System.out.println("🤖 开始调用 DeepSeek API，文章长度：" + content.length());



        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-chat");
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", prompt)
            ));
            requestBody.put("temperature", 0.7);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            // 发送请求
            String url = "https://api.deepseek.com/v1/chat/completions";
            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
            System.out.println("API 返回原始内容：" + response.getBody());
            // 解析响应（使用 org.json）
            JSONObject json = new JSONObject(response.getBody());
            String summary = json.getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content");

            return summary.length() > 100 ? summary.substring(0, 100) + "..." : summary;

        } catch (Exception e) {
            e.printStackTrace();
            return "AI 总结失败：" + e.getMessage();
        }
    }
}