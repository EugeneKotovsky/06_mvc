package ru.netology.repository;

import org.springframework.stereotype.Repository;

import ru.netology.exception.NotFoundException;
import ru.netology.model.Post;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class PostRepository {

    private final ConcurrentHashMap<Long, Post> posts = new ConcurrentHashMap<>();
    private final AtomicLong idCounter = new AtomicLong(0);

    public List<Post> all() {
        final var result = new ArrayList<Post>();
        for (Post post : posts.values()) {
            if (!post.isRemoved()) {
                result.add(post);
            }
        }
        return result;
    }

    public Optional<Post> getById(long id) {
        final var post = posts.get(id);
        if (post == null || post.isRemoved()) {
            return Optional.empty();
        }
        return Optional.of(post);
    }

    public Post save(Post post) {
        if (post.getId() == 0) {
            long id = idCounter.incrementAndGet();
            post.setId(id);
            post.setRemoved(false);
            posts.put(id, post);
            return post;
        }

        final var existing = posts.get(post.getId());
        if (existing == null || existing.isRemoved()) {
            throw new NotFoundException("Post with id " + post.getId() + " not found");
        }

        post.setRemoved(false);
        posts.put(post.getId(), post);
        return post;
    }

    public void removeById(long id) {
        final var post = posts.get(id);
        if (post == null || post.isRemoved()) {
            throw new NotFoundException("Post with id " + id + " not found");
        }
        post.setRemoved(true);
    }
}