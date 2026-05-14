package org.dromara.gaokao.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.gaokao.domain.vo.DashboardStatisticsVo;
import org.dromara.gaokao.domain.vo.HotUniversityVo;
import org.dromara.gaokao.mapper.GaokaoDashboardMapper;
import org.dromara.gaokao.service.GaokaoDashboardService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现
 */
@RequiredArgsConstructor
@Service
public class GaokaoDashboardServiceImpl implements GaokaoDashboardService {

    private final GaokaoDashboardMapper dashboardMapper;

    @Override
    public DashboardStatisticsVo getStatistics() {
        // 从专业组表回填专业名称到投档数据
        try {
            int updated = dashboardMapper.backfillMajorInfo();
            if (updated > 0) {
                // 首次回填日志忽略
            }
        } catch (Exception ignored) {
        }

        DashboardStatisticsVo vo = new DashboardStatisticsVo();
        vo.setUniversityCount(dashboardMapper.selectUniversityCount());
        vo.setMajorCount(dashboardMapper.selectMajorCount());
        vo.setAdmissionCount(dashboardMapper.selectAdmissionCount());
        vo.setUserCount(dashboardMapper.selectUserCount());
        return vo;
    }

    @Override
    public List<HotUniversityVo> getHotUniversities() {
        return dashboardMapper.selectHotUniversities();
    }

    @Override
    public List<Map<String, Object>> getTypeDistribution() {
        return dashboardMapper.selectTypeDistribution();
    }
}
