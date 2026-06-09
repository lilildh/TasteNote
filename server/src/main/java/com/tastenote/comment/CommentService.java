package com.tastenote.comment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.common.BusinessException;
import com.tastenote.common.PageResponse;
import com.tastenote.interaction.InteractionService;
import com.tastenote.note.NoteEntity;
import com.tastenote.note.NoteService;
import com.tastenote.security.AuthenticatedUser;
import com.tastenote.user.UserMapper;
import com.tastenote.user.UserSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {
    private final CommentMapper commentMapper;
    private final NoteService noteService;
    private final InteractionService interactionService;
    private final UserMapper userMapper;

    public CommentService(CommentMapper commentMapper,
                          NoteService noteService,
                          InteractionService interactionService,
                          UserMapper userMapper) {
        this.commentMapper = commentMapper;
        this.noteService = noteService;
        this.interactionService = interactionService;
        this.userMapper = userMapper;
    }

    @Transactional
    public CommentResponse create(AuthenticatedUser user, Long noteId, CreateCommentRequest request) {
        NoteEntity note = noteService.requireNote(noteId);
        CommentEntity parent = null;
        Long rootId = null;
        String type = "COMMENT";
        Long receiverId = note.getAuthorId();
        if (request.parentId() != null) {
            parent = commentMapper.selectById(request.parentId());
            if (parent == null || !parent.getNoteId().equals(noteId) || Boolean.TRUE.equals(parent.getDeleted())) {
                throw BusinessException.badRequest("父评论不存在");
            }
            rootId = parent.getRootId() == null ? parent.getId() : parent.getRootId();
            type = "REPLY";
            receiverId = parent.getUserId();
        }
        CommentEntity comment = new CommentEntity();
        comment.setNoteId(noteId);
        comment.setUserId(user.id());
        comment.setParentId(parent == null ? null : parent.getId());
        comment.setRootId(rootId);
        comment.setContent(request.content());
        comment.setDeleted(false);
        commentMapper.insert(comment);
        interactionService.increaseCommentCount(note, user.id(), receiverId, comment.getId(), type);
        return toResponse(comment, List.of());
    }

    public PageResponse<CommentResponse> page(Long noteId, Long parentId, int page, int size) {
        LambdaQueryWrapper<CommentEntity> wrapper = new LambdaQueryWrapper<CommentEntity>()
                .eq(CommentEntity::getNoteId, noteId)
                .isNull(parentId == null, CommentEntity::getParentId)
                .eq(parentId != null, CommentEntity::getParentId, parentId)
                .eq(CommentEntity::getDeleted, false);
        long total = commentMapper.selectCount(wrapper);
        wrapper.orderByDesc(CommentEntity::getCreatedAt)
                .last("LIMIT " + Math.max(0, page - 1) * size + ", " + size);
        List<CommentEntity> comments = commentMapper.selectList(wrapper);
        return new PageResponse<>(comments.stream().map(comment -> toResponse(comment, replies(comment.getId()))).toList(), total, page, size);
    }

    private List<CommentResponse> replies(Long rootId) {
        return commentMapper.selectList(new LambdaQueryWrapper<CommentEntity>()
                        .eq(CommentEntity::getRootId, rootId)
                        .eq(CommentEntity::getDeleted, false)
                        .orderByAsc(CommentEntity::getCreatedAt)
                        .last("LIMIT 0, 3"))
                .stream()
                .map(reply -> toResponse(reply, List.of()))
                .toList();
    }

    private CommentResponse toResponse(CommentEntity comment, List<CommentResponse> replies) {
        return new CommentResponse(comment.getId(), comment.getNoteId(), comment.getParentId(), comment.getRootId(),
                comment.getContent(), UserSummary.from(userMapper.selectById(comment.getUserId())),
                comment.getCreatedAt(), replies);
    }
}
