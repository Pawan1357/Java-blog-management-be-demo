package com.example.blog_management.service;

import com.example.blog_management.dto.BlogResponse;
import com.example.blog_management.dto.CreateBlogRequest;
import com.example.blog_management.exception.ResourceNotFoundException;
import com.example.blog_management.model.Blog;
import com.example.blog_management.model.User;
import com.example.blog_management.repository.BlogRepository;
import com.example.blog_management.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class BlogService {

    private final BlogRepository blogRepository;
    private final UserRepository userRepository;

    public BlogService(BlogRepository blogRepository, UserRepository userRepository) {
        this.blogRepository = blogRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Unauthenticated request");
        }
        
        String email = auth.getName();
        System.out.println("✌️email --->" + email);

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Logged-in user not found: " + email));
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities()
                .stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    public BlogResponse createBlog(CreateBlogRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = getCurrentUser();

        User author;

        if (isAdmin(auth) && request.getAuthorId() != null) {
            // ADMIN can create blog for any user
            author = userRepository.findById(request.getAuthorId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Author not found"));
        } else {
            // USER or ADMIN without authorId → self
            author = currentUser;
        }

        Blog blog = new Blog(
                request.getTitle(),
                request.getContent(),
                author.getId()
        );

        Blog savedBlog = blogRepository.save(blog);

        return BlogResponse.from(savedBlog);
    }


    public List<BlogResponse> getAllBlogs() {
        return blogRepository.findAll()
                .stream()
                .map(BlogResponse::from)
                .toList();
    }

    public List<BlogResponse> getBlogsByAuthor(String authorId) {
        return blogRepository.findByAuthorId(authorId)
                .stream()
                .map(BlogResponse::from)
                .toList();
    }

    public BlogResponse getBlogById(String blogId) {
        Blog existingBlog = blogRepository.findById(blogId).orElseThrow(() -> new ResourceNotFoundException("Blog not found"));

        return BlogResponse.from(existingBlog);
    }

    public BlogResponse updateBlog(String blogId, CreateBlogRequest request) {
        Blog existingBlog = blogRepository.findById(blogId)
            .orElseThrow(() -> new ResourceNotFoundException("Blog not found"));

            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = getCurrentUser();

        if (!isAdmin(auth) && !existingBlog.getAuthorId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to edit this blog");
        }

        existingBlog.setTitle(request.getTitle());
        existingBlog.setContent(request.getContent());

        return BlogResponse.from(blogRepository.save(existingBlog));
    }
    
    public void deleteBlog(String blogId) {
        Blog blog = blogRepository.findById(blogId)
                .orElseThrow(() -> new ResourceNotFoundException("Blog not found"));
        
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = getCurrentUser();

        if (!isAdmin(auth) && !blog.getAuthorId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You are not allowed to delete this blog");
        }
    
        blogRepository.delete(blog);
    }

}
