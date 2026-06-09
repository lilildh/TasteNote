package com.tastenote.storage;

import com.tastenote.common.BusinessException;

public enum UploadUsage {
    AVATAR("avatar", "avatars"),
    NOTE("note", "notes");

    private final String value;
    private final String prefix;

    UploadUsage(String value, String prefix) {
        this.value = value;
        this.prefix = prefix;
    }

    public String prefix() {
        return prefix;
    }

    public static UploadUsage fromRequest(String value) {
        if (value == null || value.isBlank()) {
            throw BusinessException.badRequest("usage 必填，仅支持 avatar 或 note");
        }
        for (UploadUsage usage : values()) {
            if (usage.value.equals(value.trim())) {
                return usage;
            }
        }
        throw BusinessException.badRequest("usage 仅支持 avatar 或 note");
    }
}
