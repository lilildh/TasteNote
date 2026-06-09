package com.tastenote.note;

import com.tastenote.common.ApiResponse;
import com.tastenote.common.PageResponse;
import com.tastenote.security.AuthenticatedUser;
import com.tastenote.security.JwtService;
import com.tastenote.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpHeaders;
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
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService noteService;
    private final JwtService jwtService;

    public NoteController(NoteService noteService, JwtService jwtService) {
        this.noteService = noteService;
        this.jwtService = jwtService;
    }

    @PostMapping
    public ApiResponse<NoteDetailResponse> create(@Valid @RequestBody CreateNoteRequest request) {
        return ApiResponse.ok(noteService.create(SecurityUtils.currentUser(), request));
    }

    @GetMapping
    public ApiResponse<PageResponse<NoteSummaryResponse>> search(@RequestParam(required = false) String keyword,
                                                                  @RequestParam(required = false) String tag,
                                                                  @RequestParam(required = false) String city,
                                                                  @RequestParam(required = false) String district,
                                                                  @RequestParam(required = false) Long shopId,
                                                                  @RequestParam(required = false) Long authorId,
                                                                  @RequestParam(required = false) Long likedById,
                                                                  @RequestParam(required = false) Long favoritedById,
                                                                  @RequestParam(defaultValue = "newest") String sort,
                                                                  @RequestParam(defaultValue = "1") @Min(1) int page,
                                                                  @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size) {
        return ApiResponse.ok(noteService.search(keyword, tag, city, district, shopId, authorId, likedById,
                favoritedById, sort, page, size));
    }

    @GetMapping("/{id}")
    public ApiResponse<NoteDetailResponse> detail(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok(noteService.detail(id, optionalViewer(request)));
    }

    private AuthenticatedUser optionalViewer(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return jwtService.parse(authorization.substring(7));
    }
}
