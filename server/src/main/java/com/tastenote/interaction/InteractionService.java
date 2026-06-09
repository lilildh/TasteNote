package com.tastenote.interaction;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.feed.FeedCache;
import com.tastenote.note.NoteEntity;
import com.tastenote.note.NoteMapper;
import com.tastenote.note.NoteService;
import com.tastenote.security.AuthenticatedUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InteractionService {
    private final LikeMapper likeMapper;
    private final FavoriteMapper favoriteMapper;
    private final InteractionEventMapper eventMapper;
    private final NoteMapper noteMapper;
    private final NoteService noteService;
    private final FeedCache feedCache;
    private final InteractionEventPublisher eventPublisher;

    public InteractionService(LikeMapper likeMapper,
                              FavoriteMapper favoriteMapper,
                              InteractionEventMapper eventMapper,
                              NoteMapper noteMapper,
                              NoteService noteService,
                              FeedCache feedCache,
                              InteractionEventPublisher eventPublisher) {
        this.likeMapper = likeMapper;
        this.favoriteMapper = favoriteMapper;
        this.eventMapper = eventMapper;
        this.noteMapper = noteMapper;
        this.noteService = noteService;
        this.feedCache = feedCache;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public InteractionStateResponse like(AuthenticatedUser user, Long noteId) {
        NoteEntity note = noteService.requireNote(noteId);
        LikeEntity like = likeMapper.selectOne(new LambdaQueryWrapper<LikeEntity>()
                .eq(LikeEntity::getUserId, user.id()).eq(LikeEntity::getNoteId, noteId));
        boolean changed = false;
        if (like == null) {
            like = new LikeEntity();
            like.setUserId(user.id());
            like.setNoteId(noteId);
            like.setActive(true);
            likeMapper.insert(like);
            changed = true;
        } else if (!Boolean.TRUE.equals(like.getActive())) {
            like.setActive(true);
            likeMapper.updateById(like);
            changed = true;
        }
        if (changed) {
            updateCounts(note, 1, 0, 0);
            publish("LIKE", user.id(), note.getAuthorId(), noteId, like.getId());
        }
        return state(noteId, true);
    }

    @Transactional
    public InteractionStateResponse unlike(AuthenticatedUser user, Long noteId) {
        NoteEntity note = noteService.requireNote(noteId);
        LikeEntity like = likeMapper.selectOne(new LambdaQueryWrapper<LikeEntity>()
                .eq(LikeEntity::getUserId, user.id()).eq(LikeEntity::getNoteId, noteId));
        if (like != null && Boolean.TRUE.equals(like.getActive())) {
            like.setActive(false);
            likeMapper.updateById(like);
            updateCounts(note, -1, 0, 0);
        }
        return state(noteId, false);
    }

    @Transactional
    public InteractionStateResponse favorite(AuthenticatedUser user, Long noteId) {
        NoteEntity note = noteService.requireNote(noteId);
        FavoriteEntity favorite = favoriteMapper.selectOne(new LambdaQueryWrapper<FavoriteEntity>()
                .eq(FavoriteEntity::getUserId, user.id()).eq(FavoriteEntity::getNoteId, noteId));
        boolean changed = false;
        if (favorite == null) {
            favorite = new FavoriteEntity();
            favorite.setUserId(user.id());
            favorite.setNoteId(noteId);
            favorite.setActive(true);
            favoriteMapper.insert(favorite);
            changed = true;
        } else if (!Boolean.TRUE.equals(favorite.getActive())) {
            favorite.setActive(true);
            favoriteMapper.updateById(favorite);
            changed = true;
        }
        if (changed) {
            updateCounts(note, 0, 1, 0);
            publish("FAVORITE", user.id(), note.getAuthorId(), noteId, favorite.getId());
        }
        return state(noteId, true);
    }

    @Transactional
    public InteractionStateResponse unfavorite(AuthenticatedUser user, Long noteId) {
        NoteEntity note = noteService.requireNote(noteId);
        FavoriteEntity favorite = favoriteMapper.selectOne(new LambdaQueryWrapper<FavoriteEntity>()
                .eq(FavoriteEntity::getUserId, user.id()).eq(FavoriteEntity::getNoteId, noteId));
        if (favorite != null && Boolean.TRUE.equals(favorite.getActive())) {
            favorite.setActive(false);
            favoriteMapper.updateById(favorite);
            updateCounts(note, 0, -1, 0);
        }
        return state(noteId, false);
    }

    public InteractionStateResponse state(Long noteId, boolean active) {
        NoteEntity note = noteService.requireNote(noteId);
        return new InteractionStateResponse(noteId, active, note.getLikeCount(), note.getFavoriteCount(), note.getCommentCount());
    }

    public void increaseCommentCount(NoteEntity note, Long actorId, Long receiverId, Long bizId, String type) {
        updateCounts(note, 0, 0, 1);
        publish(type, actorId, receiverId, note.getId(), bizId);
    }

    private void updateCounts(NoteEntity note, int likeDelta, int favoriteDelta, int commentDelta) {
        note.setLikeCount(Math.max(0, note.getLikeCount() + likeDelta));
        note.setFavoriteCount(Math.max(0, note.getFavoriteCount() + favoriteDelta));
        note.setCommentCount(Math.max(0, note.getCommentCount() + commentDelta));
        noteMapper.updateById(note);
        if (likeDelta != 0) {
            feedCache.incrementCounter(note.getId(), "likeCount", likeDelta);
        }
        if (favoriteDelta != 0) {
            feedCache.incrementCounter(note.getId(), "favoriteCount", favoriteDelta);
        }
        if (commentDelta != 0) {
            feedCache.incrementCounter(note.getId(), "commentCount", commentDelta);
        }
        noteService.refreshHeatScore(note.getId());
    }

    private void publish(String type, Long actorId, Long receiverId, Long noteId, Long bizId) {
        InteractionEventEntity event = new InteractionEventEntity();
        event.setEventType(type);
        event.setActorId(actorId);
        event.setReceiverId(receiverId);
        event.setNoteId(noteId);
        event.setBizId(bizId);
        event.setPayload("{}");
        event.setStatus("PENDING");
        eventMapper.insert(event);
        eventPublisher.publish(new InteractionEventMessage(event.getId(), type, actorId, receiverId, noteId, bizId));
        event.setStatus("SENT");
        eventMapper.updateById(event);
    }
}
