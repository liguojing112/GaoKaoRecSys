package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoAdmissionData;
import org.dromara.gaokao.domain.bo.GaokaoAdmissionDataBo;
import org.dromara.gaokao.domain.vo.GaokaoAdmissionDataVo;

import java.util.Collection;
import java.util.List;

/**
 * 投档数据Service接口
 *
 * @author Lion Li
 * @date 2026-04-04
 */
public interface GaokaoAdmissionDataService {

    /**
     * 查询单个
     *
     * @param id
     * @return
     */
    GaokaoAdmissionDataVo queryById(Long id);

    /**
     * 查询列表
     */
    TableDataInfo<GaokaoAdmissionDataVo> queryPageList(GaokaoAdmissionDataBo bo, PageQuery pageQuery);

    /**
     * 查询列表
     */
    List<GaokaoAdmissionDataVo> queryList(GaokaoAdmissionDataBo bo);

    /**
     * 根据新增业务对象插入投档数据
     *
     * @param bo 投档数据新增业务对象
     * @return
     */
    Boolean insertByBo(GaokaoAdmissionDataBo bo);

    /**
     * 根据编辑业务对象修改投档数据
     *
     * @param bo 投档数据编辑业务对象
     * @return
     */
    Boolean updateByBo(GaokaoAdmissionDataBo bo);

    /**
     * 校验并删除数据
     *
     * @param ids     主键集合
     * @param isValid 是否校验,true-删除前校验,false-不校验
     * @return
     */
    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    /**
     * 批量保存
     */
    Boolean saveBatch(List<GaokaoAdmissionData> list);
}
