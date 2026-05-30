//package com.example.blog.init;
//
//import com.example.blog.entity.Article;
//import com.example.blog.service.ArticleService;
//import org.springframework.ai.document.Document;
//import org.springframework.ai.vectorstore.VectorStore;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.stereotype.Component;
//
//import java.util.List;
//import java.util.Map;
//import java.util.stream.Collectors;
//
//@Component
//public class VectorStoreInitializer implements CommandLineRunner {
//
//    private final ArticleService articleService;
//    private final VectorStore vectorStore;
//
//    public VectorStoreInitializer(ArticleService articleService, VectorStore vectorStore) {
//        this.articleService = articleService;
//        this.vectorStore = vectorStore;
//    }
//
//    @Override
//    public void run(String... args) {
//        List<Article> articles = articleService.findAll();
//
//        List<Document> documents = articles.stream()
//                .map(a -> new Document(
//                        a.getId().toString(),
//                        a.getTitle() + "\n" + a.getContent(),
//                        Map.of("title", a.getTitle(), "author", a.getAuthor())
//                ))
//                .collect(Collectors.toList());
//
//        if (!documents.isEmpty()) {
//            vectorStore.add(documents);
//            System.out.println("✅ 已向量化 " + documents.size() + " 篇文章");
//        } else {
//            System.out.println("ℹ️ 暂无文章需要向量化");
//        }
//    }
//}
