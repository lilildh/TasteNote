# TasteNote API 摘要

所有接口返回统一结构：

```json
{
  "success": true,
  "data": {},
  "message": null
}
```

## Auth

- `POST /api/auth/register`：注册并返回 JWT。
- `POST /api/auth/login`：登录并返回 JWT。
- `GET /api/auth/me`：读取当前用户，头像展示优先返回完整 `avatarUrl`，同时返回 `avatarObjectKey`。
- `PATCH /api/users/me`：更新当前用户资料；头像应使用上传接口返回的 `avatarUrl` 和 `avatarObjectKey` 一起保存。

## Notes

- `POST /api/uploads/images?usage=note|avatar`：上传笔记图或头像到 MinIO；`usage` 必填，决定对象前缀 `notes/` 或 `avatars/`，返回完整 URL 与 object key。
- `POST /api/notes`：发布多图笔记，包含店铺、标签和图片顺序。
- `GET /api/notes`：按关键词、标签、城市、商圈、店铺、作者筛选。
- `GET /api/notes/{id}`：笔记详情，包含图片、标签、店铺和当前用户互动状态。
- `GET /api/feed/home`：首页热榜信息流。
- `POST /api/feed/refresh`：手动刷新热榜。

## Interactions

- `POST /api/interactions/notes/{noteId}/like`：点赞，重复请求不重复计数。
- `DELETE /api/interactions/notes/{noteId}/like`：取消点赞，计数不扣成负数。
- `POST /api/interactions/notes/{noteId}/favorite`：收藏。
- `DELETE /api/interactions/notes/{noteId}/favorite`：取消收藏。

## Comments, Follows, Notifications

- `GET /api/comments/notes/{noteId}`：分页读取一级评论，返回每条评论前 3 条回复。
- `POST /api/comments/notes/{noteId}`：创建评论或回复。
- `POST /api/follows/{followeeId}`：关注用户。
- `DELETE /api/follows/{followeeId}`：取消关注。
- `GET /api/notifications`：通知列表。
- `GET /api/notifications/unread-count`：未读数。
- `PATCH /api/notifications/read-all`：全部已读。
