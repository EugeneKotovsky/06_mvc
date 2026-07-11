package ru.netology.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import ru.netology.model.Post;

@Repository
public class PostRepository {

    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<Long, Post> removedPosts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public List<Post> all() {
        return new ArrayList<>(posts.values());
    }

    public Optional<Post> getById(long id) {
        return Optional.ofNullable(posts.get(id));
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            long id = idCounter.incrementAndGet();
            post.setId(id);
        }
        removedPosts.remove(post.getId());
        posts.put(post.getId(), post);
        return post;
    }

    public boolean removeById(long id) {
        Post removed = posts.remove(id);
        if (removed == null) {
            return false;
        }
        removedPosts.put(id, removed);
        return true;
    }
}