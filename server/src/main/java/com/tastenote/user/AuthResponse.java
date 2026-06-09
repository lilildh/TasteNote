package com.tastenote.user;

public record AuthResponse(String token, UserSummary user) {
}
