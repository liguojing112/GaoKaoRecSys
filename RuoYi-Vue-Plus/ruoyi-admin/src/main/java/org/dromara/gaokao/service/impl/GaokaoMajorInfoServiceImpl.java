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
import org.dromara.gaokao.domain.GaokaoMajorInfo;
import org.dromara.gaokao.domain.bo.GaokaoMajorInfoBo;
import org.dromara.gaokao.domain.vo.GaokaoMajorInfoVo;
import org.dromara.gaokao.mapper.GaokaoMajorInfoMapper;
import org.dromara.gaokao.service.GaokaoMajorInfoService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class GaokaoMajorInfoServiceImpl implements GaokaoMajorInfoService {

    private final GaokaoMajorInfoMapper baseMapper;

    @Override
    public GaokaoMajorInfoVo queryById(Long id) {
        return baseMapper.selectVoById(id);
    }

    @Override
    public TableDataInfo<GaokaoMajorInfoVo> queryPageList(GaokaoMajorInfoBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoMajorInfo> lqw = buildQueryWrapper(bo);
        Page<GaokaoMajorInfoVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoMajorInfoVo> queryList(GaokaoMajorInfoBo bo) {
        return baseMapper.selectVoList(buildQueryWrapper(bo));
    }

    private LambdaQueryWrapper<GaokaoMajorInfo> buildQueryWrapper(GaokaoMajorInfoBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoMajorInfo> lqw = Wrappers.lambdaQuery();
        lqw.eq(StringUtils.isNotBlank(bo.getMajorCode()), GaokaoMajorInfo::getMajorCode, bo.getMajorCode());
        lqw.like(StringUtils.isNotBlank(bo.getMajorName()), GaokaoMajorInfo::getMajorName, bo.getMajorName());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), GaokaoMajorInfo::getCategory, bo.getCategory());
        lqw.orderByAsc(GaokaoMajorInfo::getMajorCode);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoMajorInfoBo bo) {
        GaokaoMajorInfo add = MapstructUtils.convert(bo, GaokaoMajorInfo.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoMajorInfoBo bo) {
        GaokaoMajorInfo update = MapstructUtils.convert(bo, GaokaoMajorInfo.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoMajorInfo entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoMajorInfo> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoMajorInfo> list) {
        return baseMapper.insertBatch(list);
    }
}
