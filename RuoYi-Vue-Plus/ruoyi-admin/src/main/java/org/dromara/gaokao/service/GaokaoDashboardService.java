package org.dromara.gaokao.service;

import org.dromara.gaokao.domain.vo.DashboardStatisticsVo;
import org.dromara.gaokao.domain.vo.HotUniversityVo;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务接口
 */
public interface GaokaoDashboardService {

    /**
     * 获取统计数据
     */
    DashboardStatisticsVo getStatistics();

    /**
     * 获取热门高校Top10
     */
    List<HotUniversityVo> getHotUniversities();

    /**
     * 获取高校类型分布统计
     */
    List<Map<String, Object>> getTypeDistribution();
}
