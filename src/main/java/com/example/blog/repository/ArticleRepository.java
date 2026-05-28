package com.example.blog.repository;

import com.example.blog.entity.Article;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ArticleRepository extends JpaRepository<Article, Long> {

    // 按标题模糊搜索（不区分大小写）
    List<Article> findByTitleContainingIgnoreCase(String title);

    // 按作者模糊搜索
    List<Article> findByAuthorContainingIgnoreCase(String author);

    // 组合搜索（标题 + 作者）
    @Query("SELECT a FROM Article a WHERE " +
            "(:title IS NULL OR a.title LIKE %:title%) AND " +
            "(:author IS NULL OR a.author LIKE %:author%)")
    List<Article> searchArticles(@Param("title") String title,
                                 @Param("author") String author);

    // 阅读量最高的第一篇
    Optional<Article> findFirstByOrderByViewCountDesc();

    // 点赞数最高的第一篇
    Optional<Article> findFirstByOrderByLikeCountDesc();
}