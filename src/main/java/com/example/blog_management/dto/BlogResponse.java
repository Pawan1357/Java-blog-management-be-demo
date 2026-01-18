package com.example.blog_management.dto;

import com.example.blog_management.model.Blog;

public class BlogResponse {

    private String id;
    private String title;
    private String content;
    private String authorId;

    public BlogResponse(String id, String title, String content, String authorId) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.authorId = authorId;
    }

    public static BlogResponse from(Blog blog) {
        return new BlogResponse(
                blog.getId(),
                blog.getTitle(),
                blog.getContent(),
                blog.getAuthorId()
        );
    }

    // getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getAuthorId() {
        return authorId;
    }
}
