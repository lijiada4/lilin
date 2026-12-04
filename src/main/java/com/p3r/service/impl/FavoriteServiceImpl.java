package com.p3r.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.common.BizException;
import com.p3r.dao.CharacterInfoDao;
import com.p3r.dao.FavoriteDao;
import com.p3r.dao.MusicDao;
import com.p3r.dto.FavoriteDTO;
import com.p3r.dto.FavoriteVO;
import com.p3r.entity.CharacterInfo;
import com.p3r.entity.Favorite;
import com.p3r.entity.Music;
import com.p3r.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 收藏业务实现
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    private static final String TYPE_SONG = "SONG";
    private static final String TYPE_CHARACTER = "CHARACTER";

    @Autowired
    private FavoriteDao favoriteDao;

    @Autowired
    private CharacterInfoDao characterInfoDao;

    @Autowired
    private MusicDao musicDao;

    @Override
    public Page<FavoriteVO> pageList(int page, int size, String type, String keyword, Long userId) {
        Page<Favorite> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);

        String normalizedType = null;
        if (type != null && !type.trim().isEmpty()) {
            normalizedType = normalizeType(type);
            wrapper.eq(Favorite::getType, normalizedType);
        }

        // 收藏表本身只存 type + targetId，没有标题可搜。
        // 先去角色表 / 歌曲表把匹配的ID捞出来，再用 IN 过滤收藏表。
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            List<Long> characterIds = matchingCharacterIds(kw);
            List<Long> songIds = matchingMusicIds(kw);
            applyKeywordFilter(wrapper, normalizedType, characterIds, songIds);
        }

        wrapper.orderByDesc(Favorite::getCreateTime).orderByDesc(Favorite::getId);

        favoriteDao.selectPage(pageParam, wrapper);

        // 先把这一页涉及的角色ID、歌曲ID分别收集起来，再各查一次，
        // 避免每条收藏都去查一次数据库（N+1 查询）。
        Set<Long> characterIds = new LinkedHashSet<>();
        Set<Long> songIds = new LinkedHashSet<>();
        for (Favorite f : pageParam.getRecords()) {
            if (TYPE_CHARACTER.equals(f.getType())) {
                characterIds.add(f.getTargetId());
            } else if (TYPE_SONG.equals(f.getType())) {
                songIds.add(f.getTargetId());
            }
        }

        Map<Long, CharacterInfo> characterMap = new HashMap<>();
        if (!characterIds.isEmpty()) {
            for (CharacterInfo c : characterInfoDao.selectBatchIds(characterIds)) {
                characterMap.put(c.getId(), c);
            }
        }
        Map<Long, Music> musicMap = new HashMap<>();
        if (!songIds.isEmpty()) {
            for (Music m : musicDao.selectBatchIds(songIds)) {
                musicMap.put(m.getId(), m);
            }
        }

        List<FavoriteVO> voList = new ArrayList<>(pageParam.getRecords().size());
        for (Favorite f : pageParam.getRecords()) {
            FavoriteVO vo = new FavoriteVO();
            vo.setId(f.getId());
            vo.setType(f.getType());
            vo.setTargetId(f.getTargetId());
            vo.setCreateTime(f.getCreateTime());

            if (TYPE_CHARACTER.equals(f.getType())) {
                CharacterInfo c = characterMap.get(f.getTargetId());
                if (c != null) {
                    vo.setTitle(c.getName());
                    vo.setSubtitle(c.getArcana() != null ? c.getArcana() : c.getCodename());
                    vo.setImageUrl(c.getImageUrl());
                }
            } else if (TYPE_SONG.equals(f.getType())) {
                Music m = musicMap.get(f.getTargetId());
                if (m != null) {
                    vo.setTitle(m.getTitle());
                    vo.setSubtitle(m.getArtist());
                }
            }
            voList.add(vo);
        }

        Page<FavoriteVO> result = new Page<>(pageParam.getCurrent(), pageParam.getSize(), pageParam.getTotal());
        result.setRecords(voList);
        return result;
    }

    @Override
    public void add(FavoriteDTO dto, Long userId) {
        String type = normalizeType(dto.getType());
        ensureTargetExists(type, dto.getTargetId());

        Long count = favoriteDao.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getType, type)
                .eq(Favorite::getTargetId, dto.getTargetId()));
        if (count != null && count > 0) {
            throw new BizException("已经收藏过了");
        }

        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setType(type);
        favorite.setTargetId(dto.getTargetId());
        favorite.setCreateTime(LocalDateTime.now());

        try {
            favoriteDao.insert(favorite);
        } catch (DuplicateKeyException e) {
            // 并发下被唯一索引拦住，翻译成同样的提示
            throw new BizException("已经收藏过了");
        }
    }

    @Override
    public void remove(FavoriteDTO dto, Long userId) {
        String type = normalizeType(dto.getType());
        favoriteDao.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getType, type)
                .eq(Favorite::getTargetId, dto.getTargetId()));
    }

    @Override
    public List<Long> targetIds(String type, Long userId) {
        String normalized = normalizeType(type);
        List<Favorite> list = favoriteDao.selectList(new LambdaQueryWrapper<Favorite>()
                .select(Favorite::getTargetId)
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getType, normalized));

        List<Long> ids = new ArrayList<>(list.size());
        for (Favorite f : list) {
            ids.add(f.getTargetId());
        }
        return ids;
    }

    /**
     * 找出名字 / 代号 / 阿尔卡那匹配关键字的角色ID
     */
    private List<Long> matchingCharacterIds(String keyword) {
        List<CharacterInfo> list = characterInfoDao.selectList(new LambdaQueryWrapper<CharacterInfo>()
                .select(CharacterInfo::getId)
                .and(w -> w.like(CharacterInfo::getName, keyword)
                        .or().like(CharacterInfo::getCodename, keyword)
                        .or().like(CharacterInfo::getArcana, keyword)));

        List<Long> ids = new ArrayList<>(list.size());
        for (CharacterInfo c : list) {
            ids.add(c.getId());
        }
        return ids;
    }

    /**
     * 找出歌名 / 歌手匹配关键字的歌曲ID
     */
    private List<Long> matchingMusicIds(String keyword) {
        List<Music> list = musicDao.selectList(new LambdaQueryWrapper<Music>()
                .select(Music::getId)
                .and(w -> w.like(Music::getTitle, keyword)
                        .or().like(Music::getArtist, keyword)));

        List<Long> ids = new ArrayList<>(list.size());
        for (Music m : list) {
            ids.add(m.getId());
        }
        return ids;
    }

    /**
     * 把“关键字命中的对象ID”拼进收藏表的查询条件。
     * <p>
     * 没匹配到任何对象时用 -1 作为哨兵值，保证 IN 不会变成非法的 "IN ()"。
     */
    private void applyKeywordFilter(LambdaQueryWrapper<Favorite> wrapper, String type,
                                    List<Long> characterIds, List<Long> songIds) {
        List<Long> charIds = characterIds.isEmpty() ? List.of(-1L) : characterIds;
        List<Long> musicIds = songIds.isEmpty() ? List.of(-1L) : songIds;

        if (TYPE_CHARACTER.equals(type)) {
            wrapper.in(Favorite::getTargetId, charIds);
        } else if (TYPE_SONG.equals(type)) {
            wrapper.in(Favorite::getTargetId, musicIds);
        } else {
            // 全部类型：角色命中 OR 歌曲命中
            wrapper.and(w -> w
                    .and(a -> a.eq(Favorite::getType, TYPE_CHARACTER).in(Favorite::getTargetId, charIds))
                    .or(b -> b.eq(Favorite::getType, TYPE_SONG).in(Favorite::getTargetId, musicIds)));
        }
    }

    private String normalizeType(String type) {
        String value = type == null ? "" : type.trim().toUpperCase();
        if (!TYPE_SONG.equals(value) && !TYPE_CHARACTER.equals(value)) {
            throw new BizException("收藏类型只能是 SONG 或 CHARACTER");
        }
        return value;
    }

    private void ensureTargetExists(String type, Long targetId) {
        if (TYPE_CHARACTER.equals(type)) {
            if (characterInfoDao.selectById(targetId) == null) {
                throw new BizException("角色不存在");
            }
        } else {
            if (musicDao.selectById(targetId) == null) {
                throw new BizException("歌曲不存在");
            }
        }
    }

}
