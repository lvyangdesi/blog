package com.example.blog.service;


import com.example.blog.entity.ArticleLike;
import com.example.blog.entity.User;
import com.example.blog.repository.ArticleLikeRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import com.example.blog.entity.Article;
import com.example.blog.repository.ArticleRepository;
import com.example.blog.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ArticleService {

    @Autowired
    private ArticleRepository articleRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArticleLikeRepository likeRepository;

    public Article findTopByViewCount() {
        return articleRepository.findFirstByOrderByViewCountDesc()
                .orElseThrow(() -> new RuntimeException("暂无文章"));
    }

    public Article findTopByLikeCount() {
        return articleRepository.findFirstByOrderByLikeCountDesc()
                .orElseThrow(() -> new RuntimeException("暂无文章"));
    }

    // 批量查询文章
    public List<Article> findByIds(List<Long> ids) {
        return articleRepository.findAllById(ids);
    }

    // 点赞（不能重复）
    @Transactional
    public void likeArticle(Long articleId, Long userId) {
        // 1. 检查是否已经点过赞
        if (likeRepository.existsByArticleIdAndUserId(articleId, userId)) {
            throw new RuntimeException("你已经点过赞啦～");
        }

        // 2. 记录点赞
        ArticleLike like = new ArticleLike();
        like.setArticleId(articleId);
        like.setUserId(userId);
        like.setCreateTime(LocalDateTime.now());
        likeRepository.save(like);

        // 3. 文章的点赞量 +1
        Article article = findArticleById(articleId);
        article.setLikeCount(article.getLikeCount() + 1);
        articleRepository.save(article);
    }

    // 查询所有文章
    public List<Article> findAll() {
        return articleRepository.findAll(Sort.by(Sort.Direction.DESC, "createTime"));
    }

    // 按ID查询
    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    // 新方法（推荐）
    public Article findArticleById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
    }


    // 保存文章
    public Article save(Article article) {
        article.setCreateTime(LocalDateTime.now());
        return articleRepository.save(article);
    }

    // 更新文章
    public Article update(Long id, Article updatedArticle) {
        Article existing = findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));
        if (updatedArticle.getTitle() != null) {
            existing.setTitle(updatedArticle.getTitle());
        }
        if (updatedArticle.getContent() != null) {
            existing.setContent(updatedArticle.getContent());
        }
        if (updatedArticle.getAuthor() != null) {
            existing.setAuthor(updatedArticle.getAuthor());
        }
        return articleRepository.save(existing);
    }

    // 删除文章
    @Transactional
    public void delete(Long id) {
        // 1. 找到要删的文章
        Article article = findById(id)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        // 2. 获取当前登录用户的用户名
        String username = SecurityContextHolder.getContext().getAuthentication().getName();

        // 3. 根据用户名查用户 ID
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        Long currentUserId = currentUser.getId();

        // 4. 检查权限（作者 ID 必须等于当前用户 ID）
        if (!article.getAuthorId().equals(currentUserId)) {
            throw new RuntimeException("你不能删除别人的文章！");
        }

        // 5. 删除
        System.out.println("正在删" + "除文章 ID: " + id);
        articleRepository.delete(article);
        articleRepository.deleteById(id);
        System.out.println("=== 删除完成");
    }
    // 按标题搜索
    public List<Article> searchByTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            return findAll();
        }
        return articleRepository.findByTitleContainingIgnoreCase(title);
    }

    // 按作者搜索
    public List<Article> searchByAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            return findAll();
        }
        return articleRepository.findByAuthorContainingIgnoreCase(author);
    }

    // 组合搜索
    public List<Article> searchArticles(String title, String author) {
        // 如果两个参数都为空，返回所有文章
        if ((title == null || title.trim().isEmpty()) &&
                (author == null || author.trim().isEmpty())) {
            return findAll();
        }
        // 处理空字符串为 null
        String titleParam = (title != null && !title.trim().isEmpty()) ? title.trim() : null;
        String authorParam = (author != null && !author.trim().isEmpty()) ? author.trim() : null;
        return articleRepository.searchArticles(titleParam, authorParam);
    }
}