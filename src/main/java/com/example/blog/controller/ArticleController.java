package com.example.blog.controller;

import com.example.blog.entity.*;
import com.example.blog.repository.ArticleLikeRepository;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.AIService;
import com.example.blog.service.ArticleService;
import com.example.blog.service.CommentService;
import com.example.blog.util.JwtUtil;
import com.example.blog.util.UserContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/articles")
public class ArticleController {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleLikeRepository likeRepository;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private CommentService commentService;

    @Autowired
    private AIService aiService;  // ← 加上这一行！你之前漏了

    // 查询所有文章
    @GetMapping
    public List<Article> getAll() {
        return articleService.findAll();
    }

    // 查询单篇文章
    @GetMapping("/{id}")
    public Article getById(@PathVariable Long id) {
        return articleService.findById(id).orElse(null);
    }

    // 创建文章
    @PostMapping
    public Result create(@RequestBody Article article) {
        User currentUser = UserContext.getCurrentUser();
        article.setAuthorId(currentUser.getId());
        article.setAuthor(currentUser.getNickname());
        articleService.save(article);

        // 自动生成 AI 摘要并保存为置顶评论
        String summary = aiService.generateSummary(article.getContent());
        commentService.addComment(article.getId(), "系统", "📖 AI 摘要：" + summary);

        return Result.success("发布成功", article);
    }

    // 更新文章
    @PutMapping("/{id}")
    public Article update(@PathVariable Long id, @RequestBody Article article) {
        return articleService.update(id, article);
    }

    @GetMapping("/{id}/view")
    public Result viewDetail(@PathVariable Long id) {
        Article article = articleService.findArticleById(id);
        article.setViewCount(article.getViewCount() + 1);
        articleService.save(article);
        return Result.success("success", article);
    }

    // 阅读量 +1
    @PostMapping("/{id}/view")
    public Result addView(@PathVariable Long id) {
        Article article = articleService.findArticleById(id);
        article.setViewCount(article.getViewCount() + 1);
        articleService.save(article);
        return Result.success("success", article);
    }

    // 点赞 +1（防重复）
    @PostMapping("/{id}/like")
    public Result addLike(@PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return Result.error("请先登录");
        }

        try {
            articleService.likeArticle(id, userId);
            return Result.success("点赞成功", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return Result.error("请先登录");
        }

        Article article = articleService.findArticleById(id);
        if (!article.getAuthorId().equals(currentUser.getId())) {
            return Result.error("只能删除自己的文章");
        }

        articleService.delete(id);
        return Result.success("删除成功", null);
    }

    // 搜索文章
    @GetMapping("/search")
    public List<Article> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author) {
        return articleService.searchArticles(title, author);
    }

    @PostMapping("/{id}/summary")
    public Result generateSummary(@PathVariable Long id) {
        System.out.println("✅ 收到 AI 总结请求，文章 ID：" + id);
        Article article = articleService.findArticleById(id);
        String summary = aiService.generateSummary(article.getContent());
        return Result.success(summary, null);
    }

    @GetMapping("/top-view")
    public Result getTopByViewCount() {
        Article article = articleService.findTopByViewCount();
        return Result.success("查询成功", article);
    }

    @GetMapping("/top-like")
    public Result getTopByLikeCount() {
        Article article = articleService.findTopByLikeCount();
        return Result.success("查询成功", article);
    }
}