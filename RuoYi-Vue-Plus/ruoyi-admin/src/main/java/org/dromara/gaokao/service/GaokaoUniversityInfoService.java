package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoUniversityInfo;
import org.dromara.gaokao.domain.bo.GaokaoUniversityInfoBo;
import org.dromara.gaokao.domain.vo.GaokaoUniversityInfoVo;

import java.util.Collection;
import java.util.List;

/**
 * 高校信息Service接口
 *
 * @author Lion Li
 * @date 2026-04-04
 */
public interface GaokaoUniversityInfoService {

    GaokaoUniversityInfoVo queryById(Long id);

    TableDataInfo<GaokaoUniversityInfoVo> queryPageList(GaokaoUniversityInfoBo bo, PageQuery pageQuery);

    List<GaokaoUniversityInfoVo> queryList(GaokaoUniversityInfoBo bo);

    Boolean insertByBo(GaokaoUniversityInfoBo bo);

    Boolean updateByBo(GaokaoUniversityInfoBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoUniversityInfo> list);
}
