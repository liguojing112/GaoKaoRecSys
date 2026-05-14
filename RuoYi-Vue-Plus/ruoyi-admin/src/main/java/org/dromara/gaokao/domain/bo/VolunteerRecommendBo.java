package org.dromara.gaokao.domain.bo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.dromara.common.mybatis.core.domain.BaseEntity;

import java.math.BigDecimal;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class VolunteerRecommendBo extends BaseEntity {

    @NotNull(message = "分数不能为空")
    private BigDecimal score;

    private Integer rank;

    @NotBlank(message = "科类不能为空")
    private String category;

    private String batch;

    private String province;

    private String city;

    private List<String> preferredCities;

    private List<String> preferredMajors;

    private List<String> preferredUniversities;

    private List<String> subjectElectives;

    private Boolean prefer985;

    private Boolean prefer211;

    private Boolean preferDoubleFirstClass;

    private Boolean filter985Only;

    private Boolean filter211Only;

    private String filterProvince;

    private BigDecimal scoreRangeMin;

    private BigDecimal scoreRangeMax;
}
