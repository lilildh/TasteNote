package com.tastenote.feed;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
@ConditionalOnProperty(name = "tastenote.cache.mode", havingValue = "redis", matchIfMissing = true)
public class RedisFeedCache implements FeedCache {
    private static final String HOT_KEY = "tastenote:feed:hot";
    private static final String COUNT_PREFIX = "tastenote:note:counts:";

    private final StringRedisTemplate redisTemplate;

    public RedisFeedCache(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void refreshHotNotes(Map<Long, Double> noteScores) {
        redisTemplate.delete(HOT_KEY);
        noteScores.forEach((noteId, score) -> redisTemplate.opsForZSet().add(HOT_KEY, String.valueOf(noteId), score));
    }

    @Override
    public List<Long> hotNoteIds(int page, int size) {
        long start = (long) Math.max(0, page - 1) * size;
        long end = start + size - 1;
        Set<String> ids = redisTemplate.opsForZSet().reverseRange(HOT_KEY, start, end);
        if (ids == null) {
            return List.of();
        }
        return ids.stream().map(Long::valueOf).toList();
    }

    @Override
    public void incrementCounter(Long noteId, String field, long delta) {
        redisTemplate.opsForHash().increment(COUNT_PREFIX + noteId, field, delta);
    }
}
