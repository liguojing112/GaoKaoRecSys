package org.dromara.gaokao.service;

import org.dromara.common.mybatis.core.page.PageQuery;
import org.dromara.common.mybatis.core.page.TableDataInfo;
import org.dromara.gaokao.domain.GaokaoMajorGroup;
import org.dromara.gaokao.domain.bo.GaokaoMajorGroupBo;
import org.dromara.gaokao.domain.vo.GaokaoMajorGroupVo;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public interface GaokaoMajorGroupService {

    GaokaoMajorGroupVo queryById(Long id);

    TableDataInfo<GaokaoMajorGroupVo> queryPageList(GaokaoMajorGroupBo bo, PageQuery pageQuery);

    List<GaokaoMajorGroupVo> queryList(GaokaoMajorGroupBo bo);

    List<GaokaoMajorGroupVo> queryByMajorGroup(Integer year, String category, String universityCode, String majorGroupCode);

    Map<String, List<GaokaoMajorGroupVo>> queryByMajorGroups(Set<String> keys);

    Boolean insertByBo(GaokaoMajorGroupBo bo);

    Boolean updateByBo(GaokaoMajorGroupBo bo);

    Boolean deleteWithValidByIds(Collection<Long> ids, Boolean isValid);

    Boolean saveBatch(List<GaokaoMajorGroup> list);
}
