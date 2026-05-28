package com.example.blog.controller;

import com.example.blog.entity.Article;
import com.example.blog.entity.Result;
import com.example.blog.service.AIService;
import com.example.blog.service.ArticleService;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/ai-search")
public class AISearchController {

    private final VectorStore vectorStore;
    private final ArticleService articleService;
    private final AIService aiService;

    public AISearchController(VectorStore vectorStore,
                              ArticleService articleService,
                              AIService aiService) {
        this.vectorStore = vectorStore;
        this.articleService = articleService;
        this.aiService = aiService;
    }

    @PostMapping
    public Result aiSearch(@RequestBody Map<String, String> request) {
        String question = request.get("question");

        // 1. 向量检索：找到最相关的 3 篇文章
        List<Document> similarDocs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question)
                        .topK(3)
                        .similarityThreshold(0.5)
                        .build()
        );

        if (similarDocs.isEmpty()) {
            return Result.success("未找到相关文章", List.of());
        }

        // 2. 把检索到的文章内容发给 AI 生成回答
        StringBuilder context = new StringBuilder();
        for (Document doc : similarDocs) {
            context.append("标题：").append(doc.getMetadata().get("title"))
                    .append("\n内容：").append(doc.getText())
                    .append("\n---\n");
        }

        String prompt = "用户问：" + question + "\n\n根据以下文章回答：\n" + context;
        String answer = aiService.chat(prompt);

        // 3. 返回文章列表（供前端显示卡片）
        List<Long> ids = similarDocs.stream()
                .map(d -> Long.parseLong(d.getId()))
                .collect(Collectors.toList());
        List<Article> results = articleService.findByIds(ids);

        return Result.success(answer, results);
    }
}
