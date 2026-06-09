package com.tastenote.feed;

import com.tastenote.common.ApiResponse;
import com.tastenote.common.PageResponse;
import com.tastenote.note.NoteSummaryResponse;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/feed")
public class FeedController {
    private final FeedService feedService;

    public FeedController(FeedService feedService) {
        this.feedService = feedService;
    }

    @GetMapping("/home")
    public ApiResponse<PageResponse<NoteSummaryResponse>> home(@RequestParam(defaultValue = "1") @Min(1) int page,
                                                                @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {
        return ApiResponse.ok(feedService.home(page, size));
    }

    @PostMapping("/refresh")
    public ApiResponse<Void> refresh() {
        feedService.refreshHotNotes();
        return ApiResponse.ok(null);
    }
}
