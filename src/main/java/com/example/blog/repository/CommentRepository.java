package com.example.blog.repository;

import com.example.blog.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // ✅ 正确：根据文章ID查询评论（按时间正序）
    List<Comment> findByArticle_IdOrderByCreateTimeAsc(Long articleId);

    // ✅ 根据文章ID删除所有评论
    void deleteByArticle_Id(Long articleId);
}