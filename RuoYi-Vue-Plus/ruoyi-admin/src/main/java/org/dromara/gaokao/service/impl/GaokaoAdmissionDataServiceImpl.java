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
import org.dromara.gaokao.domain.GaokaoAdmissionData;
import org.dromara.gaokao.domain.bo.GaokaoAdmissionDataBo;
import org.dromara.gaokao.domain.vo.GaokaoAdmissionDataVo;
import org.dromara.gaokao.domain.vo.GaokaoMajorGroupVo;
import org.dromara.gaokao.mapper.GaokaoAdmissionDataMapper;
import org.dromara.gaokao.service.GaokaoAdmissionDataService;
import org.dromara.gaokao.service.GaokaoMajorGroupService;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.*;

@RequiredArgsConstructor
@Service
public class GaokaoAdmissionDataServiceImpl implements GaokaoAdmissionDataService {

    private final GaokaoAdmissionDataMapper baseMapper;
    private final GaokaoMajorGroupService majorGroupService;

    @Override
    public GaokaoAdmissionDataVo queryById(Long id) {
        GaokaoAdmissionDataVo vo = baseMapper.selectVoById(id);
        if (vo != null) {
            fillMajorList(vo);
        }
        return vo;
    }

    @Override
    public TableDataInfo<GaokaoAdmissionDataVo> queryPageList(GaokaoAdmissionDataBo bo, PageQuery pageQuery) {
        LambdaQueryWrapper<GaokaoAdmissionData> lqw = buildQueryWrapper(bo);
        Page<GaokaoAdmissionDataVo> result = baseMapper.selectVoPage(pageQuery.build(), lqw);
        batchFillMajorLists(result.getRecords());
        return TableDataInfo.build(result);
    }

    @Override
    public List<GaokaoAdmissionDataVo> queryList(GaokaoAdmissionDataBo bo) {
        List<GaokaoAdmissionDataVo> list = baseMapper.selectVoList(buildQueryWrapper(bo));
        batchFillMajorLists(list);
        return list;
    }

    private void fillMajorList(GaokaoAdmissionDataVo vo) {
        List<GaokaoMajorGroupVo> majorList = majorGroupService.queryByMajorGroup(
                vo.getYear(),
                vo.getCategory(),
                vo.getUniversityCode(),
                vo.getMajorGroupCode()
        );
        vo.setMajorList(majorList);
    }

    private void batchFillMajorLists(List<GaokaoAdmissionDataVo> vos) {
        if (vos == null || vos.isEmpty()) {
            return;
        }
        Set<String> keys = new LinkedHashSet<>();
        for (GaokaoAdmissionDataVo vo : vos) {
            if (vo.getYear() != null && StringUtils.isNotBlank(vo.getUniversityCode())
                    && StringUtils.isNotBlank(vo.getMajorGroupCode())) {
                keys.add(vo.getYear() + "|" + vo.getCategory() + "|" + vo.getUniversityCode() + "|" + vo.getMajorGroupCode());
            }
        }
        if (keys.isEmpty()) {
            return;
        }
        Map<String, List<GaokaoMajorGroupVo>> groupMap = majorGroupService.queryByMajorGroups(keys);
        for (GaokaoAdmissionDataVo vo : vos) {
            String key = vo.getYear() + "|" + vo.getCategory() + "|" + vo.getUniversityCode() + "|" + vo.getMajorGroupCode();
            vo.setMajorList(groupMap.getOrDefault(key, List.of()));
        }
    }

    private LambdaQueryWrapper<GaokaoAdmissionData> buildQueryWrapper(GaokaoAdmissionDataBo bo) {
        Map<String, Object> params = bo.getParams();
        LambdaQueryWrapper<GaokaoAdmissionData> lqw = Wrappers.lambdaQuery();
        lqw.eq(bo.getYear() != null, GaokaoAdmissionData::getYear, bo.getYear());
        lqw.eq(StringUtils.isNotBlank(bo.getBatch()), GaokaoAdmissionData::getBatch, bo.getBatch());
        lqw.eq(StringUtils.isNotBlank(bo.getCategory()), GaokaoAdmissionData::getCategory, bo.getCategory());
        lqw.eq(StringUtils.isNotBlank(bo.getUniversityCode()), GaokaoAdmissionData::getUniversityCode, bo.getUniversityCode());
        lqw.like(StringUtils.isNotBlank(bo.getUniversityName()), GaokaoAdmissionData::getUniversityName, bo.getUniversityName());
        lqw.between(params.get("beginCreateTime") != null && params.get("endCreateTime") != null,
            GaokaoAdmissionData::getCreateTime, params.get("beginCreateTime"), params.get("endCreateTime"));
        lqw.orderByDesc(GaokaoAdmissionData::getYear);
        return lqw;
    }

    @Override
    public Boolean insertByBo(GaokaoAdmissionDataBo bo) {
        GaokaoAdmissionData add = MapstructUtils.convert(bo, GaokaoAdmissionData.class);
        validEntityBeforeSave(add);
        boolean flag = baseMapper.insert(add) > 0;
        if (flag) {
            bo.setId(add.getId());
        }
        return flag;
    }

    @Override
    public Boolean updateByBo(GaokaoAdmissionDataBo bo) {
        GaokaoAdmissionData update = MapstructUtils.convert(bo, GaokaoAdmissionData.class);
        validEntityBeforeSave(update);
        return baseMapper.updateById(update) > 0;
    }

    private void validEntityBeforeSave(GaokaoAdmissionData entity) {
    }

    @Override
    public Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid) {
        if (isValid) {
            List<GaokaoAdmissionData> list = baseMapper.selectByIds(ids);
            if (list.size() != ids.size()) {
                throw new ServiceException("您没有删除权限!");
            }
        }
        return baseMapper.deleteByIds(ids) > 0;
    }

    @Override
    public Boolean saveBatch(List<GaokaoAdmissionData> list) {
        return baseMapper.insertBatch(list);
    }
}
