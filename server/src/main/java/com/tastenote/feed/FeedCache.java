package com.tastenote.feed;

import java.util.List;
import java.util.Map;

public interface FeedCache {
    void refreshHotNotes(Map<Long, Double> noteScores);

    List<Long> hotNoteIds(int page, int size);

    void incrementCounter(Long noteId, String field, long delta);
}
