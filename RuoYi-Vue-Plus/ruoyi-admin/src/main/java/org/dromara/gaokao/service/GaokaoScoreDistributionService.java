package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoScoreDistribution;
import org.dromara.gaokao.domain.bo.GaokaoScoreDistributionBo;
import org.dromara.gaokao.domain.vo.GaokaoScoreDistributionVo;

import java.util.Collection;
import java.util.List;

public interface GaokaoScoreDistributionService {

    GaokaoScoreDistributionVo queryById(Long id);

    TableDataInfo<GaokaoScoreDistributionVo> queryPageList(GaokaoScoreDistributionBo bo, PageQuery pageQuery);

    List<GaokaoScoreDistributionVo> queryList(GaokaoScoreDistributionBo bo);

    Boolean insertByBo(GaokaoScoreDistributionBo bo);

    Boolean updateByBo(GaokaoScoreDistributionBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoScoreDistribution> list);
}
