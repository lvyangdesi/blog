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
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

//import javax.xml.transform.Result;
import java.util.List;
import java.lang.RuntimeException;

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

    // 鏌ヨ鎵€鏈夋枃绔?
    @GetMapping
    public List<Article> getAll() {
        return articleService.findAll();
    }

    // 鏌ヨ鍗曠瘒鏂囩珷
    @GetMapping("/{id}")
    public Article getById(@PathVariable Long id) {
        return articleService.findById(id).orElse(null);
    }

    // 鍒涘缓鏂囩珷
    @PostMapping
    public Result create(@RequestBody Article article) {
        User currentUser = UserContext.getCurrentUser();
        article.setAuthorId(currentUser.getId());
        article.setAuthor(currentUser.getNickname());
        articleService.save(article);

        // 鉁?鑷姩鐢熸垚 AI 鎽樿骞朵繚瀛樹负缃《璇勮
        String summary = aiService.generateSummary(article.getContent());
        commentService.addComment(article.getId(), "绯荤粺", "馃摉 AI 鎽樿锛? + summary);

        return Result.success("鍙戝竷鎴愬姛", article);
    }
    // 鏇存柊鏂囩珷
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

    // 闃呰閲?+1
    @PostMapping("/{id}/view")
    public Result addView(@PathVariable Long id) {
        Article article = articleService.findArticleById(id);
        article.setViewCount(article.getViewCount() + 1);
        articleService.save(article);
        return Result.success("success", article);
    }

    // 鐐硅禐 +1锛堥槻姝㈤噸澶嶇偣璧炲厛涓嶅姞锛屽仛鎴愮偣涓€娆?+1锛?
    @PostMapping("/{id}/like")
    public Result addLike(@PathVariable Long id) {
        Long userId = UserContext.getCurrentUserId();
        if (userId == null) {
            return Result.error("璇峰厛鐧诲綍");
        }

        try {
            articleService.likeArticle(id, userId);
            return Result.success("鐐硅禐鎴愬姛", null);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        User currentUser = UserContext.getCurrentUser();
        if (currentUser == null) {
            return Result.error("璇峰厛鐧诲綍");
        }

        Article article = articleService.findArticleById(id);
        if (!article.getAuthorId().equals(currentUser.getId())) {
            return Result.error("鍙兘鍒犻櫎鑷繁鐨勬枃绔?);
        }

        articleService.delete(id);
        return Result.success("鍒犻櫎鎴愬姛", null);
    }
    // 鎼滅储鏂囩珷
    @GetMapping("/search")
    public List<Article> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author) {
        return articleService.searchArticles(title, author);
    }
    @Autowired
    private AIService aiService;

    @PostMapping("/{id}/summary")
    public Result generateSummary(@PathVariable Long id) {
        System.out.println("鉁?鏀跺埌 AI 鎬荤粨璇锋眰锛屾枃绔?ID锛? + id);
        Article article = articleService.findArticleById(id);
        String summary = aiService.generateSummary(article.getContent());
        return Result.success(summary, null);
    }

    @GetMapping("/top-view")
    public Result getTopByViewCount() {
        Article article = articleService.findTopByViewCount();
        return Result.success("鏌ヨ鎴愬姛", article);   // 鈫?杩斿洖鏂囩珷瀵硅薄锛屼笉鏄瓧绗︿覆
    }

    @GetMapping("/top-like")
    public Result getTopByLikeCount() {
        Article article = articleService.findTopByLikeCount();
        return Result.success("鏌ヨ鎴愬姛", article);
    }
}

