package org.dromara.gaokao.service.impl;

import lombok.RequiredArgsConstructor;
import org.dromara.common.core.utils.StringUtils;
import org.dromara.gaokao.domain.bo.VolunteerRecommendBo;
import org.dromara.gaokao.domain.vo.AdmissionTrendVo;
import org.dromara.gaokao.domain.vo.VolunteerRecommendVo;
import org.dromara.gaokao.mapper.GaokaoAnalyticsMapper;
import org.dromara.gaokao.service.GaokaoAnalyticsService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
public class GaokaoAnalyticsServiceImpl implements GaokaoAnalyticsService {

    private final GaokaoAnalyticsMapper gaokaoAnalyticsMapper;

    private static final Map<String, Integer> CITY_TIER = new LinkedHashMap<>();

    static {
        // 一线城市
        for (String c : new String[]{"北京市", "上海市", "广州市", "深圳市"}) CITY_TIER.put(c, 100);
        // 新一线城市
        for (String c : new String[]{"成都市", "杭州市", "重庆市", "武汉市", "西安市", "苏州市",
                "天津市", "南京市", "长沙市", "郑州市", "东莞市", "青岛市", "沈阳市", "宁波市", "昆明市"})
            CITY_TIER.put(c, 80);
        // 二线城市
        for (String c : new String[]{"无锡市", "佛山市", "合肥市", "大连市", "福州市", "厦门市",
                "哈尔滨市", "济南市", "温州市", "南宁市", "长春市", "泉州市", "石家庄市",
                "贵阳市", "南昌市", "金华市", "常州市", "南通市", "嘉兴市", "太原市",
                "徐州市", "惠州市", "珠海市", "中山市", "兰州市", "临沂市", "潍坊市",
                "烟台市", "绍兴市", "海口市", "乌鲁木齐市", "呼和浩特市", "银川市", "西宁市"})
            CITY_TIER.put(c, 60);
    }

    private static final Set<String> HOT_MAJOR_CLASSES = Set.of(
            "计算机类", "电子信息类", "临床医学类", "口腔医学类", "自动化类",
            "电气类", "金融学类", "法学类", "人工智能", "数据科学与大数据技术",
            "软件工程", "集成电路设计与集成系统", "通信工程"
    );

    private static final int SCORE_RANK_TOLERANCE = 500;
    private static final int BATCH_SIZE = 15;

    @Override
    public List<AdmissionTrendVo> getAdmissionTrend(String universityCode, String majorGroupCode, String category) {
        return gaokaoAnalyticsMapper.selectAdmissionTrend(universityCode, majorGroupCode, category);
    }

