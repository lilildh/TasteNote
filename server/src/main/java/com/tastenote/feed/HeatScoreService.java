package com.tastenote.feed;

import com.tastenote.note.NoteEntity;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class HeatScoreService {
    public double calculate(NoteEntity note) {
        int likes = safe(note.getLikeCount());
        int favorites = safe(note.getFavoriteCount());
        int comments = safe(note.getCommentCount());
        double interactionScore = likes * 3.0 + favorites * 4.0 + comments * 5.0;
        LocalDateTime createdAt = note.getCreatedAt() == null ? LocalDateTime.now() : note.getCreatedAt();
        long ageHours = Math.max(1, Duration.between(createdAt, LocalDateTime.now()).toHours() + 1);
        return interactionScore / Math.pow(ageHours, 0.35);
    }

    private int safe(Integer value) {
        return value == null ? 0 : value;
    }
}
