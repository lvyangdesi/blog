package com.example.blog.controller;

import com.example.blog.entity.Comment;
import com.example.blog.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    // 查询文章的所有评论
    @GetMapping("/article/{articleId}")
    public List<Comment> getCommentsByArticle(@PathVariable Long articleId) {
        return commentService.getCommentsByArticleId(articleId);
    }

    // 添加评论
    @PostMapping("/article/{articleId}")
    public Comment addComment(@PathVariable Long articleId, @RequestBody Map<String, String> request) {
        String author = request.get("author");
        String content = request.get("content");
        return commentService.addComment(articleId, author, content);
    }

    // 删除评论
    @DeleteMapping("/{id}")
    public void deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
    }
}