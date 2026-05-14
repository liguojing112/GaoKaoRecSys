package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoMajorInfo;
import org.dromara.gaokao.domain.bo.GaokaoMajorInfoBo;
import org.dromara.gaokao.domain.vo.GaokaoMajorInfoVo;

import java.util.Collection;
import java.util.List;

public interface GaokaoMajorInfoService {

    GaokaoMajorInfoVo queryById(Long id);

    TableDataInfo<GaokaoMajorInfoVo> queryPageList(GaokaoMajorInfoBo bo, PageQuery pageQuery);

    List<GaokaoMajorInfoVo> queryList(GaokaoMajorInfoBo bo);

    Boolean insertByBo(GaokaoMajorInfoBo bo);

    Boolean updateByBo(GaokaoMajorInfoBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoMajorInfo> list);
}
