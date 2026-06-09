package com.tastenote.follow;

import com.tastenote.common.ApiResponse;
import com.tastenote.common.PageResponse;
import com.tastenote.security.SecurityUtils;
import com.tastenote.user.UserSummary;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/follows")
public class FollowController {
    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    @PostMapping("/{followeeId}")
    public ApiResponse<FollowResponse> follow(@PathVariable Long followeeId) {
        return ApiResponse.ok(followService.follow(SecurityUtils.currentUser(), followeeId));
    }

    @DeleteMapping("/{followeeId}")
    public ApiResponse<FollowResponse> unfollow(@PathVariable Long followeeId) {
        return ApiResponse.ok(followService.unfollow(SecurityUtils.currentUser(), followeeId));
    }

    @GetMapping("/users/{userId}/followers")
    public ApiResponse<PageResponse<UserSummary>> followers(@PathVariable Long userId,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.ok(followService.followers(userId, page, size));
    }

    @GetMapping("/users/{userId}/following")
    public ApiResponse<PageResponse<UserSummary>> following(@PathVariable Long userId,
                                                            @RequestParam(defaultValue = "1") int page,
                                                            @RequestParam(defaultValue = "50") int size) {
        return ApiResponse.ok(followService.following(userId, page, size));
    }
}
