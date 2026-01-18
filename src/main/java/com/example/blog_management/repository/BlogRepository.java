package com.example.blog_management.repository;

import com.example.blog_management.model.Blog;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface BlogRepository extends MongoRepository<Blog, String> {

    List<Blog> findByAuthorId(String authorId);
}
