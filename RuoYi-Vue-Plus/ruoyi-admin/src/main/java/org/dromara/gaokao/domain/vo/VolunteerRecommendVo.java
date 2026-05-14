package org.dromara.gaokao.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Map;

@Data
public class VolunteerRecommendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String recommendType;

    private String universityCode;

    private String universityName;

    private String majorGroupCode;

    private String majorName;

    private BigDecimal admissionScore;

    private Integer admissionRank;

    private BigDecimal scoreDiff;

    private Integer rankDiff;

    private BigDecimal admissionProbability;

    private BigDecimal weightedScore;

    private Map<String, BigDecimal> scoreBreakdown;

    private Integer year;

    private String level;

    private String type;

    private String province;

    private String city;

    private Boolean is985;

    private Boolean is211;

    private Boolean isDoubleFirstClass;

    private Boolean isNationalFeature;

    private String subjectRequirement;
}
