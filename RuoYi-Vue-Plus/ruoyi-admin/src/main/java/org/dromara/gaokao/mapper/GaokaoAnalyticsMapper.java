package org.dromara.gaokao.mapper;

import org.apache.ibatis.annotations.Param;
import org.dromara.gaokao.domain.vo.AdmissionTrendVo;
import org.dromara.gaokao.domain.vo.VolunteerRecommendVo;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 高考数据分析Mapper接口
 *
 * @author GaoKaoRecSys
 * @date 2026-04-04
 */
public interface GaokaoAnalyticsMapper {

    List<AdmissionTrendVo> selectAdmissionTrend(@Param("universityCode") String universityCode,
                                                  @Param("majorGroupCode") String majorGroupCode,
                                                  @Param("category") String category);

    List<VolunteerRecommendVo> selectVolunteerRecommend(@Param("category") String category,
                                                         @Param("batch") String batch,
                                                         @Param("minScore") BigDecimal minScore,
                                                         @Param("maxScore") BigDecimal maxScore,
                                                         @Param("userScore") BigDecimal userScore,
                                                         @Param("filterProvince") String filterProvince,
                                                         @Param("prefer985") Boolean prefer985,
                                                         @Param("prefer211") Boolean prefer211,
                                                         @Param("preferDoubleFirstClass") Boolean preferDoubleFirstClass,
                                                         @Param("filter985Only") Boolean filter985Only,
                                                         @Param("filter211Only") Boolean filter211Only);

    List<Map<String, Object>> selectAdmissionStability(@Param("year") Integer year,
                                                        @Param("category") String category,
                                                        @Param("candidates") List<Map<String, String>> candidates);

    List<Map<String, Object>> selectUniversityRanking(@Param("category") String category,
                                                       @Param("year") Integer year,
                                                       @Param("limit") Integer limit);

    List<Map<String, Object>> selectMajorHotspot(@Param("category") String category,
                                                  @Param("year") Integer year);

    List<Map<String, Object>> selectScoreDistribution(@Param("year") Integer year,
                                                       @Param("category") String category);

    Map<String, Object> selectScoreRank(@Param("year") Integer year,
                                         @Param("category") String category,
                                         @Param("score") Integer score);

    Map<String, Object> selectUserRank(@Param("category") String category,
                                        @Param("score") Integer score);
}
