package com.tastenote.storage;

public record StoredObject(String url, String objectKey, long size, String contentType) {
}
