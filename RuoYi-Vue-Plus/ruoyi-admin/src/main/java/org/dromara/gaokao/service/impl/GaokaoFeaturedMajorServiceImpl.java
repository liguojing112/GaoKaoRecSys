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
import org.dromara.gaokao.domain.GaokaoFeaturedMajor;
import org.dromara.gaokao.domain.bo.GaokaoFeaturedMajorBo;
import org.dromara.gaokao.domain.vo.GaokaoFeaturedMajorVo;
import org.dromara.gaokao.mapper.GaokaoFeaturedMajorMapper;
import org.dromara.gaokao.service.GaokaoFeaturedMajorService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class GaokaoFeaturedMajorServiceImpl implements GaokaoFeaturedMajorService {

    private final GaokaoFeaturedMajorMapper baseMapper;

    @Override
    public GaokaoFeaturedMajorVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoFeaturedMajorVo> queryPageList(GaokaoFeaturedMajorBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoFeaturedMajor> lqw = buildQueryWrapper(bo);
        Page<GaokaoFeaturedMajorVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoFeaturedMajorVo> queryList(GaokaoFeaturedMajorBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoFeaturedMajor> buildQueryWrapper(GaokaoFeaturedMajorBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoFeaturedMajor> lqw = Wrappers.lambdaQuery();
        lqw.like(StringUtils.isNotBlank(bo.getUniversityName()), GaokaoFeaturedMajor::getUniversityName, bo.getUniversityName());
        lqw.like(StringUtils.isNotBlank(bo.getMajorName()), GaokaoFeaturedMajor::getMajorName, bo.getMajorName());
        lqw.orderByAsc(GaokaoFeaturedMajor::getUniversityName);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoFeaturedMajorBo bo) {
        GaokaoFeaturedMajor add = MapstructUtils.convert(bo, GaokaoFeaturedMajor.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoFeaturedMajorBo bo) {
        GaokaoFeaturedMajor update = MapstructUtils.convert(bo, GaokaoFeaturedMajor.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoFeaturedMajor entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoFeaturedMajor> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoFeaturedMajor> list) {
        return baseMapper.insertBatch(list);
    }
}