    @Override
    public Map<String, List<VolunteerRecommendVo>> getVolunteerRecommend(VolunteerRecommendBo bo) {
        String batch = StringUtils.isNotBlank(bo.getBatch()) ? bo.getBatch() : "本科";
        BigDecimal userScore = bo.getScore();
        BigDecimal minScore = bo.getScoreRangeMin() != null ? bo.getScoreRangeMin() : userScore.subtract(new BigDecimal("30"));
        BigDecimal maxScore = bo.getScoreRangeMax() != null ? bo.getScoreRangeMax() : userScore.add(new BigDecimal("20"));

        // 如果用户未提供排位，自动查一分一段表估算
        if (bo.getRank() == null && bo.getScore() != null) {
            Map<String, Object> rankData = gaokaoAnalyticsMapper.selectUserRank(
                    bo.getCategory(), bo.getScore().intValue());
            if (rankData != null && rankData.get("estimated_rank") != null) {
                bo.setRank(((Number) rankData.get("estimated_rank")).intValue());
            }
        }

        // ===== 阶段一：SQL粗筛 + Java规则过滤 =====
        List<VolunteerRecommendVo> candidates = gaokaoAnalyticsMapper.selectVolunteerRecommend(
                bo.getCategory(), batch, minScore, maxScore, userScore,
                bo.getFilterProvince(),
                bo.getPrefer985(), bo.getPrefer211(), bo.getPreferDoubleFirstClass(),
                bo.getFilter985Only(), bo.getFilter211Only()
        );

        // 硬性过滤：位次和选科
        candidates = applyHardFilters(candidates, bo);

        if (candidates.isEmpty()) {
            Map<String, List<VolunteerRecommendVo>> empty = new LinkedHashMap<>();
            empty.put("冲", List.of());
            empty.put("稳", List.of());
            empty.put("保", List.of());
            return empty;
        }

        // ===== 阶段二：加权评分 =====
        Map<String, Map<String, Object>> stabilityMap = loadStabilityScores(candidates, bo.getCategory());

        for (VolunteerRecommendVo vo : candidates) {
            Map<String, BigDecimal> breakdown = new LinkedHashMap<>();

            BigDecimal rankScore = calcRankMatchScore(vo, bo.getRank());
            breakdown.put("位次匹配度", rankScore);

            BigDecimal stabilityScore = calcStabilityScore(vo, stabilityMap);
            breakdown.put("录取稳定性", stabilityScore);

            BigDecimal schoolScore = calcSchoolScore(vo);
            breakdown.put("学校档次", schoolScore);

            BigDecimal cityScore = calcCityScore(vo);
            breakdown.put("城市热度", cityScore);

            BigDecimal employmentScore = calcEmploymentScore(vo);
            breakdown.put("专业就业", employmentScore);

            BigDecimal total = rankScore.multiply(new BigDecimal("0.40"))
                    .add(stabilityScore.multiply(new BigDecimal("0.25")))
                    .add(schoolScore.multiply(new BigDecimal("0.15")))
                    .add(cityScore.multiply(new BigDecimal("0.10")))
                    .add(employmentScore.multiply(new BigDecimal("0.10")))
                    .setScale(2, java.math.RoundingMode.HALF_UP);

            vo.setWeightedScore(total);
            vo.setAdmissionProbability(total);
            vo.setScoreBreakdown(breakdown);
        }

        // 按综合得分排序
        candidates.sort((a, b) -> b.getWeightedScore().compareTo(a.getWeightedScore()));

        // 分类冲/稳/保
        List<VolunteerRecommendVo> reachList = new ArrayList<>();
        List<VolunteerRecommendVo> matchList = new ArrayList<>();
        List<VolunteerRecommendVo> safetyList = new ArrayList<>();
        for (VolunteerRecommendVo vo : candidates) {
            BigDecimal ws = vo.getWeightedScore();
            if (ws.compareTo(new BigDecimal("68")) >= 0) {
                safetyList.add(vo);
            } else if (ws.compareTo(new BigDecimal("38")) >= 0) {
                matchList.add(vo);
            } else {
                reachList.add(vo);
            }
        }

        Map<String, List<VolunteerRecommendVo>> result = new LinkedHashMap<>();
        result.put("冲", reachList.stream().limit(BATCH_SIZE).collect(Collectors.toList()));
        result.put("稳", matchList.stream().limit(BATCH_SIZE).collect(Collectors.toList()));
        result.put("保", safetyList.stream().limit(BATCH_SIZE).collect(Collectors.toList()));
        return result;
    }

    // ======================== 规则过滤 ========================

    private List<VolunteerRecommendVo> applyHardFilters(List<VolunteerRecommendVo> candidates, VolunteerRecommendBo bo) {
        return candidates.stream()
                .filter(vo -> vo.getScoreDiff() != null)
                .filter(vo -> passRankFilter(vo, bo.getRank()))
                .filter(vo -> passSubjectFilter(vo, bo.getSubjectElectives()))
                .filter(vo -> passRegionFilter(vo, bo.getPreferredCities()))
                .collect(Collectors.toList());
    }

    private boolean passRankFilter(VolunteerRecommendVo vo, Integer userRank) {
        if (userRank == null || vo.getAdmissionRank() == null) {
            return true; // 无位次数据则不拦截
        }
        return userRank <= vo.getAdmissionRank() + SCORE_RANK_TOLERANCE;
    }

    private boolean passSubjectFilter(VolunteerRecommendVo vo, List<String> userElectives) {
        if (userElectives == null || userElectives.isEmpty()) return true;
        String req = vo.getSubjectRequirement();
        if (req == null || req.isBlank() || "不限".equals(req)) return true;
        String[] required = req.split("[,，]");
        for (String r : required) {
            boolean matched = false;
            for (String ue : userElectives) {
                if (r.trim().equals(ue.trim())) {
                    matched = true;
                    break;
                }
            }
            if (!matched) return false;
        }
        return true;
    }

    private boolean passRegionFilter(VolunteerRecommendVo vo, List<String> preferredCities) {
        if (preferredCities == null || preferredCities.isEmpty()) return true;
        String city = vo.getCity();
        if (city == null) return true;
        return preferredCities.stream().anyMatch(pc -> city.contains(pc.replace("市", "")));
    }

    // ======================== 加权评分 ========================

