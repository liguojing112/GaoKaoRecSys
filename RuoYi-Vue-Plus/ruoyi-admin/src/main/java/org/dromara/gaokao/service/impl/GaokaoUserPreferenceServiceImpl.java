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
import org.dromara.gaokao.domain.GaokaoUserPreference;
import org.dromara.gaokao.domain.bo.GaokaoUserPreferenceBo;
import org.dromara.gaokao.domain.vo.GaokaoUserPreferenceVo;
import org.dromara.gaokao.mapper.GaokaoUserPreferenceMapper;
import org.dromara.gaokao.service.GaokaoUserPreferenceService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class GaokaoUserPreferenceServiceImpl implements GaokaoUserPreferenceService {

    private final GaokaoUserPreferenceMapper baseMapper;

    @Override
    public GaokaoUserPreferenceVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoUserPreferenceVo> queryPageList(GaokaoUserPreferenceBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoUserPreference> lqw = buildQueryWrapper(bo);
        Page<GaokaoUserPreferenceVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoUserPreferenceVo> queryList(GaokaoUserPreferenceBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoUserPreference> buildQueryWrapper(GaokaoUserPreferenceBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoUserPreference> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, GaokaoUserPreference::getUserId, bo.getUserId());
        lqw.orderByDesc(GaokaoUserPreference::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoUserPreferenceBo bo) {
        GaokaoUserPreference add = MapstructUtils.convert(bo, GaokaoUserPreference.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoUserPreferenceBo bo) {
        GaokaoUserPreference update = MapstructUtils.convert(bo, GaokaoUserPreference.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoUserPreference entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoUserPreference> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoUserPreference> list) {
        return baseMapper.insertBatch(list);
    }
}
