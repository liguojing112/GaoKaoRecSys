package org.dromara.gaokao.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import lombok.RequiredArgsConstructor;
import org.dromara.common.core.domain.R;
import org.dromara.common.web.core.BaseController;
import org.dromara.gaokao.domain.bo.VolunteerRecommendBo;
import org.dromara.gaokao.domain.vo.AdmissionTrendVo;
import org.dromara.gaokao.domain.vo.VolunteerRecommendVo;
import org.dromara.gaokao.service.GaokaoAnalyticsService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Validated
@RequiredArgsConstructor
@RestController
@RequestMapping("/gaokao/analytics")
public class GaokaoAnalyticsController extends BaseController {

    private final GaokaoAnalyticsService gaokaoAnalyticsService;

    @SaCheckPermission("gaokao:analytics:trend")
    @GetMapping("/trend")
    public R<List<AdmissionTrendVo>> getAdmissionTrend(
            @RequestParam String universityCode,
            @RequestParam(required = false) String majorGroupCode,
            @RequestParam String category) {
        return R.ok(gaokaoAnalyticsService.getAdmissionTrend(universityCode, majorGroupCode, category));
    }

    @SaCheckPermission("gaokao:analytics:recommend")
    @PostMapping("/recommend")
    public R<Map<String, List<VolunteerRecommendVo>>> getVolunteerRecommend(
            @Validated @RequestBody VolunteerRecommendBo bo) {
        return R.ok(gaokaoAnalyticsService.getVolunteerRecommend(bo));
    }

    @SaCheckPermission("gaokao:analytics:ranking")
    @GetMapping("/ranking")
    public R<List<Map<String, Object>>> getUniversityRanking(
            @RequestParam String category,
            @RequestParam Integer year,
            @RequestParam(required = false) Integer limit) {
        return R.ok(gaokaoAnalyticsService.getUniversityRanking(category, year, limit));
    }

    @SaCheckPermission("gaokao:analytics:hotspot")
    @GetMapping("/hotspot")
    public R<List<Map<String, Object>>> getMajorHotspot(
            @RequestParam String category,
            @RequestParam Integer year) {
        return R.ok(gaokaoAnalyticsService.getMajorHotspot(category, year));
    }

    @SaCheckPermission("gaokao:analytics:distribution")
    @GetMapping("/distribution")
    public R<List<Map<String, Object>>> getScoreDistribution(
            @RequestParam Integer year,
            @RequestParam String category) {
        return R.ok(gaokaoAnalyticsService.getScoreDistribution(year, category));
    }

    @SaCheckPermission("gaokao:analytics:scorerank")
    @GetMapping("/scorerank")
    public R<Map<String, Object>> getScoreRank(
            @RequestParam Integer year,
            @RequestParam String category,
            @RequestParam Integer score) {
        return R.ok(gaokaoAnalyticsService.getScoreRank(year, category, score));
    }
}
