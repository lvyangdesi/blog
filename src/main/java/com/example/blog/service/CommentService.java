package com.example.blog.service;

import com.example.blog.entity.Article;
import com.example.blog.entity.Comment;
import com.example.blog.repository.ArticleRepository;
import com.example.blog.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommentService {

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ArticleRepository articleRepository;

    // 查询某篇文章的所有评论
    public List<Comment> getCommentsByArticleId(Long articleId) {
        return commentRepository.findByArticle_IdOrderByCreateTimeAsc(articleId);
    }

    // 添加评论
    public Comment addComment(Long articleId, String author, String content) {
        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new RuntimeException("文章不存在"));

        Comment comment = new Comment();
        comment.setContent(content);
        comment.setAuthor(author != null && !author.isEmpty() ? author : "匿名");
        comment.setArticle(article);
        comment.setCreateTime(LocalDateTime.now());

        return commentRepository.save(comment);
    }

    // 删除评论
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}