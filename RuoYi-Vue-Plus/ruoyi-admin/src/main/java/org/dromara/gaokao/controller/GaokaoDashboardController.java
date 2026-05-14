package org.dromara.gaokao.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.gaokao.domain.vo.DashboardStatisticsVo;
import org.dromara.gaokao.domain.vo.HotUniversityVo;
import org.dromara.gaokao.service.GaokaoDashboardService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 仪表盘控制器
 */
@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/dashboard")
public class GaokaoDashboardController extends BaseController {

    private final GaokaoDashboardService dashboardService;

    /**
     * 获取统计数据
     */
    @SaCheckPermission("gaokao:dashboard:statistics")
    @GetMapping("/statistics")
    public R<DashboardStatisticsVo> getStatistics() {
        return R.ok(dashboardService.getStatistics());
    }

    /**
     * 获取热门高校Top10
     */
    @SaCheckPermission("gaokao:dashboard:hotUniversities")
    @GetMapping("/hotUniversities")
    public R<List<HotUniversityVo>> getHotUniversities() {
        return R.ok(dashboardService.getHotUniversities());
    }

    /**
     * 获取高校类型分布统计
     */
    @SaCheckPermission("gaokao:dashboard:typeDistribution")
    @GetMapping("/typeDistribution")
    public R<List<Map<String, Object>>> getTypeDistribution() {
        return R.ok(dashboardService.getTypeDistribution());
    }
}
