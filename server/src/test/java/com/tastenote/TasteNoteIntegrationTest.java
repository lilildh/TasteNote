package com.tastenote;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.feed.HeatScoreService;
import com.tastenote.note.NoteEntity;
import com.tastenote.user.UserEntity;
import com.tastenote.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TasteNoteIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @Autowired
    HeatScoreService heatScoreService;

    @Autowired
    UserMapper userMapper;

    @Test
    void flywaySeededDemoContentIsServedFromDatabase() throws Exception {
        MvcResult feed = mockMvc.perform(get("/api/feed/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(6))
                .andExpect(jsonPath("$.data.items[0].id").isNumber())
                .andExpect(jsonPath("$.data.items[0].coverUrl").isNotEmpty())
                .andReturn();

        long noteId = objectMapper.readTree(feed.getResponse().getContentAsString())
                .get("data").get("items").get(0).get("id").asLong();

        mockMvc.perform(get("/api/notes/" + noteId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.images[0].objectKey").value(org.hamcrest.Matchers.startsWith("seed/")))
                .andExpect(jsonPath("$.data.author.id").isNumber());

        mockMvc.perform(get("/api/notes")
                        .param("keyword", "拉面")
                        .param("tag", "拉面")
                        .param("city", "东京"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1));
    }

    @Test
    void seededDemoUserStartsWithoutPersonalInteractions() throws Exception {
        Long demoUserId = userMapper.selectOne(new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getUsername, "demo"))
                .getId();

        mockMvc.perform(get("/api/notes").param("likedById", demoUserId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.items").isEmpty());
        mockMvc.perform(get("/api/notes").param("favoritedById", demoUserId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0))
                .andExpect(jsonPath("$.data.items").isEmpty());
    }

    @Test
    void imageUploadRequiresExplicitUsage() throws Exception {
        AuthSession user = register("upload_usage_required", "上传校验用户");
        MockMultipartFile file = new MockMultipartFile("file", "shop.png", "image/png", "image".getBytes());

        mockMvc.perform(multipart("/api/uploads/images").file(file).header("Authorization", bearer(user.token())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("usage")));

        mockMvc.perform(multipart("/api/uploads/images").file(file)
                        .param("usage", "banner")
                        .header("Authorization", bearer(user.token())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("avatar 或 note")));
    }

    @Test
    void imageUploadUsesUsageSpecificObjectPrefixes() throws Exception {
        AuthSession user = register("upload_usage_prefix", "上传路径用户");
        MockMultipartFile file = new MockMultipartFile("file", "shop.png", "image/png", "image".getBytes());

        mockMvc.perform(multipart("/api/uploads/images").file(file)
                        .param("usage", "note")
                        .header("Authorization", bearer(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.objectKey").value(org.hamcrest.Matchers.startsWith("notes/")))
                .andExpect(jsonPath("$.data.url").value(org.hamcrest.Matchers.containsString("/notes/")));
    }

    @Test
    void fullProductLoopSupportsContentInteractionsAndNotifications() throws Exception {
        AuthSession author = register("author_a", "作者A");
        AuthSession reader = register("reader_b", "读者B");

        JsonNode upload = uploadImage(author.token());
        Long noteId = createNote(author.token(), upload.get("url").asText(), upload.get("objectKey").asText());

        mockMvc.perform(get("/api/notes")
                        .param("keyword", "手作")
                        .param("tag", "brunch")
                        .param("city", "上海"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(noteId));

        mockMvc.perform(get("/api/users/" + author.userId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.noteCount").value(1));

        mockMvc.perform(post("/api/interactions/notes/" + noteId + "/like").header("Authorization", bearer(reader.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.likeCount").value(1));
        mockMvc.perform(post("/api/interactions/notes/" + noteId + "/like").header("Authorization", bearer(reader.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.likeCount").value(1));
        mockMvc.perform(post("/api/interactions/notes/" + noteId + "/favorite").header("Authorization", bearer(reader.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.favoriteCount").value(1));

        Long commentId = createComment(reader.token(), noteId, null, "这家店的可颂值得专门去一次");
        createComment(author.token(), noteId, commentId, "谢谢推荐，我下次试试可颂");

        mockMvc.perform(post("/api/follows/" + author.userId()).header("Authorization", bearer(reader.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(true));
        mockMvc.perform(post("/api/follows/" + author.userId()).header("Authorization", bearer(reader.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.active").value(true));
        mockMvc.perform(get("/api/follows/users/" + author.userId() + "/followers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(reader.userId()))
                .andExpect(jsonPath("$.data.items[0].nickname").value("读者B"));
        mockMvc.perform(get("/api/follows/users/" + reader.userId() + "/following"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(author.userId()))
                .andExpect(jsonPath("$.data.items[0].nickname").value("作者A"));

        mockMvc.perform(post("/api/feed/refresh").header("Authorization", bearer(author.token())))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/feed/home"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items[*].id", hasItem(noteId.intValue())));

        mockMvc.perform(get("/api/notes/" + noteId).header("Authorization", bearer(reader.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.liked").value(true))
                .andExpect(jsonPath("$.data.favorited").value(true))
                .andExpect(jsonPath("$.data.commentCount").value(2))
                .andExpect(jsonPath("$.data.followedAuthor").value(true));

        mockMvc.perform(get("/api/notes").param("likedById", reader.userId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(noteId));
        mockMvc.perform(get("/api/notes").param("favoritedById", reader.userId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.items[0].id").value(noteId));
        mockMvc.perform(get("/api/notes").param("likedById", author.userId().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(0));

        mockMvc.perform(get("/api/notifications/unread-count").header("Authorization", bearer(author.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(4));
        mockMvc.perform(patch("/api/notifications/read-all").header("Authorization", bearer(author.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(0));
    }

    @Test
    void authenticatedUserCanUpdateProfile() throws Exception {
        AuthSession user = register("profile_editor", "原昵称");

        mockMvc.perform(patch("/api/users/me")
                        .header("Authorization", bearer(user.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of(
                                "nickname", "新的厨师名",
                                "bio", "今天开始认真记录每一顿饭。",
                                "avatarUrl", "http://localhost:9000/tastenote/avatars/2026-06-09/avatar.png",
                                "avatarObjectKey", "avatars/2026-06-09/avatar.png"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(user.userId()))
                .andExpect(jsonPath("$.data.nickname").value("新的厨师名"))
                .andExpect(jsonPath("$.data.bio").value("今天开始认真记录每一顿饭。"))
                .andExpect(jsonPath("$.data.avatarUrl").value("http://localhost:9000/tastenote/avatars/2026-06-09/avatar.png"))
                .andExpect(jsonPath("$.data.avatarObjectKey").value("avatars/2026-06-09/avatar.png"));

        mockMvc.perform(get("/api/users/" + user.userId()).header("Authorization", bearer(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("新的厨师名"))
                .andExpect(jsonPath("$.data.bio").value("今天开始认真记录每一顿饭。"))
                .andExpect(jsonPath("$.data.avatarUrl").value("http://localhost:9000/tastenote/avatars/2026-06-09/avatar.png"))
                .andExpect(jsonPath("$.data.avatarObjectKey").value("avatars/2026-06-09/avatar.png"));

        mockMvc.perform(get("/api/auth/me").header("Authorization", bearer(user.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.nickname").value("新的厨师名"))
                .andExpect(jsonPath("$.data.bio").value("今天开始认真记录每一顿饭。"))
                .andExpect(jsonPath("$.data.avatarObjectKey").value("avatars/2026-06-09/avatar.png"));
    }

    @Test
    void heatScoreDecaysWithAgeAndRewardsInteractions() {
        NoteEntity fresh = new NoteEntity();
        fresh.setLikeCount(1);
        fresh.setFavoriteCount(0);
        fresh.setCommentCount(0);
        fresh.setCreatedAt(LocalDateTime.now());

        NoteEntity oldPopular = new NoteEntity();
        oldPopular.setLikeCount(10);
        oldPopular.setFavoriteCount(4);
        oldPopular.setCommentCount(3);
        oldPopular.setCreatedAt(LocalDateTime.now().minusDays(7));

        assertThat(heatScoreService.calculate(oldPopular)).isGreaterThan(heatScoreService.calculate(fresh));
    }

    private AuthSession register(String username, String nickname) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("username", username, "password", "secret123", "nickname", nickname))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.token").isNotEmpty())
                .andReturn();
        JsonNode data = objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
        return new AuthSession(data.get("token").asText(), data.get("user").get("id").asLong());
    }

    private JsonNode uploadImage(String token) throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "shop.png", "image/png", "image".getBytes());
        MvcResult result = mockMvc.perform(multipart("/api/uploads/images").file(file)
                        .param("usage", "note")
                        .header("Authorization", bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.objectKey").isNotEmpty())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data");
    }

    private Long createNote(String token, String imageUrl, String objectKey) throws Exception {
        Map<String, Object> request = Map.of(
                "title", "周末手作 brunch 探店",
                "content", "开放式厨房能看到手作过程，咖啡和甜点都稳定。",
                "city", "上海",
                "district", "徐汇",
                "shop", Map.of("name", "梧桐巷咖啡", "city", "上海", "district", "徐汇", "address", "衡山路 88 号", "averagePrice", 58, "rating", 4.7),
                "images", new Object[]{Map.of("imageUrl", imageUrl, "objectKey", objectKey, "width", 1200, "height", 900)},
                "tags", new String[]{"brunch", "咖啡", "上海探店"}
        );
        MvcResult result = mockMvc.perform(post("/api/notes")
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data").get("id").asLong();
    }

    private Long createComment(String token, Long noteId, Long parentId, String content) throws Exception {
        Map<String, Object> request = parentId == null
                ? Map.of("content", content)
                : Map.of("parentId", parentId, "content", content);
        MvcResult result = mockMvc.perform(post("/api/comments/notes/" + noteId)
                        .header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("data").get("id").asLong();
    }

    private String json(Object value) throws Exception {
        return objectMapper.writeValueAsString(value);
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record AuthSession(String token, Long userId) {
    }
}
