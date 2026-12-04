package com.p3r.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.common.BizException;
import com.p3r.dao.FavoriteDao;
import com.p3r.dao.MusicDao;
import com.p3r.dto.MusicSaveDTO;
import com.p3r.entity.Favorite;
import com.p3r.entity.Music;
import com.p3r.service.MusicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 歌曲业务实现
 */
@Service
public class MusicServiceImpl implements MusicService {

    @Autowired
    private MusicDao musicDao;

    @Autowired
    private FavoriteDao favoriteDao;

    @Override
    public Page<Music> pageList(int page, int size, String keyword) {
        Page<Music> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<Music> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            wrapper.and(w -> w.like(Music::getTitle, kw)
                    .or().like(Music::getArtist, kw));
        }
        wrapper.orderByAsc(Music::getSort).orderByAsc(Music::getId);

        musicDao.selectPage(pageParam, wrapper);
        return pageParam;
    }

    @Override
    public void add(MusicSaveDTO dto) {
        musicDao.insert(toEntity(dto));
    }

    @Override
    public void update(Long id, MusicSaveDTO dto) {
        if (musicDao.selectById(id) == null) {
            throw new BizException("歌曲不存在，可能已经被删掉了");
        }

        Music music = toEntity(dto);
        music.setId(id);
        musicDao.updateById(music);
    }

    @Override
    public void delete(Long id) {
        if (musicDao.selectById(id) == null) {
            throw new BizException("歌曲不存在，可能已经被删掉了");
        }

        favoriteDao.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getType, "SONG")
                .eq(Favorite::getTargetId, id));

        musicDao.deleteById(id);
    }

    private Music toEntity(MusicSaveDTO dto) {
        Music music = new Music();
        music.setTitle(dto.getTitle().trim());
        music.setArtist(trimToNull(dto.getArtist()));
        music.setFilePath(dto.getFilePath().trim());
        music.setDescription(trimToNull(dto.getDescription()));
        music.setSort(dto.getSort() == null ? 0 : dto.getSort());
        return music;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

}
