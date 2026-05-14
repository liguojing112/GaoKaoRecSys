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
import org.dromara.gaokao.domain.GaokaoVolunteerPlan;
import org.dromara.gaokao.domain.bo.GaokaoVolunteerPlanBo;
import org.dromara.gaokao.domain.vo.GaokaoVolunteerPlanVo;
import org.dromara.gaokao.mapper.GaokaoVolunteerPlanMapper;
import org.dromara.gaokao.service.GaokaoVolunteerPlanService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class GaokaoVolunteerPlanServiceImpl implements GaokaoVolunteerPlanService {

    private final GaokaoVolunteerPlanMapper baseMapper;

    @Override
    public GaokaoVolunteerPlanVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoVolunteerPlanVo> queryPageList(GaokaoVolunteerPlanBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoVolunteerPlan> lqw = buildQueryWrapper(bo);
        Page<GaokaoVolunteerPlanVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoVolunteerPlanVo> queryList(GaokaoVolunteerPlanBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoVolunteerPlan> buildQueryWrapper(GaokaoVolunteerPlanBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoVolunteerPlan> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getUserId() != null, GaokaoVolunteerPlan::getUserId, bo.getUserId());
        lqw.like(StringUtils.isNotBlank(bo.getPlanName()), GaokaoVolunteerPlan::getPlanName, bo.getPlanName());
        lqw.orderByDesc(GaokaoVolunteerPlan::getCreateTime);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoVolunteerPlanBo bo) {
        GaokaoVolunteerPlan add = MapstructUtils.convert(bo, GaokaoVolunteerPlan.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoVolunteerPlanBo bo) {
        GaokaoVolunteerPlan update = MapstructUtils.convert(bo, GaokaoVolunteerPlan.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoVolunteerPlan entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoVolunteerPlan> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoVolunteerPlan> list) {
        return baseMapper.insertBatch(list);
    }
}
