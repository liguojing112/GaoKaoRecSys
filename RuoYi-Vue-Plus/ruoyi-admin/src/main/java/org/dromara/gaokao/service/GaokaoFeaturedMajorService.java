package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoFeaturedMajor;
import org.dromara.gaokao.domain.bo.GaokaoFeaturedMajorBo;
import org.dromara.gaokao.domain.vo.GaokaoFeaturedMajorVo;

import java.util.Collection;
import java.util.List;

public interface GaokaoFeaturedMajorService {

    GaokaoFeaturedMajorVo queryById(Long id);

    TableDataInfo<GaokaoFeaturedMajorVo> queryPageList(GaokaoFeaturedMajorBo bo, PageQuery pageQuery);

    List<GaokaoFeaturedMajorVo> queryList(GaokaoFeaturedMajorBo bo);

    Boolean insertByBo(GaokaoFeaturedMajorBo bo);

    Boolean updateByBo(GaokaoFeaturedMajorBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoFeaturedMajor> list);
}
