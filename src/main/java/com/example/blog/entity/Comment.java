package com.example.blog.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comment")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String content;

    private String author;

    private LocalDateTime createTime;

    // 多对一：多个评论属于一篇文章
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "article_id")
    @JsonIgnore
    private Article article;

    @Column(name = "is_summary")
    private Boolean isSummary = false;  // 默认 false，不是摘要

    // 无参构造器
    public Comment() {}

    // 有参构造器
    public Comment(String content, String author, Article article) {
        this.content = content;
        this.author = author;
        this.article = article;
        this.createTime = LocalDateTime.now();
    }

    // Getter 和 Setter
    // 加上 getter 和 setter
    public Boolean getIsSummary() { return isSummary; }
    public void setIsSummary(Boolean isSummary) { this.isSummary = isSummary; }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
    public Article getArticle() { return article; }
    public void setArticle(Article article) { this.article = article; }
}