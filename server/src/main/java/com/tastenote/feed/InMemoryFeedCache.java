package com.tastenote.feed;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@ConditionalOnProperty(name = "tastenote.cache.mode", havingValue = "memory")
public class InMemoryFeedCache implements FeedCache {
    private final Map<Long, Double> scores = new ConcurrentHashMap<>();

    @Override
    public void refreshHotNotes(Map<Long, Double> noteScores) {
        scores.clear();
        scores.putAll(noteScores);
    }

    @Override
    public List<Long> hotNoteIds(int page, int size) {
        long skip = (long) Math.max(0, page - 1) * size;
        return scores.entrySet().stream()
                .sorted(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()))
                .skip(skip)
                .limit(size)
                .map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public void incrementCounter(Long noteId, String field, long delta) {
        // Test/local mode keeps authoritative counts in the database.
    }
}
