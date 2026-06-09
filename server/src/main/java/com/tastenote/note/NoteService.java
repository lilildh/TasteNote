package com.tastenote.note;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tastenote.common.BusinessException;
import com.tastenote.common.PageResponse;
import com.tastenote.feed.HeatScoreService;
import com.tastenote.follow.FollowEntity;
import com.tastenote.follow.FollowMapper;
import com.tastenote.interaction.FavoriteEntity;
import com.tastenote.interaction.FavoriteMapper;
import com.tastenote.interaction.LikeEntity;
import com.tastenote.interaction.LikeMapper;
import com.tastenote.security.AuthenticatedUser;
import com.tastenote.user.UserMapper;
import com.tastenote.user.UserSummary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class NoteService {
    private final NoteMapper noteMapper;
    private final NoteImageMapper imageMapper;
    private final ShopMapper shopMapper;
    private final TagMapper tagMapper;
    private final NoteTagMapper noteTagMapper;
    private final UserMapper userMapper;
    private final LikeMapper likeMapper;
    private final FavoriteMapper favoriteMapper;
    private final FollowMapper followMapper;
    private final HeatScoreService heatScoreService;

    public NoteService(NoteMapper noteMapper,
                       NoteImageMapper imageMapper,
                       ShopMapper shopMapper,
                       TagMapper tagMapper,
                       NoteTagMapper noteTagMapper,
                       UserMapper userMapper,
                       LikeMapper likeMapper,
                       FavoriteMapper favoriteMapper,
                       FollowMapper followMapper,
                       HeatScoreService heatScoreService) {
        this.noteMapper = noteMapper;
        this.imageMapper = imageMapper;
        this.shopMapper = shopMapper;
        this.tagMapper = tagMapper;
        this.noteTagMapper = noteTagMapper;
        this.userMapper = userMapper;
        this.likeMapper = likeMapper;
        this.favoriteMapper = favoriteMapper;
        this.followMapper = followMapper;
        this.heatScoreService = heatScoreService;
    }

    @Transactional
    public NoteDetailResponse create(AuthenticatedUser user, CreateNoteRequest request) {
        Long shopId = upsertShop(request.shop(), request.city(), request.district());
        NoteEntity note = new NoteEntity();
        note.setAuthorId(user.id());
        note.setTitle(request.title());
        note.setContent(request.content());
        note.setCity(request.city());
        note.setDistrict(request.district());
        note.setShopId(shopId);
        note.setCoverUrl(request.images().get(0).imageUrl());
        note.setStatus("PUBLISHED");
        note.setLikeCount(0);
        note.setFavoriteCount(0);
        note.setCommentCount(0);
        note.setHeatScore(0.0);
        noteMapper.insert(note);

        for (int i = 0; i < request.images().size(); i++) {
            ImageRequest imageRequest = request.images().get(i);
            NoteImageEntity image = new NoteImageEntity();
            image.setNoteId(note.getId());
            image.setImageUrl(imageRequest.imageUrl());
            image.setObjectKey(imageRequest.objectKey());
            image.setSortOrder(i);
            image.setWidth(imageRequest.width());
            image.setHeight(imageRequest.height());
            imageMapper.insert(image);
        }
        bindTags(note.getId(), request.tags());
        return detail(note.getId(), user);
    }

    public PageResponse<NoteSummaryResponse> search(String keyword,
                                                    String tag,
                                                    String city,
                                                    String district,
                                                    Long shopId,
                                                    Long authorId,
                                                    Long likedById,
                                                    Long favoritedById,
                                                    String sort,
                                                    int page,
                                                    int size) {
        List<Long> tagNoteIds = noteIdsForTag(tag);
        if (StringUtils.hasText(tag) && tagNoteIds.isEmpty()) {
            return new PageResponse<>(List.of(), 0, page, size);
        }
        List<Long> likedNoteIds = noteIdsLikedBy(likedById);
        if (likedById != null && likedNoteIds.isEmpty()) {
            return new PageResponse<>(List.of(), 0, page, size);
        }
        List<Long> favoritedNoteIds = noteIdsFavoritedBy(favoritedById);
        if (favoritedById != null && favoritedNoteIds.isEmpty()) {
            return new PageResponse<>(List.of(), 0, page, size);
        }
        LambdaQueryWrapper<NoteEntity> countWrapper = buildSearchWrapper(keyword, city, district, shopId, authorId,
                tagNoteIds, likedNoteIds, favoritedNoteIds);
        long total = noteMapper.selectCount(countWrapper);
        LambdaQueryWrapper<NoteEntity> pageWrapper = buildSearchWrapper(keyword, city, district, shopId, authorId,
                tagNoteIds, likedNoteIds, favoritedNoteIds);
        if ("hot".equalsIgnoreCase(sort)) {
            pageWrapper.orderByDesc(NoteEntity::getHeatScore);
        } else {
            pageWrapper.orderByDesc(NoteEntity::getCreatedAt);
        }
        pageWrapper.last("LIMIT " + Math.max(0, page - 1) * size + ", " + size);
        List<NoteEntity> notes = noteMapper.selectList(pageWrapper);
        return new PageResponse<>(toSummaries(notes), total, page, size);
    }

    public NoteDetailResponse detail(Long noteId, AuthenticatedUser viewer) {
        NoteEntity note = requireNote(noteId);
        UserSummary author = UserSummary.from(userMapper.selectById(note.getAuthorId()));
        ShopResponse shop = ShopResponse.from(note.getShopId() == null ? null : shopMapper.selectById(note.getShopId()));
        List<ImageResponse> images = imageMapper.selectList(new LambdaQueryWrapper<NoteImageEntity>()
                        .eq(NoteImageEntity::getNoteId, noteId)
                        .orderByAsc(NoteImageEntity::getSortOrder))
                .stream().map(ImageResponse::from).toList();
        List<String> tags = tagsForNote(noteId);
        boolean liked = viewer != null && likeMapper.selectCount(new LambdaQueryWrapper<LikeEntity>()
                .eq(LikeEntity::getUserId, viewer.id()).eq(LikeEntity::getNoteId, noteId).eq(LikeEntity::getActive, true)) > 0;
        boolean favorited = viewer != null && favoriteMapper.selectCount(new LambdaQueryWrapper<FavoriteEntity>()
                .eq(FavoriteEntity::getUserId, viewer.id()).eq(FavoriteEntity::getNoteId, noteId).eq(FavoriteEntity::getActive, true)) > 0;
        boolean followed = viewer != null && followMapper.selectCount(new LambdaQueryWrapper<FollowEntity>()
                .eq(FollowEntity::getFollowerId, viewer.id()).eq(FollowEntity::getFolloweeId, note.getAuthorId()).eq(FollowEntity::getActive, true)) > 0;
        return new NoteDetailResponse(note.getId(), note.getTitle(), note.getContent(), note.getCoverUrl(), note.getCity(),
                note.getDistrict(), author, shop, images, tags, note.getLikeCount(), note.getFavoriteCount(),
                note.getCommentCount(), liked, favorited, followed, note.getHeatScore(), note.getCreatedAt());
    }

    public NoteEntity requireNote(Long noteId) {
        NoteEntity note = noteMapper.selectById(noteId);
        if (note == null || !"PUBLISHED".equals(note.getStatus())) {
            throw BusinessException.notFound("笔记不存在");
        }
        return note;
    }

    public List<NoteSummaryResponse> toSummaries(List<NoteEntity> notes) {
        if (notes.isEmpty()) {
            return List.of();
        }
        Map<Long, UserSummary> authors = notes.stream()
                .map(NoteEntity::getAuthorId)
                .distinct()
                .collect(Collectors.toMap(Function.identity(), id -> UserSummary.from(userMapper.selectById(id))));
        return notes.stream().map(note -> new NoteSummaryResponse(note.getId(), note.getTitle(), note.getContent(),
                note.getCoverUrl(), note.getCity(), note.getDistrict(), authors.get(note.getAuthorId()),
                ShopResponse.from(note.getShopId() == null ? null : shopMapper.selectById(note.getShopId())),
                tagsForNote(note.getId()), note.getLikeCount(), note.getFavoriteCount(), note.getCommentCount(),
                note.getHeatScore(), note.getCreatedAt())).toList();
    }

    public void refreshHeatScore(Long noteId) {
        NoteEntity note = requireNote(noteId);
        note.setHeatScore(heatScoreService.calculate(note));
        noteMapper.updateById(note);
    }

    private Long upsertShop(ShopRequest request, String fallbackCity, String fallbackDistrict) {
        if (request == null) {
            return null;
        }
        ShopEntity existing = shopMapper.selectOne(new LambdaQueryWrapper<ShopEntity>()
                .eq(ShopEntity::getName, request.name())
                .eq(ShopEntity::getCity, request.city()));
        if (existing != null) {
            return existing.getId();
        }
        ShopEntity shop = new ShopEntity();
        shop.setName(request.name());
        shop.setCity(StringUtils.hasText(request.city()) ? request.city() : fallbackCity);
        shop.setDistrict(StringUtils.hasText(request.district()) ? request.district() : fallbackDistrict);
        shop.setAddress(request.address());
        shop.setAveragePrice(request.averagePrice());
        shop.setRating(request.rating());
        shopMapper.insert(shop);
        return shop.getId();
    }

    private void bindTags(Long noteId, List<String> rawTags) {
        normalizeTags(rawTags).forEach(name -> {
            TagEntity tag = tagMapper.selectOne(new LambdaQueryWrapper<TagEntity>().eq(TagEntity::getName, name));
            if (tag == null) {
                tag = new TagEntity();
                tag.setName(name);
                tag.setUsageCount(0);
                tagMapper.insert(tag);
            }
            tag.setUsageCount(tag.getUsageCount() + 1);
            tagMapper.updateById(tag);
            NoteTagEntity noteTag = new NoteTagEntity();
            noteTag.setNoteId(noteId);
            noteTag.setTagId(tag.getId());
            noteTagMapper.insert(noteTag);
        });
    }

    private List<String> normalizeTags(List<String> tags) {
        if (tags == null) {
            return List.of();
        }
        return tags.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toCollection(LinkedHashSet::new))
                .stream()
                .limit(10)
                .toList();
    }

    private LambdaQueryWrapper<NoteEntity> buildSearchWrapper(String keyword,
                                                              String city,
                                                              String district,
                                                              Long shopId,
                                                              Long authorId,
                                                              List<Long> tagNoteIds,
                                                              List<Long> likedNoteIds,
                                                              List<Long> favoritedNoteIds) {
        LambdaQueryWrapper<NoteEntity> wrapper = new LambdaQueryWrapper<NoteEntity>().eq(NoteEntity::getStatus, "PUBLISHED");
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(NoteEntity::getTitle, keyword).or().like(NoteEntity::getContent, keyword));
        }
        if (StringUtils.hasText(city)) {
            wrapper.eq(NoteEntity::getCity, city);
        }
        if (StringUtils.hasText(district)) {
            wrapper.eq(NoteEntity::getDistrict, district);
        }
        if (shopId != null) {
            wrapper.eq(NoteEntity::getShopId, shopId);
        }
        if (authorId != null) {
            wrapper.eq(NoteEntity::getAuthorId, authorId);
        }
        if (!tagNoteIds.isEmpty()) {
            wrapper.in(NoteEntity::getId, tagNoteIds);
        }
        if (!likedNoteIds.isEmpty()) {
            wrapper.in(NoteEntity::getId, likedNoteIds);
        }
        if (!favoritedNoteIds.isEmpty()) {
            wrapper.in(NoteEntity::getId, favoritedNoteIds);
        }
        return wrapper;
    }

    private List<Long> noteIdsForTag(String tag) {
        if (!StringUtils.hasText(tag)) {
            return List.of();
        }
        TagEntity tagEntity = tagMapper.selectOne(new LambdaQueryWrapper<TagEntity>().eq(TagEntity::getName, tag.trim()));
        if (tagEntity == null) {
            return List.of();
        }
        return noteTagMapper.selectList(new LambdaQueryWrapper<NoteTagEntity>().eq(NoteTagEntity::getTagId, tagEntity.getId()))
                .stream().map(NoteTagEntity::getNoteId).toList();
    }

    private List<Long> noteIdsLikedBy(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return likeMapper.selectList(new LambdaQueryWrapper<LikeEntity>()
                        .eq(LikeEntity::getUserId, userId)
                        .eq(LikeEntity::getActive, true))
                .stream()
                .map(LikeEntity::getNoteId)
                .toList();
    }

    private List<Long> noteIdsFavoritedBy(Long userId) {
        if (userId == null) {
            return List.of();
        }
        return favoriteMapper.selectList(new LambdaQueryWrapper<FavoriteEntity>()
                        .eq(FavoriteEntity::getUserId, userId)
                        .eq(FavoriteEntity::getActive, true))
                .stream()
                .map(FavoriteEntity::getNoteId)
                .toList();
    }

    private List<String> tagsForNote(Long noteId) {
        List<NoteTagEntity> relations = noteTagMapper.selectList(new LambdaQueryWrapper<NoteTagEntity>().eq(NoteTagEntity::getNoteId, noteId));
        if (relations.isEmpty()) {
            return List.of();
        }
        return relations.stream()
                .map(relation -> tagMapper.selectById(relation.getTagId()))
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(TagEntity::getName))
                .map(TagEntity::getName)
                .toList();
    }
}
