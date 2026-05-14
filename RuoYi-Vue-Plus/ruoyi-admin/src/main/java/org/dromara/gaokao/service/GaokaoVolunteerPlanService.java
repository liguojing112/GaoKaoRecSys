package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoVolunteerPlan;
import org.dromara.gaokao.domain.bo.GaokaoVolunteerPlanBo;
import org.dromara.gaokao.domain.vo.GaokaoVolunteerPlanVo;

import java.util.Collection;
import java.util.List;

public interface GaokaoVolunteerPlanService {

    GaokaoVolunteerPlanVo queryById(Long id);

    TableDataInfo<GaokaoVolunteerPlanVo> queryPageList(GaokaoVolunteerPlanBo bo, PageQuery pageQuery);

    List<GaokaoVolunteerPlanVo> queryList(GaokaoVolunteerPlanBo bo);

    Boolean insertByBo(GaokaoVolunteerPlanBo bo);

    Boolean updateByBo(GaokaoVolunteerPlanBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoVolunteerPlan> list);
}
