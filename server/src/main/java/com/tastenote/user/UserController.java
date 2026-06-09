package com.tastenote.user;

import com.tastenote.common.ApiResponse;
import com.tastenote.security.AuthenticatedUser;
import com.tastenote.security.JwtService;
import com.tastenote.security.SecurityUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @GetMapping("/{id}")
    public ApiResponse<UserProfileResponse> profile(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok(userService.profile(id, optionalViewer(request)));
    }

    @PatchMapping("/me")
    public ApiResponse<UserSummary> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok(userService.updateProfile(SecurityUtils.currentUser().id(), request));
    }

    private AuthenticatedUser optionalViewer(HttpServletRequest request) {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return null;
        }
        return jwtService.parse(authorization.substring(7));
    }
}
