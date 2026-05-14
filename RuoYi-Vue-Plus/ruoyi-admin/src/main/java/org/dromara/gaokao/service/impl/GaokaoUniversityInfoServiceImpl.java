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
import org.dromara.gaokao.domain.GaokaoUniversityInfo;
import org.dromara.gaokao.domain.bo.GaokaoUniversityInfoBo;
import org.dromara.gaokao.domain.vo.GaokaoUniversityInfoVo;
import org.dromara.gaokao.mapper.GaokaoUniversityInfoMapper;
import org.dromara.gaokao.service.GaokaoUniversityInfoService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 高校信息Service业务层处理
 *
 * @author Lion Li
 * @date 2026-04-04
 */
@RequiredArgsConstructor
@Service
public class GaokaoUniversityInfoServiceImpl implements GaokaoUniversityInfoService {

    private final GaokaoUniversityInfoMapper baseMapper;

    @Override
    public GaokaoUniversityInfoVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoUniversityInfoVo> queryPageList(GaokaoUniversityInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoUniversityInfo> lqw = buildQueryWrapper(bo);
        Page<GaokaoUniversityInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoUniversityInfoVo> queryList(GaokaoUniversityInfoBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoUniversityInfo> buildQueryWrapper(GaokaoUniversityInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoUniversityInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getUniversityCode()), GaokaoUniversityInfo::getUniversityCode, bo.getUniversityCode());
        lqw.like(StringUtils.isNotBlank(bo.getUniversityName()), GaokaoUniversityInfo::getUniversityName, bo.getUniversityName());
        lqw.eq(StringUtils.isNotBlank(bo.getProvince()), GaokaoUniversityInfo::getProvince, bo.getProvince());
        lqw.eq(StringUtils.isNotBlank(bo.getLevel()), GaokaoUniversityInfo::getLevel, bo.getLevel());
        lqw.eq(StringUtils.isNotBlank(bo.getType()), GaokaoUniversityInfo::getType, bo.getType());
        lqw.orderByAsc(GaokaoUniversityInfo::getUniversityCode);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoUniversityInfoBo bo) {
        GaokaoUniversityInfo add = MapstructUtils.convert(bo, GaokaoUniversityInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoUniversityInfoBo bo) {
        GaokaoUniversityInfo update = MapstructUtils.convert(bo, GaokaoUniversityInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoUniversityInfo entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoUniversityInfo> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoUniversityInfo> list) {
        return baseMapper.insertBatch(list);
    }
}
