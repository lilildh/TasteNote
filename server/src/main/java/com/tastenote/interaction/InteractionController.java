package com.tastenote.interaction;

import com.tastenote.common.ApiResponse;
import com.tastenote.security.SecurityUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/interactions/notes/{noteId}")
public class InteractionController {
    private final InteractionService interactionService;

    public InteractionController(InteractionService interactionService) {
        this.interactionService = interactionService;
    }

    @PostMapping("/like")
    public ApiResponse<InteractionStateResponse> like(@PathVariable Long noteId) {
        return ApiResponse.ok(interactionService.like(SecurityUtils.currentUser(), noteId));
    }

    @DeleteMapping("/like")
    public ApiResponse<InteractionStateResponse> unlike(@PathVariable Long noteId) {
        return ApiResponse.ok(interactionService.unlike(SecurityUtils.currentUser(), noteId));
    }

    @PostMapping("/favorite")
    public ApiResponse<InteractionStateResponse> favorite(@PathVariable Long noteId) {
        return ApiResponse.ok(interactionService.favorite(SecurityUtils.currentUser(), noteId));
    }

    @DeleteMapping("/favorite")
    public ApiResponse<InteractionStateResponse> unfavorite(@PathVariable Long noteId) {
        return ApiResponse.ok(interactionService.unfavorite(SecurityUtils.currentUser(), noteId));
    }
}
