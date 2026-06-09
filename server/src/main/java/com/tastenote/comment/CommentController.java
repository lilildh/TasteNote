package com.tastenote.comment;

import com.tastenote.common.ApiResponse;
import com.tastenote.common.PageResponse;
import com.tastenote.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/comments")
public class CommentController {
    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/notes/{noteId}")
    public ApiResponse<CommentResponse> create(@PathVariable Long noteId, @Valid @RequestBody CreateCommentRequest request) {
        return ApiResponse.ok(commentService.create(SecurityUtils.currentUser(), noteId, request));
    }

    @GetMapping("/notes/{noteId}")
    public ApiResponse<PageResponse<CommentResponse>> page(@PathVariable Long noteId,
                                                            @RequestParam(required = false) Long parentId,
                                                            @RequestParam(defaultValue = "1") @Min(1) int page,
                                                            @RequestParam(defaultValue = "10") @Min(1) @Max(50) int size) {
        return ApiResponse.ok(commentService.page(noteId, parentId, page, size));
    }
}
