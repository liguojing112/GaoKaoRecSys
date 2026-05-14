package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoVolunteerDetail;
import org.dromara.gaokao.domain.bo.GaokaoVolunteerDetailBo;
import org.dromara.gaokao.domain.vo.GaokaoVolunteerDetailVo;

import java.util.Collection;
import java.util.List;

public interface GaokaoVolunteerDetailService {

    GaokaoVolunteerDetailVo queryById(Long id);

    TableDataInfo<GaokaoVolunteerDetailVo> queryPageList(GaokaoVolunteerDetailBo bo, PageQuery pageQuery);

    List<GaokaoVolunteerDetailVo> queryList(GaokaoVolunteerDetailBo bo);

    Boolean insertByBo(GaokaoVolunteerDetailBo bo);

    Boolean updateByBo(GaokaoVolunteerDetailBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoVolunteerDetail> list);
}
