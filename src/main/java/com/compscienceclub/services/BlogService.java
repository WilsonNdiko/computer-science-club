package com.compscienceclub.services;

import com.compscienceclub.data.BlogPost;
import com.compscienceclub.data.BlogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BlogService {

    @Autowired
    private BlogRepository blogRepository;

    public BlogPost submitPost(String title, String content, String category) {
        // Get current user ID (from auth; expand later)
        Long userId = 1L; // Placeholder: Use SecurityContextHolder to get user ID
        BlogPost post = new BlogPost(title, content, category);
        post.setStatus("PENDING");
        return blogRepository.save(post);
    }

    public List<BlogPost> getApprovedPosts() {
        return blogRepository.findByStatus("APPROVED");
    }

    // For admin: approve/reject
    public void approvePost(Long postId) {
        BlogPost post = blogRepository.findById(postId).orElseThrow();
        post.setStatus("APPROVED");
        blogRepository.save(post);
        // TODO: Send email notification (Trello Enhancement)
    }
}
