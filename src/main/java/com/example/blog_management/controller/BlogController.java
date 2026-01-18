package com.example.blog_management.controller;

import com.example.blog_management.dto.BlogResponse;
import com.example.blog_management.dto.CreateBlogRequest;
import com.example.blog_management.service.BlogService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/blogs")
public class BlogController {

    private final BlogService blogService;

    public BlogController(BlogService blogService) {
        this.blogService = blogService;
    }

    // CREATE blog
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    @PostMapping
    public BlogResponse createBlog(@Valid @RequestBody CreateBlogRequest request) {
        return blogService.createBlog(request);
    }


    // GET all blogs
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    @GetMapping
    public List<BlogResponse> getAllBlogs() {
        return blogService.getAllBlogs();
    }

    // GET blogs by author
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    @GetMapping("/author/{authorId}")
    public List<BlogResponse> getBlogsByAuthor(@PathVariable String authorId) {
        return blogService.getBlogsByAuthor(authorId);
    }

    // GET blogs by blog id
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    @GetMapping("/blogId/{id}")
    public BlogResponse getBlogById(@PathVariable String id) {
        return blogService.getBlogById(id);
    }

    // UPDATE blog
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    @PutMapping("/{id}")
    public BlogResponse updateBlog(@PathVariable String id, @Valid @RequestBody CreateBlogRequest request) {
        return blogService.updateBlog(id, request);
    }
    
    // DELETE blog
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteBlog(@PathVariable String id) {
        blogService.deleteBlog(id);
    }

}
