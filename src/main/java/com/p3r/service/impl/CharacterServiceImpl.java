package com.p3r.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.p3r.common.BizException;
import com.p3r.dao.CharacterInfoDao;
import com.p3r.dao.FavoriteDao;
import com.p3r.dto.CharacterSaveDTO;
import com.p3r.entity.CharacterInfo;
import com.p3r.entity.Favorite;
import com.p3r.service.CharacterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 角色图鉴业务实现
 */
@Service
public class CharacterServiceImpl implements CharacterService {

    @Autowired
    private CharacterInfoDao characterInfoDao;

    @Autowired
    private FavoriteDao favoriteDao;

    @Override
    public Page<CharacterInfo> pageList(int page, int size, String keyword) {
        Page<CharacterInfo> pageParam = new Page<>(page, size);

        LambdaQueryWrapper<CharacterInfo> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim();
            // 三段 or 要用 and(...) 包起来，否则会和外层的其他条件错误地并列
            wrapper.and(w -> w.like(CharacterInfo::getName, kw)
                    .or().like(CharacterInfo::getCodename, kw)
                    .or().like(CharacterInfo::getArcana, kw));
        }
        // 按 sort 升序；sort 相同的再按 id 升序，保证分页顺序稳定
        wrapper.orderByAsc(CharacterInfo::getSort).orderByAsc(CharacterInfo::getId);

        characterInfoDao.selectPage(pageParam, wrapper);
        return pageParam;
    }

    @Override
    public void add(CharacterSaveDTO dto) {
        characterInfoDao.insert(toEntity(dto));
    }

    @Override
    public void update(Long id, CharacterSaveDTO dto) {
        if (characterInfoDao.selectById(id) == null) {
            throw new BizException("角色不存在，可能已经被删掉了");
        }

        CharacterInfo character = toEntity(dto);
        character.setId(id);
        characterInfoDao.updateById(character);
    }

    @Override
    public void delete(Long id) {
        if (characterInfoDao.selectById(id) == null) {
            throw new BizException("角色不存在，可能已经被删掉了");
        }

        // 角色删了，指向它的收藏就没有意义了，一起清掉，
        // 否则"我的收藏"里会出现一张内容已删除的空卡片。
        favoriteDao.delete(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getType, "CHARACTER")
                .eq(Favorite::getTargetId, id));

        characterInfoDao.deleteById(id);
    }

    private CharacterInfo toEntity(CharacterSaveDTO dto) {
        CharacterInfo character = new CharacterInfo();
        character.setName(dto.getName().trim());
        character.setCodename(trimToNull(dto.getCodename()));
        character.setArcana(trimToNull(dto.getArcana()));
        character.setDescription(dto.getDescription().trim());
        character.setImageUrl(trimToNull(dto.getImageUrl()));
        character.setSort(dto.getSort() == null ? 0 : dto.getSort());
        return character;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

}
