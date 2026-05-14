package org.dromara.gaokao.service;

import org.dromara.gaokao.domain.bo.VolunteerRecommendBo;
import org.dromara.gaokao.domain.vo.AdmissionTrendVo;
import org.dromara.gaokao.domain.vo.VolunteerRecommendVo;

import java.util.List;
import java.util.Map;

public interface GaokaoAnalyticsService {

    List<AdmissionTrendVo> getAdmissionTrend(String universityCode, String majorGroupCode, String category);

    Map<String, List<VolunteerRecommendVo>> getVolunteerRecommend(VolunteerRecommendBo bo);

    List<Map<String, Object>> getUniversityRanking(String category, Integer year, Integer limit);

    List<Map<String, Object>> getMajorHotspot(String category, Integer year);

    List<Map<String, Object>> getScoreDistribution(Integer year, String category);

    Map<String, Object> getScoreRank(Integer year, String category, Integer score);
}