    private BigDecimal calcRankMatchScore(VolunteerRecommendVo vo, Integer userRank) {
        if (userRank == null || vo.getAdmissionRank() == null) return new BigDecimal("60");
        int diff = userRank - vo.getAdmissionRank(); // 负值=用户位次更好
        int absDiff = Math.abs(diff);
        if (absDiff <= 500) return new BigDecimal("100");
        if (absDiff <= 2000) return new BigDecimal("85");
        if (absDiff <= 5000) return new BigDecimal("65");
        if (absDiff <= 10000) return new BigDecimal("45");
        if (absDiff <= 30000) return new BigDecimal("25");
        return new BigDecimal("10");
    }

    private Map<String, Map<String, Object>> loadStabilityScores(List<VolunteerRecommendVo> candidates, String category) {
        if (candidates.isEmpty()) return Map.of();
        Integer latestYear = candidates.stream().map(VolunteerRecommendVo::getYear).max(Integer::compareTo).orElse(2024);

        List<Map<String, String>> candidateKeys = candidates.stream()
                .map(vo -> {
                    Map<String, String> m = new HashMap<>();
                    m.put("universityCode", vo.getUniversityCode());
                    m.put("majorGroupCode", vo.getMajorGroupCode());
                    return m;
                })
                .distinct()
                .collect(Collectors.toList());

        List<Map<String, Object>> stabilityRows = gaokaoAnalyticsMapper.selectAdmissionStability(
                latestYear, category, candidateKeys);

        Map<String, Map<String, Object>> result = new LinkedHashMap<>();
        for (Map<String, Object> row : stabilityRows) {
            String key = row.get("university_code") + "|" + row.get("major_group_code");
            result.put(key, row);
        }
        return result;
    }

    private BigDecimal calcStabilityScore(VolunteerRecommendVo vo, Map<String, Map<String, Object>> stabilityMap) {
        String key = vo.getUniversityCode() + "|" + vo.getMajorGroupCode();
        Map<String, Object> row = stabilityMap.get(key);
        if (row == null || row.get("score_stddev") == null) return new BigDecimal("55");
        double stddev = ((Number) row.get("score_stddev")).doubleValue();
        if (stddev < 3) return new BigDecimal("100");
        if (stddev < 8) return new BigDecimal("80");
        if (stddev < 15) return new BigDecimal("55");
        if (stddev < 25) return new BigDecimal("30");
        return new BigDecimal("10");
    }

    private BigDecimal calcSchoolScore(VolunteerRecommendVo vo) {
        if (Boolean.TRUE.equals(vo.getIs985())) return new BigDecimal("100");
        if (Boolean.TRUE.equals(vo.getIs211()) || Boolean.TRUE.equals(vo.getIsDoubleFirstClass()))
            return new BigDecimal("75");
        if ("本科".equals(vo.getLevel())) return new BigDecimal("50");
        return new BigDecimal("20");
    }

    private BigDecimal calcCityScore(VolunteerRecommendVo vo) {
        String city = vo.getCity();
        if (city == null) return new BigDecimal("20");
        for (Map.Entry<String, Integer> entry : CITY_TIER.entrySet()) {
            if (city.contains(entry.getKey().replace("市", ""))) {
                return new BigDecimal(entry.getValue());
            }
        }
        return new BigDecimal("20");
    }

    private BigDecimal calcEmploymentScore(VolunteerRecommendVo vo) {
        if (Boolean.TRUE.equals(vo.getIsNationalFeature())) return new BigDecimal("100");
        if (vo.getMajorName() != null && HOT_MAJOR_CLASSES.stream().anyMatch(vo.getMajorName()::contains))
            return new BigDecimal("85");
        return new BigDecimal("50");
    }

    @Override
    public List<Map<String, Object>> getUniversityRanking(String category, Integer year, Integer limit) {
        return gaokaoAnalyticsMapper.selectUniversityRanking(category, year, limit != null ? limit : 50);
    }

    @Override
    public List<Map<String, Object>> getMajorHotspot(String category, Integer year) {
        return gaokaoAnalyticsMapper.selectMajorHotspot(category, year);
    }

    @Override
    public List<Map<String, Object>> getScoreDistribution(Integer year, String category) {
        return gaokaoAnalyticsMapper.selectScoreDistribution(year, category);
    }

    @Override
    public Map<String, Object> getScoreRank(Integer year, String category, Integer score) {
        return gaokaoAnalyticsMapper.selectScoreRank(year, category, score);
    }
}
