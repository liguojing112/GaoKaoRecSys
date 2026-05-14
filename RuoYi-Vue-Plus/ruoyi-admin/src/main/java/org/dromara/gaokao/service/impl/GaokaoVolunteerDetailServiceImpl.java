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
import org.dromara.gaokao.domain.GaokaoVolunteerDetail;
import org.dromara.gaokao.domain.bo.GaokaoVolunteerDetailBo;
import org.dromara.gaokao.domain.vo.GaokaoVolunteerDetailVo;
import org.dromara.gaokao.mapper.GaokaoVolunteerDetailMapper;
import org.dromara.gaokao.service.GaokaoVolunteerDetailService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class GaokaoVolunteerDetailServiceImpl implements GaokaoVolunteerDetailService {

    private final GaokaoVolunteerDetailMapper baseMapper;

    @Override
    public GaokaoVolunteerDetailVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoVolunteerDetailVo> queryPageList(GaokaoVolunteerDetailBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoVolunteerDetail> lqw = buildQueryWrapper(bo);
        Page<GaokaoVolunteerDetailVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoVolunteerDetailVo> queryList(GaokaoVolunteerDetailBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoVolunteerDetail> buildQueryWrapper(GaokaoVolunteerDetailBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoVolunteerDetail> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getPlanId() != null, GaokaoVolunteerDetail::getPlanId, bo.getPlanId());
        lqw.orderByAsc(GaokaoVolunteerDetail::getVolunteerOrder);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoVolunteerDetailBo bo) {
        GaokaoVolunteerDetail add = MapstructUtils.convert(bo, GaokaoVolunteerDetail.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoVolunteerDetailBo bo) {
        GaokaoVolunteerDetail update = MapstructUtils.convert(bo, GaokaoVolunteerDetail.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoVolunteerDetail entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoVolunteerDetail> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoVolunteerDetail> list) {
        return baseMapper.insertBatch(list);
    }
}
