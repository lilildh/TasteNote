UPDATE likes
SET active = FALSE,
    updated_at = CURRENT_TIMESTAMP
WHERE user_id = (SELECT id FROM users WHERE username = 'demo')
  AND active = TRUE;

UPDATE favorites
SET active = FALSE,
    updated_at = CURRENT_TIMESTAMP
WHERE user_id = (SELECT id FROM users WHERE username = 'demo')
  AND active = TRUE;

UPDATE notes
SET like_count = (
      SELECT COUNT(*)
      FROM likes
      WHERE likes.note_id = notes.id
        AND likes.active = TRUE
    ),
    favorite_count = (
      SELECT COUNT(*)
      FROM favorites
      WHERE favorites.note_id = notes.id
        AND favorites.active = TRUE
    ),
    comment_count = (
      SELECT COUNT(*)
      FROM comments
      WHERE comments.note_id = notes.id
        AND comments.deleted = FALSE
    );
