package org.dromara.gaokao.domain.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class AdmissionTrendVo implements Serializable {

    private static final long serialVersionUID = 1L;

    private String universityCode;

    private String universityName;

    private String majorGroupCode;

    private Integer year;

    private BigDecimal admissionScore;

    private Integer admissionRank;

    private BigDecimal avg3YearScore;

    private BigDecimal avg2YearScore;

    private Integer scoreChange;

    private Integer rankChange;
}
