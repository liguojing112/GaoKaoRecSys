package org.dromara.gaokao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.exception.ServiceException;
import org.dromara.common.core.utils.MapstructUtils;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoMajorGroup;
import org.dromara.gaokao.domain.bo.GaokaoMajorGroupBo;
import org.dromara.gaokao.domain.vo.GaokaoMajorGroupVo;
import org.dromara.gaokao.mapper.GaokaoMajorGroupMapper;
import org.dromara.gaokao.service.GaokaoMajorGroupService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class GaokaoMajorGroupServiceImpl implements GaokaoMajorGroupService {

    private final GaokaoMajorGroupMapper baseMapper;

    @Override
    public GaokaoMajorGroupVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoMajorGroupVo> queryPageList(GaokaoMajorGroupBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoMajorGroup> lqw = buildQueryWrapper(bo);
        Page<GaokaoMajorGroupVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoMajorGroupVo> queryList(GaokaoMajorGroupBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    @Override
    public List<GaokaoMajorGroupVo> queryByMajorGroup(Integer year, String category, String universityCode, String majorGroupCode) {
        if (year == null || StringUtils.isBlank(universityCode) || StringUtils.isBlank(majorGroupCode)) {
            return List.of();
        }
        LambdaQueryWrapper<GaokaoMajorGroup> lqw = Wrappers.lambdaQuery();
        lqw.eq(GaokaoMajorGroup::getYear, year);
        if (StringUtils.isNotBlank(category)) {
            lqw.eq(GaokaoMajorGroup::getCategory, category);
        }
        lqw.eq(GaokaoMajorGroup::getUniversityCode, universityCode);
        lqw.eq(GaokaoMajorGroup::getMajorGroupCode, majorGroupCode);
        return baseMapper.selectVoList(lqw);
    }

    @Override
    public Map<String, List<GaokaoMajorGroupVo>> queryByMajorGroups(Set<String> keys) {
        if (keys == null || keys.isEmpty()) {
            return Map.of();
        }
        LambdaQueryWrapper<GaokaoMajorGroup> wrapper = Wrappers.lambdaQuery();
        wrapper.and(w -> {
            boolean first = true;
            for (String key : keys) {
                String[] parts = key.split("\\|", 4);
                if (parts.length < 4) continue;
                if (!first) {
                    w.or();
                }
                w.nested(n -> n
                    .eq(GaokaoMajorGroup::getYear, Integer.parseInt(parts[0]))
                    .eq(parts[1] != null && !"null".equals(parts[1]), GaokaoMajorGroup::getCategory, parts[1])
                    .eq(GaokaoMajorGroup::getUniversityCode, parts[2])
                    .eq(GaokaoMajorGroup::getMajorGroupCode, parts[3]));
                first = false;
            }
        });
        List<GaokaoMajorGroupVo> all = baseMapper.selectVoList(wrapper);
        return all.stream().collect(Collectors.groupingBy(
            g -> g.getYear() + "|" + g.getCategory() + "|" + g.getUniversityCode() + "|" + g.getMajorGroupCode()));
    }

    private LambdaQueryWrapper<GaokaoMajorGroup> buildQueryWrapper(GaokaoMajorGroupBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoMajorGroup> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getYear() != null, GaokaoMajorGroup::getYear, bo.getYear());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), GaokaoMajorGroup::getCategory, bo.getCategory());
        lqw.eq(StringUtils.isNotBlank(bo.getBatch()), GaokaoMajorGroup::getBatch, bo.getBatch());
        lqw.eq(StringUtils.isNotBlank(bo.getUniversityCode()), GaokaoMajorGroup::getUniversityCode, bo.getUniversityCode());
        lqw.like(StringUtils.isNotBlank(bo.getUniversityName()), GaokaoMajorGroup::getUniversityName, bo.getUniversityName());
        lqw.eq(StringUtils.isNotBlank(bo.getMajorGroupCode()), GaokaoMajorGroup::getMajorGroupCode, bo.getMajorGroupCode());
        lqw.like(StringUtils.isNotBlank(bo.getMajorName()), GaokaoMajorGroup::getMajorName, bo.getMajorName());
        lqw.orderByAsc(GaokaoMajorGroup::getYear);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoMajorGroupBo bo) {
        GaokaoMajorGroup add = MapstructUtils.convert(bo, GaokaoMajorGroup.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoMajorGroupBo bo) {
        GaokaoMajorGroup update = MapstructUtils.convert(bo, GaokaoMajorGroup.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoMajorGroup entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoMajorGroup> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoMajorGroup> list) {
        return baseMapper.insertBatch(list);
    }
}
