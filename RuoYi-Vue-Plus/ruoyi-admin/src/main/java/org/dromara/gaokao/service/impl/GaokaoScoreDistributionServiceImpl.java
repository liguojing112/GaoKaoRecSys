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
import org.dromara.gaokao.domain.GaokaoScoreDistribution;
import org.dromara.gaokao.domain.bo.GaokaoScoreDistributionBo;
import org.dromara.gaokao.domain.vo.GaokaoScoreDistributionVo;
import org.dromara.gaokao.mapper.GaokaoScoreDistributionMapper;
import org.dromara.gaokao.service.GaokaoScoreDistributionService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class GaokaoScoreDistributionServiceImpl implements GaokaoScoreDistributionService {

    private final GaokaoScoreDistributionMapper baseMapper;

    @Override
    public GaokaoScoreDistributionVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoScoreDistributionVo> queryPageList(GaokaoScoreDistributionBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoScoreDistribution> lqw = buildQueryWrapper(bo);
        Page<GaokaoScoreDistributionVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoScoreDistributionVo> queryList(GaokaoScoreDistributionBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoScoreDistribution> buildQueryWrapper(GaokaoScoreDistributionBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoScoreDistribution> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getYear() != null, GaokaoScoreDistribution::getYear, bo.getYear());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), GaokaoScoreDistribution::getCategory, bo.getCategory());
        lqw.eq(bo.getScore() != null, GaokaoScoreDistribution::getScore, bo.getScore());
        lqw.orderByDesc(GaokaoScoreDistribution::getYear)
           .orderByDesc(GaokaoScoreDistribution::getScore);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoScoreDistributionBo bo) {
        GaokaoScoreDistribution add = MapstructUtils.convert(bo, GaokaoScoreDistribution.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoScoreDistributionBo bo) {
        GaokaoScoreDistribution update = MapstructUtils.convert(bo, GaokaoScoreDistribution.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoScoreDistribution entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoScoreDistribution> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoScoreDistribution> list) {
        return baseMapper.insertBatch(list);
    }
}
