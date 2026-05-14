package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoUserPreference;
import org.dromara.gaokao.domain.bo.GaokaoUserPreferenceBo;
import org.dromara.gaokao.domain.vo.GaokaoUserPreferenceVo;

import java.util.Collection;
import java.util.List;

public interface GaokaoUserPreferenceService {

    GaokaoUserPreferenceVo queryById(Long id);

    TableDataInfo<GaokaoUserPreferenceVo> queryPageList(GaokaoUserPreferenceBo bo, PageQuery pageQuery);

    List<GaokaoUserPreferenceVo> queryList(GaokaoUserPreferenceBo bo);

    Boolean insertByBo(GaokaoUserPreferenceBo bo);

    Boolean updateByBo(GaokaoUserPreferenceBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoUserPreference> list);
}
