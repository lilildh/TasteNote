package com.tastenote.feed;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.common.PageResponse;
import com.tastenote.note.NoteEntity;
import com.tastenote.note.NoteMapper;
import com.tastenote.note.NoteService;
import com.tastenote.note.NoteSummaryResponse;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FeedService {
    private final NoteMapper noteMapper;
    private final NoteService noteService;
    private final HeatScoreService heatScoreService;
    private final FeedCache feedCache;

    public FeedService(NoteMapper noteMapper, NoteService noteService, HeatScoreService heatScoreService, FeedCache feedCache) {
        this.noteMapper = noteMapper;
        this.noteService = noteService;
        this.heatScoreService = heatScoreService;
        this.feedCache = feedCache;
    }

    public PageResponse<NoteSummaryResponse> home(int page, int size) {
        List<Long> ids = feedCache.hotNoteIds(page, size);
        if (ids.isEmpty()) {
            refreshHotNotes();
            ids = feedCache.hotNoteIds(page, size);
        }
        if (ids.isEmpty()) {
            return noteService.search(null, null, null, null, null, null, null, null, "hot", page, size);
        }
        Map<Long, NoteEntity> notesById = noteMapper.selectBatchIds(ids).stream()
                .collect(Collectors.toMap(NoteEntity::getId, Function.identity()));
        List<NoteEntity> ordered = ids.stream()
                .map(notesById::get)
                .filter(note -> note != null && "PUBLISHED".equals(note.getStatus()))
                .toList();
        long total = noteMapper.selectCount(new LambdaQueryWrapper<NoteEntity>().eq(NoteEntity::getStatus, "PUBLISHED"));
        return new PageResponse<>(noteService.toSummaries(ordered), total, page, size);
    }

    @Transactional
    @Scheduled(fixedDelay = 300_000, initialDelay = 60_000)
    public void refreshHotNotes() {
        List<NoteEntity> notes = noteMapper.selectList(new LambdaQueryWrapper<NoteEntity>().eq(NoteEntity::getStatus, "PUBLISHED"));
        Map<Long, Double> scores = notes.stream()
                .peek(note -> {
                    note.setHeatScore(heatScoreService.calculate(note));
                    noteMapper.updateById(note);
                })
                .sorted(Comparator.comparing(NoteEntity::getHeatScore).reversed())
                .collect(Collectors.toMap(NoteEntity::getId, NoteEntity::getHeatScore, (a, b) -> a, LinkedHashMap::new));
        feedCache.refreshHotNotes(scores);
    }
}
